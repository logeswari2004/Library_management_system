package com.example.librarymanagement.entity;

import java.time.LocalDate;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
    name = "book",
    uniqueConstraints = @UniqueConstraint(columnNames = {"bk_title", "author"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "book_ID")
    private Long id;

    @Column(name = "bk_title", nullable = false)
    private String bkTitle;

    @Column(name = "bk_name", nullable = false)
    private String bkName;

    @Column(name = "publisher", nullable = false)
    private String publisher;

    @Column(name = "author", nullable = false)
    private String author;

    @Column(name = "bk_num", nullable = false)
    private Integer bkNum; 

    @Column(name = "pub_date", nullable = false)
    private LocalDate pubDate;

    
    @ManyToOne(optional = true) 
    @JoinColumn(name = "stat_ID", nullable = true) 
    private Student addedBy;
}
