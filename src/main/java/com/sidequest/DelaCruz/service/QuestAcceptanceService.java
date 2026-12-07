package com.sidequest.DelaCruz.service;

import com.sidequest.DelaCruz.entity.QuestAcceptance;
import com.sidequest.DelaCruz.repository.QuestAcceptanceRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class QuestAcceptanceService {

    // Which status may follow which. A finished status (completed, rejected, cancelled) is final.
    private static final Map<String, Set<String>> TRANSITIONS = Map.of(
            "requested", Set.of("accepted", "rejected", "cancelled"),
            "accepted", Set.of("in_progress", "cancelled"),
            "in_progress", Set.of("completed", "cancelled"),
            "completed", Set.of(),
            "rejected", Set.of(),
            "cancelled", Set.of()
    );

    private final QuestAcceptanceRepository repo;
    private final NotificationService notifications;

    public QuestAcceptanceService(QuestAcceptanceRepository repo, NotificationService notifications) {
        this.repo = repo;
        this.notifications = notifications;
    }

    public List<QuestAcceptance> forAdventurer(Integer adventurerId, String status) {
        if (status == null) {
            return repo.findByAdventurerId(adventurerId);
        }
        if (!TRANSITIONS.containsKey(status)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Status must be one of " + TRANSITIONS.keySet());
        }
        return repo.findByAdventurerIdAndStatus(adventurerId, status);
    }

    public List<QuestAcceptance> forQuest(Integer questId) {
        return repo.findByQuestId(questId);
    }

    // "Request Listing"
    public QuestAcceptance request(QuestAcceptance body) {
        if (repo.existsByQuestIdAndAdventurerId(body.getQuestId(), body.getAdventurerId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Already requested this quest");
        }
        body.setId(0);
        body.setStatus("requested"); // a new request always starts as requested
        return repo.save(body);
    }

    // @Transactional: if the notification fails, the status change is rolled back too
    @Transactional
    public QuestAcceptance changeStatus(Integer id, String newStatus) {
        QuestAcceptance a = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Acceptance not found"));

        Set<String> allowed = TRANSITIONS.get(a.getStatus());
        if (!TRANSITIONS.containsKey(newStatus)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Status must be one of " + TRANSITIONS.keySet());
        }
        if (allowed == null || !allowed.contains(newStatus)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Cannot change from " + a.getStatus() + " to " + newStatus + ". Allowed: " + allowed);
        }

        a.setStatus(newStatus);
        QuestAcceptance saved = repo.save(a);

        // Tell the adventurer when the poster (or the system) moves their quest forward
        String message = switch (newStatus) {
            case "accepted" -> "Your request was accepted.";
            case "rejected" -> "Your request was rejected.";
            case "in_progress" -> "Your quest is funded and in progress.";
            case "completed" -> "Your quest was marked as done.";
            default -> null;
        };
        if (message != null) {
            notifications.notifyUser(saved.getAdventurerId(), saved.getQuestId(), "quest_" + newStatus, message);
        }
        return saved;
    }
}
