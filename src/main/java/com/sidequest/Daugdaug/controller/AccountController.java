package com.sidequest.Daugdaug.controller;

import com.sidequest.Daugdaug.entity.Users;
import com.sidequest.Daugdaug.service.AccountService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.ResponseStatus;

import com.sidequest.Daugdaug.controller.ApiDtos.UserResponse;

@RestController
@RequestMapping("/api/accounts")
@AllArgsConstructor
public class AccountController {
    private final AccountService accountService;

    public record RegisterRequest(String email, String password, String fullName, String idPhotoUrl) { }
    public record LoginRequest(String email, String password) { }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@RequestBody RegisterRequest request) {
        Users user = accountService.register(request.email(), request.password(), request.fullName(), request.idPhotoUrl());
        return UserResponse.from(user);
    }

    @PostMapping("/login")
    public UserResponse login(@RequestBody LoginRequest request, HttpServletRequest httpRequest) {
        HttpSession session = httpRequest.getSession(true);
        return UserResponse.from(accountService.login(request.email(), request.password(), session));
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(HttpServletRequest request) {
        accountService.logout(request.getSession(false));
    }
}
