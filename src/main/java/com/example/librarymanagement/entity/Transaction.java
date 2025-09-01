package com.example.librarymanagement.entity;

import java.time.LocalDate;
import jakarta.persistence.*;
import lombok.*;

@Entity

@Table(
    name = "transactions",
    uniqueConstraints = @UniqueConstraint(
        columnNames = {"borrowing_ID", "stud_ID", "trans_name", "trans_date"}
    )
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "trans_ID")
    private Long id;

    @Column(name = "trans_name", nullable = false)
    private String transName; 

    @ManyToOne(optional = false)
    @JoinColumn(name = "borrowing_ID", nullable = false)
    private Borrowing borrowing;

    @ManyToOne(optional = false)
    @JoinColumn(name = "stud_ID", nullable = false)
    private Student student;

    @Column(name = "trans_date", nullable = false)
    private LocalDate transDate;
}
