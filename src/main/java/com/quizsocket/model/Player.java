package com.quizsocket.model;

import java.util.concurrent.atomic.AtomicInteger;

public class Player {
    private final String id;
    private final String name;
    private final AtomicInteger score = new AtomicInteger(0);

    public Player(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public int getScore() { return score.get(); }
    public int addScore(int points) { return score.addAndGet(points); }
}
