package ru.itis.spy.protocol;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class Delivery {
    private final Message message;
    private final Integer toId;
}
