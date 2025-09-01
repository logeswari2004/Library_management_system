package com.example.librarymanagement.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.librarymanagement.entity.Book;

public interface BookRepository extends JpaRepository<Book, Long> {
    boolean existsByBkTitleIgnoreCaseAndAuthorIgnoreCase(String bkTitle, String author);
    Optional<Book> findByBkTitleIgnoreCase(String bkTitle);
}
