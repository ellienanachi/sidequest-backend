package com.sidequest.hynes.quest.repository;

import com.sidequest.hynes.quest.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}
