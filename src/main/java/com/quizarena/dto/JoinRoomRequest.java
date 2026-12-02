package com.quizarena.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

import java.util.Locale;

public class JoinRoomRequest {

    @NotBlank(message = "Room code is required")
    @Pattern(
        regexp = "^[A-Za-z0-9]{6}$",
        message = "Room code must be exactly 6 letters or numbers"
    )
    private String roomCode;

    public String getRoomCode() {
        return roomCode;
    }

    public void setRoomCode(String roomCode) {
        this.roomCode = roomCode == null
                ? null
                : roomCode.trim().toUpperCase(Locale.ROOT);
    }
}
