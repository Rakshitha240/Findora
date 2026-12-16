package com.findora;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Base64;
import java.util.UUID;

import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ImageUploadIntegrationTest {

    private static final byte[] PNG = Base64.getDecoder().decode(
            "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8DwHwAFAAH/q842iQAAAABJRU5ErkJggg==");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void uploadPhotoAndAttachToLostAndFoundReports() throws Exception {
        String token = registerAndLogin();
        long categoryId = firstCategoryId(token);
        String imagePath = uploadPng(token);
        String title = "Photo integration item " + UUID.randomUUID().toString().substring(0, 8);

        MvcResult lostResult = mockMvc.perform(post("/api/items")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(itemBody("LOST", title, categoryId, imagePath)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.imagePath").value(imagePath))
                .andReturn();
        long lostId = objectMapper.readTree(lostResult.getResponse().getContentAsString()).get("id").asLong();

        MvcResult foundResult = mockMvc.perform(post("/api/items")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(itemBody("FOUND", title, categoryId, imagePath)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.imagePath").value(imagePath))
                .andReturn();
        long foundId = objectMapper.readTree(foundResult.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(get("/api/items/" + lostId + "/matches")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].lostItemId").value(lostId))
                .andExpect(jsonPath("$[0].foundItemId").value(foundId))
                .andExpect(jsonPath("$[0].lostImagePath").value(imagePath))
                .andExpect(jsonPath("$[0].foundImagePath").value(imagePath));
    }

    @Test
    void uploadEndpointRejectsAnonymousAndInvalidFiles() throws Exception {
        mockMvc.perform(multipart("/api/items/images")
                        .file(new MockMultipartFile("file", "photo.png", "image/png", PNG)))
                .andExpect(status().isUnauthorized());

        String token = registerAndLogin();
        mockMvc.perform(multipart("/api/items/images")
                        .file(new MockMultipartFile("file", "notes.txt", "text/plain", "not an image".getBytes()))
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isBadRequest());
    }

    private String registerAndLogin() throws Exception {
        String username = "photo_" + UUID.randomUUID().toString().substring(0, 8);
        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"%s","password":"Student@123","fullName":"Photo Student"}
                                """.formatted(username)))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("token").asText();
    }

    private long firstCategoryId(String token) throws Exception {
        MvcResult result = mockMvc.perform(get("/api/categories")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get(0).get("id").asLong();
    }

    private String uploadPng(String token) throws Exception {
        MvcResult result = mockMvc.perform(multipart("/api/items/images")
                        .file(new MockMultipartFile("file", "photo.png", "image/png", PNG))
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.imagePath", matchesPattern("/uploads/[a-f0-9-]{36}\\.png")))
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("imagePath").asText();
    }

    private static String itemBody(String type, String title, long categoryId, String imagePath) {
        return """
                {
                  "itemType": "%s",
                  "title": "%s",
                  "description": "Photo workflow verification item",
                  "categoryId": %d,
                  "location": "Central Library",
                  "dateReported": "2026-12-16",
                  "imagePath": "%s"
                }
                """.formatted(type, title, categoryId, imagePath);
    }
}
