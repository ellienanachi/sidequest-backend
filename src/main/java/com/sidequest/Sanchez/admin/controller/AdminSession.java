package com.sidequest.Sanchez.admin.controller;

import com.sidequest.Daugdaug.entity.UserEnums.Role;
import com.sidequest.Daugdaug.repository.UsersRepository;
import com.sidequest.common.web.BadRequestException;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

// Every admin endpoint asks this first. The admin is whoever is logged in,
// never an adminId sent in the request body.
@Component
@RequiredArgsConstructor
public class AdminSession {

	private final UsersRepository usersRepository;

	public int requireAdmin(HttpSession session) {
		if (session == null || session.getAttribute("userId") == null) {
			throw new BadRequestException("Login is required");
		}
		int userId = (Integer) session.getAttribute("userId");
		boolean isAdmin = usersRepository.findById(userId)
				.map(user -> user.getRole() == Role.ADMIN)
				.orElse(false);
		if (!isAdmin) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only an admin can do this");
		}
		return userId;
	}
}
