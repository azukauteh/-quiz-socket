package com.quizsocket.service;

import com.quizsocket.model.Player;
import com.quizsocket.model.Room;
import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RoomService {

    private static final String CODE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"; // no 0/O/1/I
    private static final int CODE_LENGTH = 6;
    private final SecureRandom random = new SecureRandom();

    private final Map<String, Room> rooms = new ConcurrentHashMap<>();
    private final QuestionBank questionBank;

    public RoomService(QuestionBank questionBank) {
        this.questionBank = questionBank;
    }

    public Room createRoom(String hostName) {
        String code = generateUniqueCode();
        String hostId = UUID.randomUUID().toString();
        Room room = new Room(code, hostId, questionBank.shuffled());
        room.getPlayers().put(hostId, new Player(hostId, hostName));
        rooms.put(code, room);
        return room;
    }

    public Room getRoom(String code) {
        Room room = rooms.get(normalize(code));
        if (room == null) {
            throw new NoSuchElementException("No room with code " + code);
        }
        return room;
    }

    public Player joinRoom(String code, String playerName) {
        Room room = getRoom(code);
        if (room.getState() != Room.State.WAITING) {
            throw new IllegalStateException("Room " + code + " already started or finished");
        }
        String playerId = UUID.randomUUID().toString();
        Player player = new Player(playerId, playerName);
        room.getPlayers().put(playerId, player);
        return player;
    }

    private String normalize(String code) {
        return code == null ? null : code.trim().toUpperCase();
    }

    private String generateUniqueCode() {
        String code;
        do {
            StringBuilder sb = new StringBuilder(CODE_LENGTH);
            for (int i = 0; i < CODE_LENGTH; i++) {
                sb.append(CODE_ALPHABET.charAt(random.nextInt(CODE_ALPHABET.length())));
            }
            code = sb.toString();
        } while (rooms.containsKey(code));
        return code;
    }
}
