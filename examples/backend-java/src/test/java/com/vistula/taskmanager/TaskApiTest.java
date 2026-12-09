package com.vistula.taskmanager;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Automated API tests. Each test runs in a transaction that is rolled back,
 * so tests do not affect each other. Run with:  ./mvnw test
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TaskApiTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void getAllTasksReturns200AndSampleData() throws Exception {
        mvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(4))));
    }

    @Test
    void getTaskByIdReturnsTask() throws Exception {
        mvc.perform(get("/api/tasks/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Fuzzy Logic homework")))
                .andExpect(jsonPath("$.categoryName", is("University")));
    }

    @Test
    void getMissingTaskReturns404() throws Exception {
        mvc.perform(get("/api/tasks/9999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message", is("Task 9999 not found")));
    }

    @Test
    void invalidIdReturns400() throws Exception {
        mvc.perform(get("/api/tasks/abc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void createTaskReturns201WithLocation() throws Exception {
        String body = "{\"title\":\"New task\",\"description\":\"test\",\"completed\":false,\"categoryId\":2}";
        mvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.title", is("New task")))
                .andExpect(jsonPath("$.categoryName", is("Work")));
    }

    @Test
    void createTaskWithoutTitleReturns400() throws Exception {
        String body = "{\"title\":\"\",\"categoryId\":1}";
        mvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.title", is("title is required")));
    }

    @Test
    void createTaskWithUnknownCategoryReturns400() throws Exception {
        String body = "{\"title\":\"X\",\"categoryId\":999}";
        mvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message", is("Category 999 does not exist")));
    }

    @Test
    void createTaskWithoutCategoryReturns400() throws Exception {
        String body = "{\"title\":\"No category\"}";
        mvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.categoryId", is("categoryId is required")));
    }

    @Test
    void updateTaskReturns200() throws Exception {
        String body = "{\"title\":\"Updated\",\"description\":null,\"completed\":true,\"categoryId\":3}";
        mvc.perform(put("/api/tasks/2").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("Updated")))
                .andExpect(jsonPath("$.completed", is(true)))
                .andExpect(jsonPath("$.categoryName", is("Personal")));
    }

    @Test
    void updateMissingTaskReturns404() throws Exception {
        String body = "{\"title\":\"Updated\",\"categoryId\":1}";
        mvc.perform(put("/api/tasks/9999").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteTaskReturns204ThenTaskIsGone() throws Exception {
        mvc.perform(delete("/api/tasks/4")).andExpect(status().isNoContent());
        mvc.perform(get("/api/tasks/4")).andExpect(status().isNotFound());
    }

    @Test
    void deleteMissingTaskReturns404() throws Exception {
        mvc.perform(delete("/api/tasks/9999")).andExpect(status().isNotFound());
    }

    @Test
    void filterByTitle() throws Exception {
        mvc.perform(get("/api/tasks").param("title", "readme"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].title", is("Write README")));
    }

    @Test
    void filterByCategoryAndStatus() throws Exception {
        mvc.perform(get("/api/tasks").param("categoryId", "1").param("completed", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].categoryName", everyItem(is("University"))));
    }

    @Test
    void infoEndpoint() throws Exception {
        mvc.perform(get("/api/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId", is("73799")))
                .andExpect(jsonPath("$.applicationName", is("Task Manager REST API")))
                .andExpect(jsonPath("$.version", is("1.0.0")));
    }
}
