package com.tecnomate.taskmanager.service;

import com.tecnomate.taskmanager.Entity.Task;
import com.tecnomate.taskmanager.Entity.TaskStatus;
import com.tecnomate.taskmanager.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TaskService {

    private final TaskRepository taskRepository;
    private final AiSummaryService aiSummaryService;

    public TaskService(TaskRepository taskRepository, AiSummaryService aiSummaryService) {
        this.taskRepository = taskRepository;
        this.aiSummaryService = aiSummaryService;
    }

    /**
     * Create a new task. If description is long enough, generate an AI summary.
     */
    public Task createTask(String title, String description) {
        Task task = new Task();
        task.setTitle(title);
        task.setDescription(description);

        // AI smart feature: generate a concise summary for lengthy descriptions
        String summary = aiSummaryService.generateSummary(title, description);
        task.setAiSummary(summary);

        return taskRepository.save(task);
    }

    /**
     * Mark a task as completed (PATCH /tasks/{id}).
     * Returns empty Optional if task not found.
     */
    public Optional<Task> markComplete(Long id) {
        return taskRepository.findById(id).map(task -> {
            task.setStatus(TaskStatus.COMPLETED);
            return taskRepository.save(task);
        });
    }

    /**
     * Get all tasks.
     */
    @Transactional(readOnly = true)
    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }
}