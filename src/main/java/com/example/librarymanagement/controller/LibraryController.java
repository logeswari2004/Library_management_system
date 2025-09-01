package com.example.librarymanagement.controller;

import com.example.librarymanagement.dto.*;
import com.example.librarymanagement.service.LibraryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class LibraryController {

    private final LibraryService libraryService;
    @PostMapping("/admin/students")
    public ResponseEntity<ApiResponse<StudentDTO>> addStudent(@Valid @RequestBody StudentDTO dto) {
        ApiResponse<StudentDTO> response = libraryService.addStudent(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @PostMapping("/admin/books")
    public ResponseEntity<ApiResponse<BookDTO>> addBook(@Valid @RequestBody BookDTO dto) {
        ApiResponse<BookDTO> response = libraryService.addBook(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @GetMapping("/admin/books")
    public ResponseEntity<ApiResponse<List<BookDTO>>> getAllBooks() {
        List<BookDTO> books = libraryService.getAllBooks();
        return ResponseEntity.ok(new ApiResponse<>(true, " Books fetched successfully.", books));
    }
    @DeleteMapping("/admin/books/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteBook(@PathVariable Long id) {
        libraryService.deleteBook(id);
        return ResponseEntity.ok(new ApiResponse<>(true, " Book deleted successfully.", null));
    }
    @PutMapping("/admin/books/{id}")
    public ResponseEntity<ApiResponse<BookDTO>> updateBook(@PathVariable Long id, @Valid @RequestBody BookDTO dto) {
        ApiResponse<BookDTO> response = libraryService.updateBook(id, dto);
        return ResponseEntity.ok(response);
    }
    @PostMapping("/admin/borrow")
    public ResponseEntity<ApiResponse<BorrowingDTO>> issueBook(@Valid @RequestBody BorrowingDTO dto) {
        ApiResponse<BorrowingDTO> response = libraryService.borrowBook(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @PostMapping("/admin/transactions")
    public ResponseEntity<ApiResponse<TransactionDTO>> recordTransaction(@Valid @RequestBody TransactionDTO dto) {
        ApiResponse<TransactionDTO> response = libraryService.recordTransaction(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/user/books/{id}")
    public ResponseEntity<ApiResponse<BookDTO>> getBookById(@PathVariable Long id) {
        BookDTO book = libraryService.getBookById(id);
        return ResponseEntity.ok(new ApiResponse<>(true, " Book details fetched successfully.", book));
    }

    @GetMapping("/user/borrowed/{studentId}")
    public ResponseEntity<ApiResponse<List<BookDTO>>> getBorrowedBooks(@PathVariable Long studentId) {
        List<BookDTO> borrowedBooks = libraryService.getBorrowedBooksByStudent(studentId);
        return ResponseEntity.ok(new ApiResponse<>(true, " Borrowed books fetched successfully.", borrowedBooks));
    }
    @GetMapping("/user/transactions/{studentId}")
    public ResponseEntity<ApiResponse<List<TransactionDTO>>> getTransactionsByStudent(@PathVariable Long studentId) {
        List<TransactionDTO> transactions = libraryService.getTransactionsByStudent(studentId);
        return ResponseEntity.ok(new ApiResponse<>(true, " Transactions fetched successfully.", transactions));
    }
}
