package com.vistula.taskmanager.repository;

import com.vistula.taskmanager.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Spring Data generates the implementation at runtime:
 * findAll, findById, save, deleteById, existsById, count ... are ready to use.
 */
public interface TaskRepository extends JpaRepository<Task, Long> {
}
