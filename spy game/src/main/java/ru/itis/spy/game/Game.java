package ru.itis.spy.game;

import ru.itis.spy.protocol.Delivery;
import ru.itis.spy.protocol.Message;
import ru.itis.spy.protocol.Player;
import ru.itis.spy.protocol.VoteCount;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class Game {

    private final List<String> locations = readLocationsFromFile("locations.txt");
    private String location;
    private List<Player> players;
    private int spyId;
    private int firstAskerId;
    private int gameId;
    private int step;
    private String phase;
    private Integer activeId;
    private List<Integer> targetIds;
    private final List<Integer> answeredIds = new ArrayList<>();
    private boolean finished;
    private final List<Integer> votedIds = new ArrayList<>();
    private final Map<Integer, Integer> votes = new HashMap<>();

    public List<Delivery> start(int gameId, List<Player> players) {
        this.gameId = gameId;
        this.players = players;
        Random random = new Random();
        location = locations.get(random.nextInt(locations.size()));
        spyId = players.get(random.nextInt(players.size())).getId();
        firstAskerId = players.get(random.nextInt(players.size())).getId();
        step = 1;
        phase = "ASK";
        activeId = firstAskerId;
        List<Delivery> deliveries = new ArrayList<>();
        for (Player player : players) {
            votes.put(player.getId(), 0);
            Message roleMessage = new Message("ROLE");
            roleMessage.setGameId(gameId);
            if (player.getId() == spyId) {
                roleMessage.setRole("SPY");
            } else {
                roleMessage.setRole("CIVILIAN");
                roleMessage.setLocation(location);
            }

            deliveries.add(new Delivery(roleMessage, player.getId()));
        }
        targetIds = new ArrayList<>();
        for (Player player : players) {
            if (player.getId() != activeId) {
                targetIds.add(player.getId());
            }
        }
        deliveries.add(createPhaseDelivery(30));
        return deliveries;
    }

    public List<Delivery> handle(int playerId, Message message) {
        if (finished) {
            return error(playerId, "Партия уже завершена");
        }

        if (message.getGameId() != gameId) {
            return error(playerId, "Неверный номер партии");
        }
        if (message.getStep() != step) {
            return error(playerId, "Неверный шаг партии");
        }
        return switch (message.getType()) {
            case "QUESTION" -> handleQuestion(playerId, message);
            case "ANSWER" -> handleAnswer(playerId, message);
            case "CHAT" -> handleChat(playerId, message);
            case "GUESS" -> handleGuess(playerId, message);
            case "VOTE" -> handleVote(playerId, message);
            default -> List.of();
        };
    }
    public List<Delivery> onTimeout(int gameId, int step) {
        if (finished || this.gameId != gameId || this.step != step) {
            return List.of();
        }
        if ("ASK".equals(phase)) {
            Message question = new Message("QUESTION");
            question.setGameId(gameId);
            question.setStep(step);
            question.setTargetId(targetIds.getFirst());
            question.setText("Что здесь обычно слышно?");

            return handle(activeId, question);
        }
        if ("ANSWER".equals(phase)) {
            Message answer = new Message("ANSWER");
            answer.setGameId(gameId);
            answer.setStep(step);
            answer.setText("Пропуск");

            return handle(activeId, answer);
        }
        if ("DISCUSS".equals(phase)) {
            this.step++;
            phase = "VOTE";
            activeId = null;
            targetIds = new ArrayList<>();

            return List.of(createPhaseDelivery(30));
        }
        if ("VOTE".equals(phase)) {
            return List.of(finishVoting());
        }
        return List.of();
    }

    public void cancel() {
        finished = true;
        phase = null;
        activeId = null;
        location = null;
        gameId = 0;
        step = 0;
        spyId = 0;
        firstAskerId = 0;
        players = new ArrayList<>();
        targetIds = new ArrayList<>();
        answeredIds.clear();
        votedIds.clear();
        votes.clear();
    }

    private List<Delivery> handleQuestion(int playerId, Message message) {
        if (!"ASK".equals(phase)) {
            return error(playerId, "Сейчас нельзя задавать вопрос");
        }
        if (playerId != activeId) {
            return error(playerId, "Сейчас не ваш ход");
        }
        if (!targetIds.contains(message.getTargetId())) {
            return error(playerId, "Недопустимый адресат вопроса");
        }

        if (message.getText() == null || message.getText().isBlank()) {
            return error(playerId, "Вопрос не может быть пустым");
        }
        Message question = new Message("QUESTION");
        question.setGameId(gameId);
        question.setStep(step);
        question.setFromId(playerId);
        question.setTargetId(message.getTargetId());
        question.setText(message.getText());
        step++;
        phase = "ANSWER";
        activeId = message.getTargetId();
        targetIds = new ArrayList<>();
        return List.of(new Delivery(question, null), createPhaseDelivery(30));
    }

    private List<Delivery> handleAnswer(int playerId, Message message) {
        if (!"ANSWER".equals(phase)) {
            return error(playerId, "Сейчас нельзя отвечать на вопрос");
        }
        if (playerId != activeId) {
            return error(playerId, "Сейчас не ваш ход");
        }
        if (message.getText() == null || message.getText().isBlank()) {
            return error(playerId, "Ответ не может быть пустым");
        }
        Message answer = new Message("ANSWER");
        answer.setGameId(gameId);
        answer.setStep(step);
        answer.setFromId(playerId);
        answer.setText(message.getText());
        answeredIds.add(playerId);
        step++;
        targetIds = new ArrayList<>();

        int seconds;
        if (answeredIds.size() == players.size()) {
            phase = "DISCUSS";
            activeId = null;
            seconds = 60;
        } else {
            phase = "ASK";
            activeId = playerId;
            seconds = 30;
            for (Player player : players) {
                int id = player.getId();
                if (id != firstAskerId && !answeredIds.contains(id)) {
                    targetIds.add(id);
                }
            }
            if (targetIds.isEmpty()) {
                targetIds.add(firstAskerId);
            }
        }
        return List.of(new Delivery(answer, null), createPhaseDelivery(seconds));
    }

    private List<Delivery> handleChat(int playerId, Message message) {
        if (!"DISCUSS".equals(phase)) {
            return error(playerId, "Обсуждение сейчас недоступно");
        }
        if (message.getText() == null || message.getText().isBlank()) {
            return error(playerId, "Сообщение не может быть пустым");
        }
        Message chat = new Message("CHAT");
        chat.setGameId(gameId);
        chat.setStep(step);
        chat.setFromId(playerId);
        chat.setText(message.getText());
        return List.of(new Delivery(chat, null));
    }

    private List<Delivery> handleGuess(int playerId, Message message) {
        if (!"DISCUSS".equals(phase)) {
            return error(playerId, "Сейчас нельзя угадывать локацию");
        }
        if (playerId != spyId) {
            return error(playerId, "Угадывать локацию может только шпион");
        }
        if (message.getLocation() == null || message.getLocation().isBlank()) {
            return error(playerId, "Введите название локации");
        }
        Message result = new Message("RESULT");
        result.setGameId(gameId);
        if (location.equalsIgnoreCase(message.getLocation().trim())) {
            result.setWinner("SPY");
            result.setReason("Шпион угадал локацию");
        } else {
            result.setWinner("GROUP");
            result.setReason("Шпион не угадал локацию");
        }
        result.setSpyId(spyId);
        result.setLocation(location);
        result.setVotes(new ArrayList<>());
        finished = true;
        return List.of(new Delivery(result, null));
    }

    private List<Delivery> handleVote(int playerId, Message message) {
        if (!"VOTE".equals(phase)) {
            return error(playerId, "Голосование сейчас недоступно");
        }
        if (!votes.containsKey(playerId)) {
            return error(playerId, "Игрок не найден");
        }
        if (votedIds.contains(playerId)) {
            return error(playerId, "Вы уже проголосовали");
        }
        Integer targetId = message.getTargetId();
        if (!votes.containsKey(targetId)) {
            return error(playerId, "Игрок не найден");
        }
        if (playerId == targetId) {
            return error(playerId, "нельзя голосовать за себя");
        }
        votedIds.add(playerId);
        votes.put(targetId, votes.get(targetId) + 1);
        List<Delivery> deliveries = new ArrayList<>();
        for (Player player : players) {
            Message voteStatus = new Message("VOTE_STATUS");
            voteStatus.setGameId(gameId);
            voteStatus.setStep(step);
            voteStatus.setCount(votedIds.size());
            voteStatus.setHasVoted(votedIds.contains(player.getId()));
            deliveries.add(new Delivery(voteStatus, player.getId()));
        }
        if (votedIds.size() == players.size()) {
            deliveries.add(finishVoting());
        }

        return deliveries;
    }

    private Delivery finishVoting() {
        int spyVotes = votes.get(spyId);
        int maxOther = 0;
        List<VoteCount> counts = new ArrayList<>();

        for (Player player : players) {
            int id = player.getId();
            int count = votes.get(id);
            counts.add(new VoteCount(id, count));
            if (id != spyId && count > maxOther) {
                maxOther = count;
            }
        }
        Message result = new Message("RESULT");
        result.setGameId(gameId);
        result.setSpyId(spyId);
        result.setLocation(location);
        result.setVotes(counts);
        if (spyVotes > maxOther) {
            result.setWinner("GROUP");
            result.setReason("Игроки вычислили шпиона");
        } else {
            result.setWinner("SPY");
            result.setReason("Игроки не смогли вычислить шпиона");
        }
        finished = true;
        return new Delivery(result, null);
    }

    private Delivery createPhaseDelivery(int seconds) {
        Message phaseMessage = new Message("PHASE");
        phaseMessage.setGameId(gameId);
        phaseMessage.setStep(step);
        phaseMessage.setPhase(phase);
        phaseMessage.setActiveId(activeId);
        phaseMessage.setTargetIds(targetIds);
        phaseMessage.setSeconds(seconds);
        return new Delivery(phaseMessage, null);
    }

    private List<Delivery> error(int playerId, String text) {
        Message errorMessage = new Message("ERROR");
        errorMessage.setText(text);
        return List.of(new Delivery(errorMessage, playerId));
    }
    private List<String> readLocationsFromFile(String fileName) {
        List<String> locations = new ArrayList<>();
        InputStream input = getClass().getClassLoader().getResourceAsStream(fileName);
        if (input == null) {
            throw new IllegalStateException("Не найден файл " + fileName);
        }
        try (BufferedReader br = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.isBlank()) {
                    locations.add(line.trim());
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Не удалось прочитать " + fileName, e);
        }
        if (locations.isEmpty()) {
            throw new IllegalStateException("Список локаций пуст");
        }
        return locations;
    }
}
