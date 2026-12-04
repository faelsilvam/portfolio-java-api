package com.rafael.portfolio.book;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional
public class BookService {
    private static final int MAX_PAGE_SIZE = 100;
    private static final java.util.Set<String> ALLOWED_SORT_FIELDS =
            java.util.Set.of("title", "author", "createdAt", "available");

    private final BookRepository repository;

    public BookService(BookRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public PageResponse<BookResponse> findAll(
            int page,
            int size,
            String sortBy,
            String direction,
            String title,
            String author,
            String isbn,
            Boolean available
    ) {
        if (page < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Page index must be zero or greater");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Page size must be between 1 and " + MAX_PAGE_SIZE);
        }

        String sortField = normalize(sortBy);
        if (sortField == null) sortField = "createdAt";
        if (!ALLOWED_SORT_FIELDS.contains(sortField)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported sort field: " + sortField);
        }

        String sortDirection = normalize(direction);
        if (sortDirection == null) sortDirection = "desc";
        Sort sort;
        if ("asc".equalsIgnoreCase(sortDirection)) {
            sort = Sort.by(sortField).ascending();
        } else if ("desc".equalsIgnoreCase(sortDirection)) {
            sort = Sort.by(sortField).descending();
        } else {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Sort direction must be asc or desc");
        }

        Pageable pageable = PageRequest.of(page, size, sort);
        Specification<Book> specification = Specification.where(null);

        if (title != null && !title.isBlank()) {
            String term = "%" + title.trim().toLowerCase(java.util.Locale.ROOT) + "%";
            specification = specification.and((root, query, cb) ->
                    cb.like(cb.lower(root.get("title")), term));
        }
        if (author != null && !author.isBlank()) {
            String term = "%" + author.trim().toLowerCase(java.util.Locale.ROOT) + "%";
            specification = specification.and((root, query, cb) ->
                    cb.like(cb.lower(root.get("author")), term));
        }
        if (isbn != null && !isbn.isBlank()) {
            String term = "%" + isbn.trim().toLowerCase(java.util.Locale.ROOT) + "%";
            specification = specification.and((root, query, cb) ->
                    cb.like(cb.lower(root.get("isbn")), term));
        }
        if (available != null) {
            specification = specification.and((root, query, cb) ->
                    cb.equal(root.get("available"), available));
        }

        Page<BookResponse> result = repository.findAll(specification, pageable).map(BookResponse::from);
        return PageResponse.from(result);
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
