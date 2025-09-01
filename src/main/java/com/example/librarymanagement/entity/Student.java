package com.example.librarymanagement.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(
    name = "student",
    uniqueConstraints = @UniqueConstraint(columnNames = "stud_email")
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "stud_ID")
    private Long id;

    @Column(name = "fname", nullable = false)
    private String fname;

    @Column(name = "lname", nullable = false)
    private String lname;

    @Column(name = "gender")
    private String gender;

    @Column(name = "age", nullable = false)
    private Integer age;

    @Column(name = "contact_add", nullable = false)
    private String contactAdd;

    @Column(name = "stud_email", unique = true, nullable = false)
    private String studEmail;

    @Column(name = "stud_pass", nullable = false)
    private String studPass;
}
