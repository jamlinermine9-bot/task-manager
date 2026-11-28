package com.devsecops.taskmanager.service;

import com.devsecops.taskmanager.exception.TaskNotFoundException;
import com.devsecops.taskmanager.model.Task;
import com.devsecops.taskmanager.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository repository;

    @InjectMocks
    private TaskService service;

    @Test
    void findAll_retourneToutesLesTaches() {
        when(repository.findAll()).thenReturn(List.of(new Task("A", "a"), new Task("B", "b")));

        List<Task> result = service.findAll();

        assertEquals(2, result.size());
    }

    @Test
    void findById_tacheExistante() {
        Task task = new Task("Test", "desc");
        when(repository.findById(1L)).thenReturn(Optional.of(task));

        assertEquals("Test", service.findById(1L).getTitle());
    }

    @Test
    void findById_tacheInexistante_leveException() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(TaskNotFoundException.class, () -> service.findById(99L));
    }

    @Test
    void create_sauvegardeLaTache() {
        Task task = new Task("Nouvelle", "desc");
        when(repository.save(any(Task.class))).thenReturn(task);

        Task result = service.create(task);

        assertEquals("Nouvelle", result.getTitle());
        verify(repository).save(task);
    }

    @Test
    void update_modifieLesChamps() {
        Task existing = new Task("Ancien", "ancienne desc");
        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        Task data = new Task("Nouveau", "nouvelle desc");
        data.setCompleted(true);

        Task result = service.update(1L, data);

        assertEquals("Nouveau", result.getTitle());
        assertEquals("nouvelle desc", result.getDescription());
        assertTrue(result.isCompleted());
    }

    @Test
    void toggleCompleted_inverseLEtat() {
        Task task = new Task("T", "d");
        when(repository.findById(1L)).thenReturn(Optional.of(task));
        when(repository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        assertFalse(task.isCompleted());
        assertTrue(service.toggleCompleted(1L).isCompleted());
    }

    @Test
    void delete_supprimeLaTache() {
        Task task = new Task("T", "d");
        when(repository.findById(1L)).thenReturn(Optional.of(task));

        service.delete(1L);

        verify(repository).delete(task);
    }

    @Test
    void delete_tacheInexistante_leveException() {
        when(repository.findById(5L)).thenReturn(Optional.empty());

        assertThrows(TaskNotFoundException.class, () -> service.delete(5L));
    }
}
