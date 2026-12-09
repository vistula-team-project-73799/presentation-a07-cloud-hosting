package com.vistula.taskmanager.repository;

import com.vistula.taskmanager.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}
