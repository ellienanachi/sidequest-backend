package com.sidequest.DelaCruz.service;

import com.sidequest.DelaCruz.entity.CategoryFollow;
import com.sidequest.DelaCruz.repository.CategoryFollowRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CategoryFollowService {

    private final CategoryFollowRepository repo;

    public CategoryFollowService(CategoryFollowRepository repo) {
        this.repo = repo;
    }

    public List<CategoryFollow> listForUser(Integer userId) {
        return repo.findByUserId(userId);
    }

    public CategoryFollow follow(CategoryFollow body) {
        if (repo.existsByUserIdAndCategoryId(body.getUserId(), body.getCategoryId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Already following this category");
        }
        body.setId(0); // never let the client choose the id
        return repo.save(body);
    }

    public void unfollow(Integer id) {
        if (!repo.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Follow not found");
        }
        repo.deleteById(id);
    }
}
