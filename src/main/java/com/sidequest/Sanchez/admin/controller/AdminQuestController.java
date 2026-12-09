package com.sidequest.Sanchez.admin.controller;

import com.sidequest.Sanchez.admin.dto.PendingQuestDto;
import com.sidequest.Sanchez.admin.dto.RejectQuestRequest;
import com.sidequest.Sanchez.admin.service.QuestModerationService;
import com.sidequest.Daugdaug.entity.QuestEnums.QuestStatus;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// The admin's Pending Quests page. Under /api/admin so it never mixes with the
// public Quest Board endpoints (GET /api/quests).
// Admin-only: AdminSession checks the logged-in user.
@RestController
@RequestMapping("/api/admin/quests")
@RequiredArgsConstructor
public class AdminQuestController {

	private final QuestModerationService moderationService;
	private final AdminSession adminSession;

	// GET /api/admin/quests (the PENDING queue), or ?status=REJECTED to see past rejections.
	@GetMapping
	public List<PendingQuestDto> getByStatus(@RequestParam(defaultValue = "PENDING") QuestStatus status, HttpSession session) {
		adminSession.requireAdmin(session);
		return moderationService.getByStatus(status);
	}

	// POST /api/admin/quests/{id}/approve -> OPEN, and the quest giver gets a notification.
	@PostMapping("/{id}/approve")
	public PendingQuestDto approve(@PathVariable Integer id, HttpSession session) {
		return moderationService.approve(id, adminSession.requireAdmin(session));
	}

	// POST /api/admin/quests/{id}/reject -> REJECTED, energy refunded, and the reason is sent to the quest giver.
	@PostMapping("/{id}/reject")
	public PendingQuestDto reject(@PathVariable Integer id, @Valid @RequestBody RejectQuestRequest request, HttpSession session) {
		return moderationService.reject(id, adminSession.requireAdmin(session), request.reason());
	}
}
