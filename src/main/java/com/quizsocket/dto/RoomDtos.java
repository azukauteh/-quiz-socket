package com.quizsocket.dto;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

public class RoomDtos {

    public record CreateRoomRequest(@NotBlank String hostName) {}

    public record JoinRoomRequest(@NotBlank String playerName) {}

    public record RoomCreatedResponse(String roomCode, String hostPlayerId) {}

    public record JoinedResponse(String playerId, String roomCode, List<String> currentPlayers) {}

    public record RoomInfoResponse(String roomCode, String state, List<String> players) {}
}
