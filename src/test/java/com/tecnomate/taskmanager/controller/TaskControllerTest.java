package com.tecnomate.taskmanager.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tecnomate.taskmanager.Entity.Task;
import com.tecnomate.taskmanager.Entity.TaskStatus;
import com.tecnomate.taskmanager.service.TaskService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TaskController.class)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TaskService taskService;

    @Test
    void createTask_shouldReturn201_whenTitleProvided() throws Exception {
        Task mockTask = new Task();
        mockTask.setTitle("Fix login bug");
        mockTask.setDescription("Short desc");
        mockTask.setStatus(TaskStatus.PENDING);

        when(taskService.createTask(any(), any())).thenReturn(mockTask);

        String body = objectMapper.writeValueAsString(
            new TaskController.CreateTaskRequest() {{ setTitle("Fix login bug"); setDescription("Short desc"); }}
        );

        mockMvc.perform(post("/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Fix login bug"))
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @Test
    void createTask_shouldReturn400_whenTitleMissing() throws Exception {
        mockMvc.perform(post("/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"description\": \"No title here\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void markComplete_shouldReturn200_whenTaskExists() throws Exception {
        Task mockTask = new Task();
        mockTask.setStatus(TaskStatus.COMPLETED);

        when(taskService.markComplete(1L)).thenReturn(Optional.of(mockTask));

        mockMvc.perform(patch("/tasks/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("COMPLETED"));
    }

    @Test
    void markComplete_shouldReturn404_whenTaskNotFound() throws Exception {
        when(taskService.markComplete(99L)).thenReturn(Optional.empty());

        mockMvc.perform(patch("/tasks/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void getAllTasks_shouldReturnList() throws Exception {
        Task t1 = new Task(); t1.setTitle("Task 1"); t1.setStatus(TaskStatus.PENDING);
        Task t2 = new Task(); t2.setTitle("Task 2"); t2.setStatus(TaskStatus.COMPLETED);

        when(taskService.getAllTasks()).thenReturn(List.of(t1, t2));

        mockMvc.perform(get("/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }
}