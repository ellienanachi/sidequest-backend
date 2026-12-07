package com.sidequest.DelaCruz.service;

import com.sidequest.DelaCruz.entity.SavedQuests;
import com.sidequest.DelaCruz.repository.SavedQuestRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class SavedQuestService {

    private final SavedQuestRepository repo;

    public SavedQuestService(SavedQuestRepository repo) {
        this.repo = repo;
    }

    public List<SavedQuests> listForUser(Integer userId) {
        return repo.findByUserIdOrderBySavedAtDesc(userId);
    }

    public SavedQuests save(SavedQuests body) {
        if (repo.existsByUserIdAndQuestId(body.getUserId(), body.getQuestId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Quest already saved");
        }
        body.setId(0);
        return repo.save(body);
    }

    public void remove(Integer id) {
        if (!repo.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Saved quest not found");
        }
        repo.deleteById(id);
    }
}
