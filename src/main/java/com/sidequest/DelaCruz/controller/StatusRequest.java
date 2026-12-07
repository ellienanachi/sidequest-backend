package com.sidequest.DelaCruz.controller;

import jakarta.validation.constraints.NotBlank;

public record StatusRequest(@NotBlank String status) {
}
