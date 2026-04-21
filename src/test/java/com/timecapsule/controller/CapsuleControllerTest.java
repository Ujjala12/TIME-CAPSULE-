package com.timecapsule.controller;

import com.timecapsule.model.Capsule;
import com.timecapsule.repository.CapsuleRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class CapsuleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CapsuleRepository capsuleRepository;

    @Test
    @DisplayName("Home page loads")
    void homePage_loads() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attributeExists("capsule"));
    }

    @Test
    @DisplayName("Capsules page loads")
    void capsulesPage_loads() throws Exception {
        mockMvc.perform(get("/capsules"))
                .andExpect(status().isOk())
                .andExpect(view().name("capsules"))
                .andExpect(model().attributeExists("capsules"));
    }

    @Test
    @DisplayName("Valid form redirects to capsules")
    void validForm_redirects() throws Exception {
        mockMvc.perform(post("/capsules")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("author", "Alice")
                        .param("message", "Hello Future!")
                        .param("unlockDate", LocalDate.now().plusDays(10).toString()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/capsules"));
    }

    @Test
    @DisplayName("Empty name shows error")
    void emptyName_showsError() throws Exception {
        mockMvc.perform(post("/capsules")
                        .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                        .param("author", "")
                        .param("message", "Hello")
                        .param("unlockDate", LocalDate.now().plusDays(10).toString()))
                .andExpect(status().isOk())
                .andExpect(view().name("index"));
    }

    @Test
    @DisplayName("API creates capsule")
    void api_createCapsule() throws Exception {
        String json = "{\"author\":\"Alice\",\"message\":\"API test\",\"unlockDate\":\""
                + LocalDate.now().plusDays(10) + "\"}";

        mockMvc.perform(post("/api/capsules")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.author").value("Alice"));
    }

    @Test
    @DisplayName("API returns capsule list")
    void api_getAllCapsules() throws Exception {
        capsuleRepository.save(new Capsule("Bob", "Test", LocalDate.now().plusDays(30)));

        mockMvc.perform(get("/api/capsules"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @DisplayName("API returns 404 for missing capsule")
    void api_notFound() throws Exception {
        mockMvc.perform(get("/api/capsules/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").exists());
    }
}
