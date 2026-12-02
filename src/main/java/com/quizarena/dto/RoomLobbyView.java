package com.quizarena.dto;

import com.quizarena.entity.RoomStatus;

import java.util.List;

public record RoomLobbyView(
        String roomCode,
        String hostUsername,
        String hostFullName,
        int currentPlayers,
        int maxPlayers,
        RoomStatus status,
        boolean host,
        String createdAt,
        List<ParticipantView> participants
) {
}
