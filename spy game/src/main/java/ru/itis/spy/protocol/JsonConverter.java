package ru.itis.spy.protocol;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.Strictness;

public class JsonConverter {
    private static final Gson gson = new GsonBuilder().setStrictness(Strictness.STRICT).create();

    public static String toJson(Message message) {
        return gson.toJson(message);
    }

    public static Message fromJson(String json) {
        return gson.fromJson(json, Message.class);
    }

    public static Message fromClientJson(String json) {
        JsonObject object = gson.fromJson(json, JsonObject.class);
        if (object == null) {
            throw new JsonParseException("Ожидался объект JSON");
        }
        for (String key : object.keySet()) {
            JsonElement value = object.get(key);
            boolean valid = switch (key) {
                case "type", "name", "code", "text", "location" ->
                        value.isJsonPrimitive() && value.getAsJsonPrimitive().isString();
                case "ready" -> value.isJsonPrimitive() && value.getAsJsonPrimitive().isBoolean();
                case "gameId", "step", "targetId" -> isInteger(value);
                default -> true;
            };
            if (!valid) {
                throw new JsonParseException("Неверный тип поля " + key);
            }
        }
        return gson.fromJson(object, Message.class);
    }

    private static boolean isInteger(JsonElement value) {
        if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber()) {
            return false;
        }
        try {
            Integer.parseInt(value.getAsString());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
