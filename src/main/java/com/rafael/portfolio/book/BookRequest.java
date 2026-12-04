package com.rafael.portfolio.book;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BookRequest(
    @NotBlank @Size(max = 140) String title,
    @NotBlank @Size(max = 100) String author,
    @Size(max = 20) String isbn,
    Boolean available
) {}
