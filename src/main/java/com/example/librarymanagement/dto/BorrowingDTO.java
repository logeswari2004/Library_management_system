package com.example.librarymanagement.dto;

import java.time.LocalDate;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class BorrowingDTO {

    @NotNull(message = " bookId is required.")
    private Long bookId;

    @NotNull(message = " studId is required.")
    private Long studId;

    @NotNull(message = " dateBorrowed is required.")
    @PastOrPresent(message = " dateBorrowed cannot be in the future.")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate dateBorrowed;

    @PastOrPresent(message = " dateReturn cannot be in the future.")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate dateReturn; 
}
