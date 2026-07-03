package com.github.khopland.sse_update;

import com.github.khopland.sseupdate.SseUpdateEvent;
import com.github.khopland.sseupdate.SseUpdatePublisher;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.StreamSupport;

@RestController
public class TaskController {
    private static final String CLIENT_ID_HEADER = "X-SSE-Client-ID";

    private final TaskRepository taskRepository;
    private final SseUpdatePublisher updatePublisher;

    public TaskController(TaskRepository taskRepository, SseUpdatePublisher updatePublisher) {
        this.taskRepository = taskRepository;
        this.updatePublisher = updatePublisher;
    }

    @GetMapping("/task")
    public List<Task> getTasks() {
        return StreamSupport.stream(taskRepository.findAll().spliterator(), false).toList();
    }

    @GetMapping("/task/{id}")
    public Task getTask(@PathVariable long id) {
        return taskRepository.findById(id).orElse(null);
    }

    @PostMapping("/task")
    public Task saveTask(
            @RequestHeader(value = CLIENT_ID_HEADER, required = false) String clientId,
            @RequestBody Task task
    ) {
        var savedTask = taskRepository.save(task);
        publish("created", savedTask.getId(), clientId);
        return savedTask;
    }

    @PutMapping("/task/{id}")
    public Task updateTask(
            @RequestHeader(value = CLIENT_ID_HEADER, required = false) String clientId,
            @PathVariable long id,
            @RequestBody Task task
    ) {
        var updatedTask = taskRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Task " + id + " not found"));
        updatedTask.setDescription(task.getDescription());
        var savedTask = taskRepository.save(updatedTask);
        publish("updated", savedTask.getId(), clientId);
        return savedTask;
    }

    @DeleteMapping("/task/{id}")
    public void deleteTask(
            @RequestHeader(value = CLIENT_ID_HEADER, required = false) String clientId,
            @PathVariable long id
    ) {
        if (!taskRepository.existsById(id)) return;
        taskRepository.deleteById(id);
        publish("deleted", id, clientId);
    }

    @GetMapping("/task/count")
    public long getTaskCount() {
        return taskRepository.count();
    }

    private void publish(String action, Long resourceId, String clientId) {
        updatePublisher.publish(new SseUpdateEvent(
                "tasks",
                action,
                resourceId == null ? null : resourceId.toString(),
                clientId
        ));
    }
}
