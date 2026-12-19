
package kustomenkumbrance;

import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class EncumbranceConfigScreen {

    public static Screen create(Screen parent) {

        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Text.literal("Kustom Enkumbrance Settings"))
                .setSavingRunnable(() ->
                        EncumbranceConfigManager.save(KustomEnkumbrance.CONFIG)
                );

        ConfigCategory general = builder.getOrCreateCategory(
                Text.literal("General")
        );

        ConfigEntryBuilder entries = builder.entryBuilder();

        // Create the item weights category.
        ConfigCategory itemWeights = builder.getOrCreateCategory(
                Text.literal("Item Weights")
        );

// Combine item and tag weights into one editable list.
        List<WeightEntry> weightEntries = new ArrayList<>();

        new TreeMap<>(KustomEnkumbrance.CONFIG.items)
                .forEach((id, weight) ->
                        weightEntries.add(new WeightEntry(id, String.valueOf(weight))));

        new TreeMap<>(KustomEnkumbrance.CONFIG.tags)
                .forEach((id, weight) ->
                        weightEntries.add(new WeightEntry("#" + id, String.valueOf(weight))));

        itemWeights.addEntry(new WeightListEntry(
                Text.literal("Item and Tag Weights"),
                weightEntries,
                EncumbranceConfigScreen::saveWeightEntries,
                () -> new ArrayList<>(weightEntries)
        ));
        // Master enable toggle.
        general.addEntry(
                entries.startBooleanToggle(
                                Text.literal("Enkumbrance Masterswitch"),
                                KustomEnkumbrance.CONFIG.enabled
                        )
                        .setDefaultValue(true)
                        .setTooltip(Text.literal(
                                "Toggles all mod features."
                        ))
                        .setSaveConsumer(value ->
                                KustomEnkumbrance.CONFIG.enabled = value
                        )
                        .build()
        );

        // Speed loss threshold.
        general.addEntry(
                entries.startDoubleField(
                                Text.literal("Speed Loss Threshold"),
                                KustomEnkumbrance.CONFIG.speedLossThreshold
                        )
                        .setDefaultValue(40.0)
                        .setMin(0.0)
                        .setMax(99.0)
                        .setTooltip(Text.literal(
                                "Encumbrance score at which movement penalties start (0-99)."
                        ))
                        .setSaveConsumer(value ->
                                KustomEnkumbrance.CONFIG.speedLossThreshold = value
                        )
                        .build()
        );

        // Maximum speed reduction.
        general.addEntry(
                entries.startDoubleField(
                                Text.literal("Max Speed Reduction (%)"),
                                KustomEnkumbrance.CONFIG.maxSpeedReduction * 100.0
                        )
                        .setDefaultValue(65.0)
                        .setMin(0.0)
                        .setMax(100.0)
                        .setTooltip(Text.literal(
                                "Maximum movement speed reduction at 100 encumbrance."
                        ))
                        .setSaveConsumer(value ->
                                KustomEnkumbrance.CONFIG.maxSpeedReduction = value / 100.0
                        )
                        .build()
        );

        // HUD visibility toggle.
        general.addEntry(
                entries.startBooleanToggle(
                                Text.literal("Enkumbrance HUD Icon Toggle"),
                                KustomEnkumbrance.CONFIG.settings.showIndicator
                        )
                        .setDefaultValue(true)
                        .setTooltip(Text.literal(
                                "Shows or hides the Enkumbrance indicator on the HUD."
                        ))
                        .setSaveConsumer(value ->
                                KustomEnkumbrance.CONFIG.settings.showIndicator = value
                        )
                        .build()
        );

        // Indicator position.
        general.addEntry(
                entries.startEnumSelector(
                                Text.literal("Indicator Position"),
                                IndicatorPosition.class,
                                IndicatorPosition.fromConfig(
                                        KustomEnkumbrance.CONFIG.settings.indicatorPosition
                                )
                        )
                        .setDefaultValue(IndicatorPosition.HOTBAR_RIGHT)
                        .setTooltip(Text.literal(
                                "Select where the Enkumbrance indicator appears."
                        ))
                        .setSaveConsumer(value ->
                                KustomEnkumbrance.CONFIG.settings.indicatorPosition =
                                        value.configValue
                        )
                        .build()
        );

        // Horizontal HUD offset.
        general.addEntry(
                entries.startIntField(
                                Text.literal("Horizontal Offset (X)"),
                                KustomEnkumbrance.CONFIG.settings.indicatorOffsetX
                        )
                        .setDefaultValue(0)
                        .setMin(-1000)
                        .setMax(1000)
                        .setTooltip(Text.literal(
                                "Moves the indicator horizontally. Positive values move right."
                        ))
                        .setSaveConsumer(value ->
                                KustomEnkumbrance.CONFIG.settings.indicatorOffsetX = value
                        )
                        .build()
        );

        // Vertical HUD offset.
        general.addEntry(
                entries.startIntField(
                                Text.literal("Vertical Offset (Y)"),
                                KustomEnkumbrance.CONFIG.settings.indicatorOffsetY
                        )
                        .setDefaultValue(0)
                        .setMin(-1000)
                        .setMax(1000)
                        .setTooltip(Text.literal(
                                "Moves the indicator vertically. Positive values move down."
                        ))
                        .setSaveConsumer(value ->
                                KustomEnkumbrance.CONFIG.settings.indicatorOffsetY = value
                        )
                        .build()
        );

        // Item tooltip visibility.
        general.addEntry(
                entries.startBooleanToggle(
                                Text.literal("Show Item Weight Tooltips"),
                                KustomEnkumbrance.CONFIG.settings.showTooltip
                        )
                        .setDefaultValue(true)
                        .setTooltip(Text.literal(
                                "Shows the encumbrance weight on item tooltips."
                        ))
                        .setSaveConsumer(value ->
                                KustomEnkumbrance.CONFIG.settings.showTooltip = value
                        )
                        .build()
        );

        return builder.build();
    }

    private static void saveWeightEntries(List<WeightEntry> entries) {
        Map<String, Double> newItems = new java.util.HashMap<>();
        Map<String, Double> newTags = new java.util.HashMap<>();

        for (WeightEntry entry : entries) {
            if (entry == null) continue;

            String id = entry.getId().trim();
            String weightText = entry.getWeight().trim();

            if (id.isEmpty()) continue;

            boolean isTag = id.startsWith("#");
            if (isTag) {
                id = id.substring(1).trim();
            }

            Identifier identifier = Identifier.tryParse(id);
            if (identifier == null) continue;

            double weight;
            try {
                weight = Double.parseDouble(weightText);
            } catch (NumberFormatException e) {
                continue;
            }

            if (!Double.isFinite(weight) || weight <= 0.0) continue;

            if (isTag) {
                newTags.put(id, weight);
            } else if (Registries.ITEM.containsId(identifier)) {
                newItems.put(id, weight);
            }
        }

        KustomEnkumbrance.CONFIG.items = newItems;
        KustomEnkumbrance.CONFIG.tags = newTags;
    }

    private enum IndicatorPosition {

        HOTBAR_RIGHT("hotbar_right"),
        TOP_LEFT("top_left"),
        TOP_RIGHT("top_right"),
        BOTTOM_LEFT("bottom_left"),
        BOTTOM_RIGHT("bottom_right");

        private final String configValue;

        IndicatorPosition(String configValue) {
            this.configValue = configValue;
        }

        private static IndicatorPosition fromConfig(String value) {

            for (IndicatorPosition position : values()) {

                if (position.configValue.equals(value)) {
                    return position;
                }
            }

            return HOTBAR_RIGHT;
        }
    }
}
