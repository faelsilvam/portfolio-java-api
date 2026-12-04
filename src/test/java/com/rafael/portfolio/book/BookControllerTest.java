package com.rafael.portfolio.book;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class BookControllerTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    @Test
    void createsAndRetrievesBook() throws Exception {
        String body = mapper.writeValueAsString(
            new BookRequest("Clean Code", "Robert C. Martin", "9780132350884", true)
        );
        String response = mvc.perform(post("/api/v1/books")
                .contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.title").value("Clean Code"))
            .andReturn().getResponse().getContentAsString();

        long id = mapper.readTree(response).get("id").asLong();
        mvc.perform(get("/api/v1/books/" + id))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.author").value("Robert C. Martin"));
    }

    @Test
    void returnsStructuredValidationErrors() throws Exception {
        String body = mapper.writeValueAsString(new BookRequest(" ", "Author", null, true));
        mvc.perform(post("/api/v1/books")
                .contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.error").value("Validation failed"))
            .andExpect(jsonPath("$.path").value("/api/v1/books"))
            .andExpect(jsonPath("$.validationErrors.title").exists());
    }

    @Test
    void returnsStructuredNotFoundError() throws Exception {
        mvc.perform(get("/api/v1/books/999999"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.message").value("Book not found"))
            .andExpect(jsonPath("$.path").value("/api/v1/books/999999"));
    }

    @Test
    void returnsStructuredDuplicateIsbnError() throws Exception {
        BookRequest request = new BookRequest("First Book", "Author", "9780000000001", true);
        String body = mapper.writeValueAsString(request);

        mvc.perform(post("/api/v1/books")
                .contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isCreated());

        mvc.perform(post("/api/v1/books")
                .contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.status").value(409))
            .andExpect(jsonPath("$.message").value("ISBN already registered"));
    }

    @Test
    void returnsStructuredErrorForMalformedJson() throws Exception {
        mvc.perform(post("/api/v1/books")
                .contentType(MediaType.APPLICATION_JSON).content("{invalid-json"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.error").value("Malformed request"));
    }

    @Test
    void preservesAvailabilityWhenUpdateOmitsIt() throws Exception {
        String createBody = mapper.writeValueAsString(
            new BookRequest("Unavailable Book", "Author", "9780000000002", false)
        );
        String response = mvc.perform(post("/api/v1/books")
                .contentType(MediaType.APPLICATION_JSON).content(createBody))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();

        long id = mapper.readTree(response).get("id").asLong();
        String updateBody = mapper.writeValueAsString(
            new BookRequest("Updated Book", "Author", "9780000000002", null)
        );

        mvc.perform(put("/api/v1/books/" + id)
                .contentType(MediaType.APPLICATION_JSON).content(updateBody))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.title").value("Updated Book"))
            .andExpect(jsonPath("$.available").value(false));
    }
    @Test
    void returnsPaginatedBooksInRequestedSortOrder() throws Exception {
        createBook("Zebra Java", "Author Z", "9780000000101");
        createBook("Alpha Java", "Author A", "9780000000102");
        createBook("Middle Java", "Author M", "9780000000103");

        mvc.perform(get("/api/v1/books")
                .param("page", "0").param("size", "2")
                .param("sortBy", "title").param("direction", "asc"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content.length()").value(2))
            .andExpect(jsonPath("$.content[0].title").value("Alpha Java"))
            .andExpect(jsonPath("$.content[1].title").value("Middle Java"))
            .andExpect(jsonPath("$.page").value(0))
            .andExpect(jsonPath("$.size").value(2))
            .andExpect(jsonPath("$.totalElements").value(3))
            .andExpect(jsonPath("$.totalPages").value(2))
            .andExpect(jsonPath("$.first").value(true))
            .andExpect(jsonPath("$.last").value(false));

        mvc.perform(get("/api/v1/books")
                .param("page", "1").param("size", "2")
                .param("sortBy", "title").param("direction", "asc"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content.length()").value(1))
            .andExpect(jsonPath("$.content[0].title").value("Zebra Java"))
            .andExpect(jsonPath("$.first").value(false))
            .andExpect(jsonPath("$.last").value(true));
    }

    @Test
    void filtersBooksByTitleAuthorIsbnAndAvailability() throws Exception {
        createBook("Spring Boot Guide", "Rafael Silva", "9780000000201");
        createBook("Java Fundamentals", "Other Author", "9780000000202");

        mvc.perform(get("/api/v1/books")
                .param("title", "spring").param("author", "rafael")
                .param("isbn", "0201").param("available", "true"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalElements").value(1))
            .andExpect(jsonPath("$.content[0].title").value("Spring Boot Guide"));
    }

    @Test
    void rejectsInvalidPaginationAndSortParameters() throws Exception {
        mvc.perform(get("/api/v1/books").param("page", "-1"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400));
        mvc.perform(get("/api/v1/books").param("size", "101"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400));
        mvc.perform(get("/api/v1/books").param("sortBy", "password"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400));
        mvc.perform(get("/api/v1/books").param("direction", "sideways"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.status").value(400));
    }

    private void createBook(String title, String author, String isbn) throws Exception {
        String body = mapper.writeValueAsString(new BookRequest(title, author, isbn, true));
        mvc.perform(post("/api/v1/books")
                .contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isCreated());
    }

}
