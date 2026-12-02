package com.quizarena.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public class CreateRoomRequest {

    @NotNull(message = "Maximum players is required")
    @Min(value = 2, message = "Room must allow at least 2 players")
    @Max(value = 20, message = "Room can allow at most 20 players")
    private Integer maxPlayers = 4;

    public Integer getMaxPlayers() {
        return maxPlayers;
    }

    public void setMaxPlayers(Integer maxPlayers) {
        this.maxPlayers = maxPlayers;
    }
}
