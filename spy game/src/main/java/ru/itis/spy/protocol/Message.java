package ru.itis.spy.protocol;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@NoArgsConstructor
@Getter
@Setter
public class Message {
    private String type;
    private String name;
    private String code;
    private Boolean ready;
    private Integer selfId;
    private Integer hostId;
    private List<Player> players;
    private String reason;
    private Integer gameId;
    private Integer step;
    private String role;
    private String location;
    private String phase;
    private Integer activeId;
    private List<Integer> targetIds;
    private Integer seconds;
    private Integer targetId;
    private Integer fromId;
    private String text;
    private Integer count;
    private Boolean hasVoted;
    private String winner;
    private Integer spyId;
    private List<VoteCount> votes;

    public Message(String type) {
        this.type = type;
    }
}
