package com.sidequest.Sanchez.admin.controller;

import com.sidequest.Daugdaug.entity.UserEnums.Status;
import com.sidequest.Sanchez.admin.dto.ModerateUserRequest;
import com.sidequest.Sanchez.admin.dto.ModeratedUserDto;
import com.sidequest.Sanchez.admin.service.UserModerationService;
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

// The admin's Users page: suspend, ban or reinstate a student.
// Admin-only: AdminSession checks the logged-in user.
@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

	private final UserModerationService moderationService;
	private final AdminSession adminSession;

	// GET /api/admin/users (everyone, A to Z), or ?status=SUSPENDED / BANNED to see who to reinstate.
	@GetMapping
	public List<ModeratedUserDto> getUsers(@RequestParam(required = false) Status status, HttpSession session) {
		adminSession.requireAdmin(session);
		return moderationService.getUsers(status);
	}

	// POST /api/admin/users/{id}/suspend -> SUSPENDED until an admin reinstates them.
	@PostMapping("/{id}/suspend")
	public ModeratedUserDto suspend(@PathVariable Integer id, @Valid @RequestBody ModerateUserRequest request, HttpSession session) {
		return moderationService.suspend(id, adminSession.requireAdmin(session), request.reason());
	}

	// POST /api/admin/users/{id}/ban -> BANNED.
	@PostMapping("/{id}/ban")
	public ModeratedUserDto ban(@PathVariable Integer id, @Valid @RequestBody ModerateUserRequest request, HttpSession session) {
		return moderationService.ban(id, adminSession.requireAdmin(session), request.reason());
	}

	// POST /api/admin/users/{id}/reinstate -> ACTIVE again.
	@PostMapping("/{id}/reinstate")
	public ModeratedUserDto reinstate(@PathVariable Integer id, HttpSession session) {
		return moderationService.reinstate(id, adminSession.requireAdmin(session));
	}
}
