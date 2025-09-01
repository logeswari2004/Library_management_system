package com.example.librarymanagement.dto;

import java.time.LocalDate;
import jakarta.validation.constraints.*;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TransactionDTO {

    @NotBlank(message = "Transaction name is required. Example: 'Book Borrowed' or 'Book Returned'.")
    private String transName;

    @NotNull(message = "Borrowing ID is required.")
    private Long borrowingId;

    @NotNull(message = "Student ID is required.")
    private Long studId;

    @NotNull(message = "Transaction date is required.")
    @PastOrPresent(message = "Transaction date cannot be in the future.")
    private LocalDate transDate;
}
