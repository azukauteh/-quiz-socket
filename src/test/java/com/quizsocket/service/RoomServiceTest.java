package com.quizsocket.service;

import com.quizsocket.model.Player;
import com.quizsocket.model.Room;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.NoSuchElementException;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class RoomServiceTest {

    private RoomService roomService;

    @BeforeEach
    void setUp() {
        roomService = new RoomService(new QuestionBank());
    }

    @Test
    void createRoom_generatesSixCharUppercaseCodeFromSafeAlphabet() {
        Room room = roomService.createRoom("Host");

        assertEquals(6, room.getCode().length());
        assertEquals(room.getCode(), room.getCode().toUpperCase());
        // 0 / O / 1 / I are excluded from the code alphabet on purpose -
        // they're visually ambiguous when a player is typing a shared code in.
        assertFalse(room.getCode().matches(".*[01OI].*"),
                "room code should never contain visually ambiguous characters 0/O/1/I: " + room.getCode());
    }

    @Test
    void createRoom_generatesUniqueCodesAcrossManyRooms() {
        Set<String> codes = new HashSet<>();
        for (int i = 0; i < 200; i++) {
            codes.add(roomService.createRoom("Host " + i).getCode());
        }
        assertEquals(200, codes.size(), "expected 200 distinct room codes, got a collision");
    }

    @Test
    void createRoom_addsHostAsFirstPlayer() {
        Room room = roomService.createRoom("Zukks");

        assertEquals(1, room.getPlayers().size());
        Player host = room.getPlayers().get(room.getHostPlayerId());
        assertNotNull(host);
        assertEquals("Zukks", host.getName());
    }

    @Test
    void createRoom_givesEachRoomItsOwnShuffledQuestionCopy() {
        Room roomA = roomService.createRoom("A");
        Room roomB = roomService.createRoom("B");

        // Same question BANK, but each room gets an independent list instance -
        // mutating one room's question list must never leak into another room's.
        assertNotSame(roomA.getQuestions(), roomB.getQuestions());
        assertEquals(roomA.getQuestions().size(), roomB.getQuestions().size());
    }

    @Test
    void getRoom_isCaseAndWhitespaceInsensitive() {
        Room room = roomService.createRoom("Host");
        String code = room.getCode();

        Room found = roomService.getRoom("  " + code.toLowerCase() + "  ");

        assertSame(room, found);
    }

    @Test
    void getRoom_throwsForUnknownCode() {
        assertThrows(NoSuchElementException.class, () -> roomService.getRoom("ZZZZZZ"));
    }

    @Test
    void joinRoom_addsPlayerAndReturnsThem() {
        Room room = roomService.createRoom("Host");

        Player joined = roomService.joinRoom(room.getCode(), "Ada");

        assertEquals("Ada", joined.getName());
        assertEquals(2, room.getPlayers().size());
        assertSame(joined, room.getPlayers().get(joined.getId()));
    }

    @Test
    void joinRoom_rejectedOnceGameHasStarted() {
        Room room = roomService.createRoom("Host");
        room.setState(Room.State.IN_PROGRESS);

        assertThrows(IllegalStateException.class, () -> roomService.joinRoom(room.getCode(), "Latecomer"));
    }

    @Test
    void joinRoom_rejectedOnceGameHasFinished() {
        Room room = roomService.createRoom("Host");
        room.setState(Room.State.FINISHED);

        assertThrows(IllegalStateException.class, () -> roomService.joinRoom(room.getCode(), "Latecomer"));
    }

    @Test
    void joinRoom_throwsForUnknownCode() {
        assertThrows(NoSuchElementException.class, () -> roomService.joinRoom("ZZZZZZ", "Ghost"));
    }
}
