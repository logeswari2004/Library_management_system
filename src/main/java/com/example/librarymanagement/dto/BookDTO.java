package com.example.librarymanagement.dto;

import java.time.LocalDate;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.*;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookDTO {

    @NotBlank(message = "Book title is required.")
    @Pattern(
        regexp = "^(?!\\d+$)[A-Za-z0-9 ]+$",
        message = "Book title must contain letters or letters with numbers, but not numbers only."
    )
    private String bkTitle;

    @NotBlank(message = "Book name is required.")
    @Pattern(
        regexp = "^[A-Za-z ]+$",
        message = "Book name must contain only letters."
    )
    private String bkName;

    @NotBlank(message = "Publisher name is required.")
    @Pattern(
        regexp = "^(?!\\d+$)[A-Za-z0-9 .,&'-]+$",
        message = "Publisher must contain letters or letters with numbers, but not numbers only."
    )
    private String publisher;

    @NotBlank(message = "Author name is required.")
    @Pattern(
        regexp = "^[A-Za-z .'-]+$",
        message = "Author name must contain only letters, spaces, dots, hyphens, or apostrophes."
    )
    private String author;

    @NotNull(message = "Number of copies is required.")
    @PositiveOrZero(message = "Number of copies must be zero or a positive number.")
    private Integer bkNum;

    @NotNull(message = "Publication date is required.")
    @PastOrPresent(message = "Publication date cannot be in the future.")
    private LocalDate pubDate;

    @Positive(message = "Student ID must be a positive number.")
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Long statId;
}
