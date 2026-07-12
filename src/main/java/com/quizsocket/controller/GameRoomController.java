package com.quizsocket.controller;

import com.quizsocket.dto.RoomDtos.*;
import com.quizsocket.model.Player;
import com.quizsocket.model.Room;
import com.quizsocket.service.RoomService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/rooms")
public class GameRoomController {

    private final RoomService roomService;

    public GameRoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @PostMapping
    public RoomCreatedResponse createRoom(@Valid @RequestBody CreateRoomRequest request) {
        Room room = roomService.createRoom(request.hostName());
        return new RoomCreatedResponse(room.getCode(), room.getHostPlayerId());
    }

    @PostMapping("/{code}/join")
    public JoinedResponse joinRoom(@PathVariable String code, @Valid @RequestBody JoinRoomRequest request) {
        Player player = roomService.joinRoom(code, request.playerName());
        Room room = roomService.getRoom(code);
        List<String> names = room.getPlayers().values().stream().map(Player::getName).toList();
        return new JoinedResponse(player.getId(), room.getCode(), names);
    }

    @GetMapping("/{code}")
    public RoomInfoResponse getRoom(@PathVariable String code) {
        Room room = roomService.getRoom(code);
        List<String> names = room.getPlayers().values().stream().map(Player::getName).toList();
        return new RoomInfoResponse(room.getCode(), room.getState().name(), names);
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<String> handleNotFound(NoSuchElementException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<String> handleConflict(IllegalStateException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ex.getMessage());
    }
}
