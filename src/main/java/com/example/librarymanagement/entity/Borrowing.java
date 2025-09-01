package com.example.librarymanagement.entity;

import java.time.LocalDate;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
    name = "borrowing",
    uniqueConstraints = @UniqueConstraint(columnNames = {"book_ID", "stud_ID", "date_return"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Borrowing {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "borrowing_ID")
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "book_ID", nullable = false)
    private Book book;

    @ManyToOne(optional = false)
    @JoinColumn(name = "stud_ID", nullable = false)
    private Student student;

    @Column(name = "date_borrowed", nullable = false)
    private LocalDate dateBorrowed;

    @Column(name = "date_return")
    private LocalDate dateReturn; 
}
