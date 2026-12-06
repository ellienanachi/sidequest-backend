package com.sidequest.Daugdaug.controller;

import com.sidequest.Daugdaug.entity.Category;
import com.sidequest.Daugdaug.service.CategoryService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import com.sidequest.Daugdaug.controller.ApiDtos.CategoryResponse;

@RestController
@RequestMapping("/api/categories")
@AllArgsConstructor
public class CategoryController {
    private final CategoryService categoryService;

    public record CategoryRequest(String name) { }

    @GetMapping
    public List<CategoryResponse> list() {
        return categoryService.listCategories().stream().map(this::toResponse).toList();
    }

    @GetMapping("/{categoryId}")
    public CategoryResponse get(@PathVariable int categoryId) {
        return toResponse(categoryService.getCategory(categoryId));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse findOrCreate(@RequestBody CategoryRequest request) {
        return toResponse(categoryService.findOrCreate(request.name()));
    }

    @PutMapping("/{categoryId}")
    public CategoryResponse update(@PathVariable int categoryId, @RequestBody CategoryRequest request) {
        return toResponse(categoryService.updateCategory(categoryId, request.name()));
    }

    @GetMapping("/{categoryId}/open-quest-count")
    public long countOpenQuests(@PathVariable int categoryId) {
        return categoryService.countOpenQuests(categoryId);
    }

    @DeleteMapping("/{categoryId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable int categoryId) {
        categoryService.deleteCategory(categoryId);
    }

    private CategoryResponse toResponse(Category category) {
        return CategoryResponse.from(category, categoryService.countOpenQuests(category.getId()));
    }
}
