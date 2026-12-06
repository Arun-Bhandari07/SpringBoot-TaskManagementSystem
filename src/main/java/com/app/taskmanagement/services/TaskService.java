package com.app.taskmanagement.services;

import com.app.taskmanagement.dtos.TaskRequest;
import com.app.taskmanagement.dtos.TaskResponse;
import com.app.taskmanagement.entities.Category;
import com.app.taskmanagement.entities.Task;
import com.app.taskmanagement.entities.User;
import com.app.taskmanagement.enums.UserRole;
import com.app.taskmanagement.exceptions.ResourceNotFoundException;
import com.app.taskmanagement.repositories.CategoryRepository;
import com.app.taskmanagement.repositories.TaskRepository;
import com.app.taskmanagement.repositories.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;

    public TaskService(TaskRepository taskRepository,
                       UserRepository userRepository,
                       CategoryRepository categoryRepository) {
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public List<TaskResponse> findAll(User currentUser) {
        List<Task> tasks = isAdmin(currentUser)
                ? taskRepository.findAll()
                : taskRepository.findAllByUserId(currentUser.getId());
        return tasks.stream().map(TaskResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public TaskResponse findById(Long id, User currentUser) {
        return TaskResponse.from(getVisibleTask(id, currentUser));
    }

    @Transactional
    public TaskResponse create(TaskRequest request, User currentUser) {
        Task task = new Task();
        applyRequest(task, request, currentUser);
        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse update(Long id, TaskRequest request, User currentUser) {
        Task task = getVisibleTask(id, currentUser);
        applyRequest(task, request, currentUser);
        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional
    public void delete(Long id, User currentUser) {
        taskRepository.delete(getVisibleTask(id, currentUser));
    }

    private void applyRequest(Task task, TaskRequest request, User currentUser) {
        task.setTitle(request.title());
        task.setDescription(request.description());
        task.setStatus(request.status());
        if (isAdmin(currentUser)) {
            if (request.userId() != null) {
                task.setUser(getUser(request.userId()));
            } else if (task.getUser() == null) {
                task.setUser(currentUser);
            }
        } else {
            task.setUser(currentUser);
        }
        task.setCategory(request.categoryId() != null ? getCategory(request.categoryId()) : null);
    }

    private Task getVisibleTask(Long id, User currentUser) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
        if (!isAdmin(currentUser) && (task.getUser() == null || !task.getUser().getId().equals(currentUser.getId()))) {
            throw new ResourceNotFoundException("Task not found with id: " + id);
        }
        return task;
    }

    private boolean isAdmin(User user) {
        return user.getRole() == UserRole.ADMIN;
    }

    private User getUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    private Category getCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + id));
    }
}
