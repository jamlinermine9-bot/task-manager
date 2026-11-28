package com.devsecops.taskmanager.service;

import com.devsecops.taskmanager.exception.TaskNotFoundException;
import com.devsecops.taskmanager.model.Task;
import com.devsecops.taskmanager.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskService {

    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    public List<Task> findAll() {
        return repository.findAll();
    }

    public Task findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
    }

    public Task create(Task task) {
        task.setId(null); // l'id est toujours genere par la base
        return repository.save(task);
    }

    public Task update(Long id, Task data) {
        Task existing = findById(id);
        existing.setTitle(data.getTitle());
        existing.setDescription(data.getDescription());
        existing.setCompleted(data.isCompleted());
        return repository.save(existing);
    }

    public Task toggleCompleted(Long id) {
        Task task = findById(id);
        task.setCompleted(!task.isCompleted());
        return repository.save(task);
    }

    public void delete(Long id) {
        Task task = findById(id);
        repository.delete(task);
    }
}
