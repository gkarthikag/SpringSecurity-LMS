package com.example.librarysecurity;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityTests {

    @Autowired
    private MockMvc mvc;

    @Test
    void publicEndpointsAccessible() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk());
        mvc.perform(get("/about")).andExpect(status().isOk());
        mvc.perform(get("/books/public")).andExpect(status().isOk());
        mvc.perform(get("/login")).andExpect(status().isOk());
    }

    @Test
    void deniedWithoutAuth() throws Exception {
        mvc.perform(get("/books")).andExpect(status().is3xxRedirection());
    }

    @Test
    @WithMockUser(username = "student", roles = {"STUDENT"})
    void studentCanViewBooks() throws Exception {
        mvc.perform(get("/books")).andExpect(status().isOk());
        mvc.perform(post("/books/101/reserve")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "student", roles = {"STUDENT"})
    void studentCannotAddBook() throws Exception {
        mvc.perform(post("/books").contentType(MediaType.APPLICATION_JSON)
                .content("{"title":"X","author":"Y","isbn":"Z","available":true}"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithMockUser(username = "librarian", roles = {"LIBRARIAN"})
    void librarianCanAddAndViewReservations() throws Exception {
        mvc.perform(post("/books").contentType(MediaType.APPLICATION_JSON)
                .content("{"title":"X","author":"Y","isbn":"Z","available":true}"))
                .andExpect(status().isOk());
        mvc.perform(get("/reservations")).andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void adminCanDeleteBook() throws Exception {
        mvc.perform(delete("/books/101")).andExpect(status().isOk());
    }

    @Test
    void loginFailure() throws Exception {
        mvc.perform(post("/login").param("username", "bad").param("password", "creds"))
                .andExpect(status().is3xxRedirection());
    }
}
