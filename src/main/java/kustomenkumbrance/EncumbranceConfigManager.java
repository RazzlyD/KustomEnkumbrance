
package kustomenkumbrance;

import com.google.gson.*;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class EncumbranceConfigManager {

    private static final Path CONFIG_PATH =
            FabricLoader.getInstance().getConfigDir().resolve("enkumbered.json");

    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    public static EncumbranceConfig load() {

        EncumbranceConfig config;

        try {
            if (Files.exists(CONFIG_PATH)) {

                String json = Files.readString(CONFIG_PATH);
                JsonObject root = JsonParser.parseString(json).getAsJsonObject();

                if (!root.has("enabled") || root.get("enabled").isJsonNull()) {
                    root.addProperty("enabled", true);
                }

                if (!root.has("maxSpeedReduction") || root.get("maxSpeedReduction").isJsonNull()) {
                    root.addProperty("maxSpeedReduction", 0.65);
                }

                if (!root.has("speedLossThreshold") || root.get("speedLossThreshold").isJsonNull()) {
                    root.addProperty("speedLossThreshold", 40.0);
                }

                if (!root.has("items") || !root.get("items").isJsonObject()) {
                    root.add("items", new JsonObject());
                    // Ensure the tag map exists.
                    if (!root.has("tags") || !root.get("tags").isJsonObject()) {
                        root.add("tags", new JsonObject());
                    }
                }

                if (!root.has("settings") || !root.get("settings").isJsonObject()) {
                    root.add("settings", new JsonObject());
                }

                JsonObject settings = root.getAsJsonObject("settings");

                // Restore missing settings defaults.
                if (!settings.has("showTooltip") || settings.get("showTooltip").isJsonNull()) {
                    settings.addProperty("showTooltip", true);
                }

                if (!settings.has("showIndicator") || settings.get("showIndicator").isJsonNull()) {
                    settings.addProperty("showIndicator", true);
                }

                if (!settings.has("indicatorPosition") || settings.get("indicatorPosition").isJsonNull()) {
                    settings.addProperty("indicatorPosition", "hotbar_right");
                }

                if (!settings.has("indicatorOffsetX") || settings.get("indicatorOffsetX").isJsonNull()) {
                    settings.addProperty("indicatorOffsetX", 0);
                }

                if (!settings.has("indicatorOffsetY") || settings.get("indicatorOffsetY").isJsonNull()) {
                    settings.addProperty("indicatorOffsetY", 0);
                }

                config = GSON.fromJson(root, EncumbranceConfig.class);

                if (config == null) {
                    config = new EncumbranceConfig();
                }

            } else {
                config = new EncumbranceConfig();
            }

        } catch (IOException | JsonParseException | IllegalStateException e) {
            config = new EncumbranceConfig();
        }

        validate(config);

        save(config);

        return config;
    }

    private static void validate(EncumbranceConfig config) {

        if (!Double.isFinite(config.maxSpeedReduction)
                || config.maxSpeedReduction < 0.0
                || config.maxSpeedReduction > 1.0) {
            config.maxSpeedReduction = 0.65;
        }

        if (!Double.isFinite(config.speedLossThreshold)
                || config.speedLossThreshold < 0.0
                || config.speedLossThreshold >= 100.0) {
            config.speedLossThreshold = 40.0;
        }

        if (config.items == null) {
            config.items = new HashMap<>();
        }

        Map<String, Double> validItems = new HashMap<>();

        for (Map.Entry<String, Double> entry : config.items.entrySet()) {

            String itemId = entry.getKey();
            Double weight = entry.getValue();

            if (itemId == null || weight == null) {
                continue;
            }

            Identifier identifier = Identifier.tryParse(itemId);

            if (identifier == null || !Registries.ITEM.containsId(identifier)) {
                continue;
            }

            if (!Double.isFinite(weight) || weight <= 0.0) {
                continue;
            }

            validItems.put(itemId, weight);
        }

        config.items = validItems;

        if (config.tags == null) {
            config.tags = new HashMap<>();
        }

        Map<String, Double> validTags = new HashMap<>();

        for (Map.Entry<String, Double> entry : config.tags.entrySet()) {

            String tagId = entry.getKey();
            Double weight = entry.getValue();

            if (tagId == null || weight == null) {
                continue;
            }

            if (tagId.startsWith("#")) {
                continue;
            }

            Identifier identifier = Identifier.tryParse(tagId);

            if (identifier == null) {
                continue;
            }

            if (!Double.isFinite(weight) || weight <= 0.0) {
                continue;
            }

            validTags.put(tagId, weight);
        }

        config.tags = validTags;

        if (config.settings == null) {
            config.settings = new EncumbranceConfig.Settings();
        }

        String position = config.settings.indicatorPosition;

        if (position == null || !switch (position) {
            case "hotbar_right", "top_left", "top_right",
                 "bottom_left", "bottom_right" -> true;
            default -> false;
        }) {
            config.settings.indicatorPosition = "hotbar_right";
        }
    }

    public static void save(EncumbranceConfig config) {

        try {
            Files.createDirectories(CONFIG_PATH.getParent());

            Files.writeString(
                    CONFIG_PATH,
                    GSON.toJson(config)
            );

        } catch (IOException e) {
            throw new RuntimeException("Failed to save encumbrance config", e);
        }
    }
}
