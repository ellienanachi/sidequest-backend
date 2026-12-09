package com.sidequest.DelaCruz.service;

import com.sidequest.Daugdaug.entity.Quest;
import com.sidequest.Daugdaug.entity.QuestEnums.QuestStatus;
import com.sidequest.Daugdaug.repository.QuestRepository;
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
    private final QuestRepository quests;

    public QuestAcceptanceService(QuestAcceptanceRepository repo, NotificationService notifications,
                                  QuestRepository quests) {
        this.repo = repo;
        this.notifications = notifications;
        this.quests = quests;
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
        Quest quest = findQuest(body.getQuestId());
        if (quest.getPoster().getId() == body.getAdventurerId()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "You can't request your own quest");
        }
        if (quest.getStatus() != QuestStatus.OPEN) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This quest isn't open for requests");
        }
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

        String oldStatus = a.getStatus();
        a.setStatus(newStatus);
        QuestAcceptance saved = repo.save(a);
        updateQuest(saved.getQuestId(), oldStatus, newStatus);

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

    // The quest follows the person doing it: off the Quest Board once someone is picked,
    // COMPLETED when it's done (so it can be reposted), and back to OPEN if they drop out.
    private void updateQuest(int questId, String oldStatus, String newStatus) {
        Quest quest = findQuest(questId);
        if (newStatus.equals("accepted")) {
            quest.setStatus(QuestStatus.ACCEPTED);
        } else if (newStatus.equals("completed")) {
            quest.setStatus(QuestStatus.COMPLETED);
        } else if (newStatus.equals("cancelled") && !oldStatus.equals("requested")
                && quest.getStatus() == QuestStatus.ACCEPTED) {
            quest.setStatus(QuestStatus.OPEN);
        } else {
            return;
        }
        quests.save(quest);
    }

    private Quest findQuest(int questId) {
        return quests.findById(questId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Quest not found"));
    }
}
