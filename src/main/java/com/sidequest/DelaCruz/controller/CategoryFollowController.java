package com.sidequest.DelaCruz.controller;

import com.sidequest.DelaCruz.entity.CategoryFollow;
import com.sidequest.DelaCruz.service.CategoryFollowService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/category-follows")
public class CategoryFollowController {

    private final CategoryFollowService service;

    public CategoryFollowController(CategoryFollowService service) {
        this.service = service;
    }

    @GetMapping("/user/{userId}")
    public List<CategoryFollow> listForUser(@PathVariable Integer userId) {
        return service.listForUser(userId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryFollow follow(@Valid @RequestBody CategoryFollow body) {
        return service.follow(body);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unfollow(@PathVariable Integer id) {
        service.unfollow(id);
    }
}
