package com.rafael.portfolio.book;

import java.time.Instant;

public record BookResponse(Long id, String title, String author, String isbn,
                           boolean available, Instant createdAt) {
    public static BookResponse from(Book book) {
        return new BookResponse(book.getId(), book.getTitle(), book.getAuthor(),
                book.getIsbn(), book.isAvailable(), book.getCreatedAt());
    }
}
