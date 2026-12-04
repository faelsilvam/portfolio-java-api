package com.rafael.portfolio.book;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
@Transactional
public class BookService {
    private final BookRepository repository;

    public BookService(BookRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<BookResponse> findAll() {
        return repository.findAll().stream().map(BookResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public BookResponse findById(Long id) {
        return BookResponse.from(getBook(id));
    }

    public BookResponse create(BookRequest request) {
        String isbn = normalize(request.isbn());
        if (isbn != null && repository.existsByIsbn(isbn)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "ISBN already registered");
        }

        Book book = new Book(
                request.title().trim(),
                request.author().trim(),
                isbn,
                request.available()
        );
        return BookResponse.from(repository.save(book));
    }

    public BookResponse update(Long id, BookRequest request) {
        Book book = getBook(id);
        String isbn = normalize(request.isbn());

        if (isbn != null && repository.existsByIsbnAndIdNot(isbn, id)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "ISBN already registered");
        }

        book.update(request.title().trim(), request.author().trim(), isbn, request.available());
        return BookResponse.from(book);
    }

    public void delete(Long id) {
        repository.delete(getBook(id));
    }

    private Book getBook(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found"));
    }

    private String normalize(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
