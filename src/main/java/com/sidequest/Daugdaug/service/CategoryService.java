package com.sidequest.Daugdaug.service;

import com.sidequest.Daugdaug.entity.Category;
import com.sidequest.Daugdaug.entity.QuestEnums.QuestStatus;
import com.sidequest.Daugdaug.repository.CategoryRepository;
import com.sidequest.Daugdaug.repository.QuestRepository;
import com.sidequest.common.web.BadRequestException;
import com.sidequest.common.web.NotFoundException;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@AllArgsConstructor
@Transactional(readOnly = true)
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final QuestRepository questRepository;

    public Category getCategory(int categoryId) {
        return findCategory(categoryId);
    }

    public List<Category> listCategories() {
        return categoryRepository.findAll();
    }

    @Transactional
    public Category findOrCreate(String name) {
        if (name == null || name.isBlank()) {
            throw new BadRequestException("Category name is required");
        }
        String normalizedName = name.trim();
        return categoryRepository.findByNameIgnoreCase(normalizedName).orElseGet(() -> {
            Category category = new Category();
            category.setName(normalizedName);
            return categoryRepository.save(category);
        });
    }

    public long countOpenQuests(int categoryId) {
        findCategory(categoryId);
        return questRepository.countByCategoryIdAndStatus(categoryId, QuestStatus.OPEN);
    }

    @Transactional
    public Category updateCategory(int categoryId, String name) {
        if (name == null || name.isBlank()) {
            throw new BadRequestException("Category name is required");
        }
        String normalizedName = name.trim();
        Category category = findCategory(categoryId);
        categoryRepository.findByNameIgnoreCase(normalizedName).ifPresent(existing -> {
            if (existing.getId() != categoryId) {
                throw new BadRequestException("A category with this name already exists");
            }
        });
        category.setName(normalizedName);
        return categoryRepository.save(category);
    }

    @Transactional
    public void deleteCategory(int categoryId) {
        categoryRepository.delete(findCategory(categoryId));
    }

    private Category findCategory(int categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new NotFoundException("Category " + categoryId + " not found"));
    }
}
