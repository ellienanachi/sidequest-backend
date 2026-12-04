package com.sidequest.DelaCruz.repository;

import com.sidequest.DelaCruz.entity.CategoryFollow;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryFollowRepository extends JpaRepository<CategoryFollow, Long> {

    List<CategoryFollow> findByUserId(Long userId);

    boolean existsByUserIdAndCategoryId(Long userId, Long categoryId);
}
