package com.don.devilfruits.content;

import com.don.devilfruits.core.Op;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

public final class Skills {
    public record Skill(String name, String ops) {}
    public record Kit(List<String> passive, String awaken, List<Skill> skills) {}

    private static Map<String, Kit> kits = Map.of();

    public static Kit get(String fruit) { return kits.get(fruit); }

    static void load() {
        try (var reader = new InputStreamReader(Skills.class.getResourceAsStream("/skills.json"), StandardCharsets.UTF_8)) {
            kits = new Gson().fromJson(reader, new TypeToken<Map<String, Kit>>() {}.getType());
        } catch (IOException e) {
            throw new IllegalStateException("Khong doc duoc skills.json", e);
        }
        kits.values().forEach(k -> k.skills().forEach(s -> Op.parse(s.ops())));
    }
}
