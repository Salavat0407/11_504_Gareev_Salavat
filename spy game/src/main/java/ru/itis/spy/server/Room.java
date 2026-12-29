package ru.itis.spy.server;

import ru.itis.spy.game.Game;
import ru.itis.spy.protocol.Delivery;
import ru.itis.spy.protocol.Message;
import ru.itis.spy.protocol.Player;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

public class Room {
    private final List<Player> players = new ArrayList<>();
    private final Set<Integer> returned = new HashSet<>();
    private String code;
    private Game game;
    private int gameId;
    private boolean finished;

    private Player findPlayer(int id) {
        for (Player player : players) {
            if (player.getId() == id) {
                return player;
            }
        }
        return null;
    }

    public boolean contains(int id) {
        return findPlayer(id) != null;
    }

    public List<Delivery> handle(int id, Message message) {
        if (message == null || message.getType() == null || message.getType().isBlank()) {
            return error(id, "Не указан тип сообщения");
        }

        return switch (message.getType()) {
            case "CREATE_ROOM" -> enter(id, message, true);
            case "JOIN_ROOM" -> enter(id, message, false);
            case "SET_READY" -> setReady(id, message.getReady());
            case "START_GAME" -> startGame(id);
            case "QUESTION", "ANSWER", "CHAT", "GUESS", "VOTE" -> play(id, message);
            case "BACK_TO_LOBBY" -> backToLobby(id, message.getGameId());
            default -> error(id, "Неподдерживаемый тип сообщения");
        };
    }

    private List<Delivery> enter(int id, Message message, boolean create) {
        if (contains(id)) {
            return error(id, "Вы уже в комнате");
        }
        if (game != null) {
            return error(id, "Дождитесь возвращения игроков в лобби");
        }
        if (create && !players.isEmpty()) {
            return error(id, "Комната уже создана");
        }
        if (!create && (code == null || !code.equals(message.getCode()))) {
            return error(id, "Неверный код комнаты");
        }
        if (players.size() >= 6) {
            return error(id, "В комнате уже шесть игроков");
        }
        String name = message.getName();
        if (name == null || name.isBlank()) {
            return error(id, "Введите ник");
        }
        name = name.strip();
        for (Player player : players) {
            if (player.getName().equalsIgnoreCase(name)) {
                return error(id, "Этот ник уже занят");
            }
        }
        if (create) {
            code = String.valueOf(ThreadLocalRandom.current().nextInt(1000, 10000));
        }
        players.add(new Player(id, name));
        return roomState(null);
    }

    private List<Delivery> setReady(int id, Boolean ready) {
        Player player = findPlayer(id);
        if (player == null || game != null) {
            return error(id, "Готовность можно изменить только в лобби");
        }
        if (ready == null) {
            return error(id, "Не указана готовность");
        }
        player.setReady(ready);
        return roomState(null);
    }

    private List<Delivery> startGame(int id) {
        if (players.isEmpty() || players.get(0).getId() != id) {
            return error(id, "Начать игру может только создатель комнаты");
        }
        if (game != null) {
            return error(id, "Партия уже запущена");
        }
        if (players.size() < 3) {
            return error(id, "Нужно хотя бы три игрока");
        }
        for (Player player : players) {
            if (!player.isReady()) {
                return error(id, "Ещё не все игроки готовы");
            }
        }
        game = new Game();
        gameId++;
        return game.start(gameId, new ArrayList<>(players));
    }

    private List<Delivery> play(int id, Message message) {
        if (!contains(id) || game == null || finished) {
            return error(id, "Вы не участвуете в активной партии");
        }
        if (message.getGameId() == null || message.getStep() == null) {
            return error(id, "Нужны номер партии и текущий шаг");
        }
        String type = message.getType();
        if (("QUESTION".equals(type) || "VOTE".equals(type)) && message.getTargetId() == null) {
            return error(id, "Укажите номер игрока");
        }
        if (("QUESTION".equals(type) || "ANSWER".equals(type) || "CHAT".equals(type))
                && (message.getText() == null || message.getText().isBlank())) {
            return error(id, "Введите текст сообщения");
        }
        return checkResult(game.handle(id, message));
    }

    public List<Delivery> onTimeout(int expectedGameId, int step) {
        if (game == null || finished) {
            return List.of();
        }
        return checkResult(game.onTimeout(expectedGameId, step));
    }

    private List<Delivery> checkResult(List<Delivery> deliveries) {
        for (Delivery delivery : deliveries) {
            if ("RESULT".equals(delivery.getMessage().getType())) {
                finished = true;
            }
        }
        return deliveries;
    }

    private List<Delivery> backToLobby(int id, Integer expectedGameId) {
        if (!contains(id) || !finished || expectedGameId == null || expectedGameId != gameId) {
            return error(id, "Нельзя вернуться из этой партии");
        }
        returned.add(id);
        if (returned.size() == players.size()) {
            return resetLobby(null);
        }
        return List.of();
    }

    public List<Delivery> leave(int id) {
        Player player = findPlayer(id);
        if (player == null) {
            return List.of();
        }
        players.remove(player);
        returned.remove(id);
        if (players.isEmpty()) {
            code = null;
        }
        if (game == null) {
            return roomState(null);
        }
        if (!finished) {
            game.cancel();
            return resetLobby("Партия отменена. Вышел игрок " + player.getName());
        }
        if (returned.size() == players.size()) {
            return resetLobby(null);
        }
        return List.of();
    }

    private List<Delivery> resetLobby(String reason) {
        game = null;
        finished = false;
        returned.clear();
        for (Player player : players) {
            player.setReady(false);
        }
        return roomState(reason);
    }

    private List<Delivery> roomState(String reason) {
        List<Delivery> deliveries = new ArrayList<>();
        List<Player> roster = new ArrayList<>(players);
        for (Player player : roster) {
            Message state = new Message("ROOM_STATE");
            state.setSelfId(player.getId());
            state.setHostId(roster.get(0).getId());
            state.setCode(code);
            state.setPlayers(roster);
            state.setReason(reason);
            deliveries.add(new Delivery(state, player.getId()));
        }
        return deliveries;
    }

    private List<Delivery> error(int id, String text) {
        Message error = new Message("ERROR");
        error.setText(text);
        return List.of(new Delivery(error, id));
    }
}
