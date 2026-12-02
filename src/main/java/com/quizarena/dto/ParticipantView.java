package com.quizarena.dto;

public record ParticipantView(
        String username,
        String fullName,
        boolean host,
        boolean currentUser,
        String joinedAt
) {
}
