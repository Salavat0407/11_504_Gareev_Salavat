package ru.itis.spy.protocol;

import lombok.Getter;
import lombok.Setter;

@Getter
public class Player {
    private final int id;
    private final String name;
    @Setter
    private boolean ready;

    public Player(int id, String name) {
        this.id = id;
        this.name = name;
    }
}
