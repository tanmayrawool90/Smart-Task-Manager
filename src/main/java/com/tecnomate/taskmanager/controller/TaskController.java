package com.tecnomate.taskmanager.controller;

import com.tecnomate.taskmanager.Entity.Task;
import com.tecnomate.taskmanager.service.TaskService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    // ─── POST /tasks ──────────────────────────────────────────────────────────

    @PostMapping
    public ResponseEntity<Task> createTask(@Valid @RequestBody CreateTaskRequest request) {
        Task created = taskService.createTask(request.getTitle(), request.getDescription());
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // ─── PATCH /tasks/{id} ────────────────────────────────────────────────────

    @PatchMapping("/{id}")
    public ResponseEntity<Task> markComplete(@PathVariable Long id) {
        return taskService.markComplete(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ─── GET /tasks ───────────────────────────────────────────────────────────

    @GetMapping
    public ResponseEntity<List<Task>> getAllTasks() {
        return ResponseEntity.ok(taskService.getAllTasks());
    }

    // ─── Request DTO (kept close to the controller for simplicity) ────────────

    @Data
    public static class CreateTaskRequest {
        @NotBlank(message = "Title is required")
        private String title;

        private String description; // optional
    }
}