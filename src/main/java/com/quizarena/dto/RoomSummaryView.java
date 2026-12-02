package com.quizarena.dto;

import com.quizarena.entity.RoomStatus;

public record RoomSummaryView(
        String roomCode,
        String hostUsername,
        int currentPlayers,
        int maxPlayers,
        RoomStatus status,
        boolean host
) {
}
