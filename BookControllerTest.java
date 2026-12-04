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

    @Test void createsAndRetrievesBook() throws Exception {
        String body = mapper.writeValueAsString(new BookRequest("Clean Code", "Robert C. Martin", "9780132350884", true));
        String response = mvc.perform(post("/api/v1/books").contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.title").value("Clean Code"))
            .andReturn().getResponse().getContentAsString();
        long id = mapper.readTree(response).get("id").asLong();
        mvc.perform(get("/api/v1/books/" + id)).andExpect(status().isOk())
            .andExpect(jsonPath("$.author").value("Robert C. Martin"));
    }

    @Test void rejectsBlankTitle() throws Exception {
        String body = mapper.writeValueAsString(new BookRequest(" ", "Author", null, true));
        mvc.perform(post("/api/v1/books").contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isBadRequest());
    }

    @Test void returnsNotFoundForUnknownBook() throws Exception {
        mvc.perform(get("/api/v1/books/999999")).andExpect(status().isNotFound());
    }
}
