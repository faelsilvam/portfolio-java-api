package com.rafael.portfolio.book;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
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
    void rejectsBlankTitle() throws Exception {
        String body = mapper.writeValueAsString(new BookRequest(" ", "Author", null, true));
        mvc.perform(post("/api/v1/books")
                .contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isBadRequest());
    }

    @Test
    void returnsNotFoundForUnknownBook() throws Exception {
        mvc.perform(get("/api/v1/books/999999"))
            .andExpect(status().isNotFound());
    }

    @Test
    void rejectsDuplicateIsbn() throws Exception {
        BookRequest request = new BookRequest("First Book", "Author", "9780000000001", true);
        String body = mapper.writeValueAsString(request);

        mvc.perform(post("/api/v1/books")
                .contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isCreated());

        mvc.perform(post("/api/v1/books")
                .contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isConflict());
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
}
