package com.example.librarymanagement.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.librarymanagement.dto.*;
import com.example.librarymanagement.entity.*;
import com.example.librarymanagement.exception.BadRequestException;
import com.example.librarymanagement.exception.ResourceNotFoundException;
import com.example.librarymanagement.repository.*;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LibraryService {

    private static final String BOOK_NOT_FOUND_MSG = "Book not found with ID: ";

    private final BookRepository bookRepository;
    private final StudentRepository studentRepository;
    private final BorrowingRepository borrowingRepository;
    private final TransactionRepository transactionRepository;
   

    public ApiResponse<StudentDTO> addStudent(StudentDTO dto) {
        if (studentRepository.existsByStudEmailIgnoreCase(dto.getStudEmail())) {
            throw new BadRequestException(" A student with this email already exists.");
        }

        Student student = Student.builder()
                .fname(dto.getFname())
                .lname(dto.getLname())
                .gender(dto.getGender())
                .age(dto.getAge())
                .contactAdd(dto.getContactAdd())
                .studEmail(dto.getStudEmail())
                .studPass(dto.getStudPass())
                .build();

        studentRepository.save(student);
        return ApiResponse.success(" Student added successfully.", dto);
    }

    public ApiResponse<BookDTO> addBook(BookDTO dto) {
        if (bookRepository.existsByBkTitleIgnoreCaseAndAuthorIgnoreCase(dto.getBkTitle(), dto.getAuthor())) {
            throw new BadRequestException(" This book already exists with the same title and author.");
        }

        Student addedBy = null;
        if (dto.getStatId() != null) {
            addedBy = studentRepository.findById(dto.getStatId())
                    .orElseThrow(() -> new ResourceNotFoundException("Student (stat_ID) who added this book was not found."));
        }

        Book book = Book.builder()
                .bkTitle(dto.getBkTitle())
                .bkName(dto.getBkName())
                .publisher(dto.getPublisher())
                .author(dto.getAuthor())
                .bkNum(dto.getBkNum())
                .pubDate(Objects.requireNonNullElse(dto.getPubDate(), LocalDate.now()))
                .addedBy(addedBy)
                .build();

        bookRepository.save(book);
        return ApiResponse.success(" Book added successfully.", dto);
    }

    public List<BookDTO> getAllBooks() {
        List<Book> books = bookRepository.findAll();
        if (books.isEmpty()) {
            throw new ResourceNotFoundException("No books available in the library.");
        }
        return books.stream().map(this::toBookDTO).toList(); 
    }

    public ApiResponse<Void> deleteBook(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(BOOK_NOT_FOUND_MSG + id));

        if (book.getAddedBy() != null) {
            throw new BadRequestException(" Cannot delete book. It is currently borrowed by student ID " + book.getAddedBy().getId());
        }

        boolean isBorrowed = borrowingRepository.existsByBook_IdAndDateReturnIsNull(id);
        if (isBorrowed) {
            throw new BadRequestException(" Book is currently borrowed and cannot be deleted.");
        }

        bookRepository.delete(book);
        return ApiResponse.success(" Book deleted successfully.", null);
    }

    public ApiResponse<BookDTO> updateBook(Long id, BookDTO dto) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(BOOK_NOT_FOUND_MSG + id));

        book.setBkTitle(dto.getBkTitle());
        book.setBkName(dto.getBkName());
        book.setPublisher(dto.getPublisher());
        book.setAuthor(dto.getAuthor());
        book.setBkNum(dto.getBkNum());
        book.setPubDate(dto.getPubDate());

        if (dto.getStatId() != null) {
            Student addedBy = studentRepository.findById(dto.getStatId())
                    .orElseThrow(() -> new ResourceNotFoundException("Student (stat_ID) not found."));
            book.setAddedBy(addedBy);
        } else {
            book.setAddedBy(null);
        }

        bookRepository.save(book);
        return ApiResponse.success(" Book updated successfully.", dto);
    }

    @Transactional
    public ApiResponse<BorrowingDTO> borrowBook(BorrowingDTO dto) {
        Student student = studentRepository.findById(dto.getStudId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + dto.getStudId()));

        Book book = bookRepository.findById(dto.getBookId())
                .orElseThrow(() -> new ResourceNotFoundException(BOOK_NOT_FOUND_MSG + dto.getBookId()));

        if (book.getBkNum() == null || book.getBkNum() <= 0) {
            throw new BadRequestException(" No available copies of this book right now.");
        }

        borrowingRepository.findByStudent_IdAndBook_IdAndDateReturnIsNull(dto.getStudId(), dto.getBookId())
                .ifPresent(b -> { throw new BadRequestException(" This student already borrowed this book and has not returned it yet."); });

        Borrowing borrowing = Borrowing.builder()
                .student(student)
                .book(book)
                .dateBorrowed(Objects.requireNonNullElse(dto.getDateBorrowed(), LocalDate.now()))
                .build();
        borrowingRepository.save(borrowing);

        book.setBkNum(book.getBkNum() - 1);
        book.setAddedBy(student);
        bookRepository.save(book);

        transactionRepository.findByBorrowing_IdAndStudent_IdAndTransNameAndTransDate(
                borrowing.getId(),
                dto.getStudId(),
                "ISSUE",
                LocalDate.now()
        ).ifPresent(tx -> { throw new BadRequestException(" Duplicate ISSUE transaction detected for today."); });

        transactionRepository.save(Transaction.builder()
                .transName("ISSUE")
                .borrowing(borrowing)
                .student(student)
                .transDate(LocalDate.now())
                .build());

        return ApiResponse.success(" Book issued successfully to student.", dto);
    }

    public ApiResponse<TransactionDTO> recordTransaction(TransactionDTO dto) {
        LocalDate parsedDate = Objects.requireNonNullElse(dto.getTransDate(), LocalDate.now());

        Student student = studentRepository.findById(dto.getStudId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with ID: " + dto.getStudId()));

        Borrowing borrowing = borrowingRepository.findById(dto.getBorrowingId())
                .orElseThrow(() -> new ResourceNotFoundException("Borrowing record not found with ID: " + dto.getBorrowingId()));

        if (!borrowing.getStudent().getId().equals(dto.getStudId())) {
            throw new BadRequestException(" The provided student ID does not match this borrowing record.");
        }

        transactionRepository.findByBorrowing_IdAndStudent_IdAndTransNameAndTransDate(
                dto.getBorrowingId(),
                dto.getStudId(),
                dto.getTransName(),
                parsedDate
        ).ifPresent(tx -> { throw new BadRequestException(" Duplicate transaction detected for this borrowing and date."); });

        if ("RETURN".equalsIgnoreCase(dto.getTransName())) {
            if (borrowing.getDateReturn() != null) {
                throw new BadRequestException(" This borrowing record is already marked as returned.");
            }
            borrowing.setDateReturn(parsedDate);
            borrowingRepository.save(borrowing);

            Book borrowedBook = borrowing.getBook();
            borrowedBook.setBkNum(borrowedBook.getBkNum() + 1);
            borrowedBook.setAddedBy(null);
            bookRepository.save(borrowedBook);
        }

        Transaction tx = Transaction.builder()
                .transName(dto.getTransName())
                .borrowing(borrowing)
                .student(student)
                .transDate(parsedDate)
                .build();

        transactionRepository.save(tx);
        return ApiResponse.success(" Transaction recorded successfully.", dto);
    }

    public BookDTO getBookById(Long id) {
        return toBookDTO(bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(BOOK_NOT_FOUND_MSG + id)));
    }

    public List<BookDTO> getBorrowedBooksByStudent(Long studentId) {
        List<Borrowing> borrowed = borrowingRepository.findByStudent_IdAndDateReturnIsNull(studentId);
        if (borrowed.isEmpty()) {
            throw new ResourceNotFoundException("This student has not borrowed any books.");
        }
        return borrowed.stream()
                .map(b -> toBookDTO(b.getBook()))
                .toList(); 
    }

    public List<TransactionDTO> getTransactionsByStudent(Long studentId) {
        List<Transaction> txs = transactionRepository.findByStudent_Id(studentId);
        if (txs.isEmpty()) {
            throw new ResourceNotFoundException("No transactions found for student ID: " + studentId);
        }
        return txs.stream()
                .map(tx -> new TransactionDTO(
                        tx.getTransName(),
                        tx.getBorrowing().getId(),
                        tx.getStudent().getId(),
                        tx.getTransDate()
                ))
                .toList(); 
    }


    private BookDTO toBookDTO(Book b) {
        return new BookDTO(
                b.getBkTitle(),
                b.getBkName(),
                b.getPublisher(),
                b.getAuthor(),
                b.getBkNum(),
                b.getPubDate(),
                b.getAddedBy() != null ? b.getAddedBy().getId() : null
        );
    }
}
