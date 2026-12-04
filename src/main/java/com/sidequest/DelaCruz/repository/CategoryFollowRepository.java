package com.sidequest.DelaCruz.repository;

import com.sidequest.DelaCruz.entity.CategoryFollow;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CategoryFollowRepository extends JpaRepository<CategoryFollow, Integer> {

    List<CategoryFollow> findByUserId(Integer userId);

    boolean existsByUserIdAndCategoryId(Integer userId, Integer categoryId);
}
