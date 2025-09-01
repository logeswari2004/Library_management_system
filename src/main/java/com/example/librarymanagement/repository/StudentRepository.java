package com.example.librarymanagement.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.librarymanagement.entity.Student;

public interface StudentRepository extends JpaRepository<Student, Long> {

    boolean existsByStudEmailIgnoreCase(String studEmail);
    Optional<Student> findByStudEmailIgnoreCase(String studEmail);
}
