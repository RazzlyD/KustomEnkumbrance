
package kustomenkumbrance;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.Selectable;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.List;
import java.util.Optional;

public class WeightListCell extends WeightListEntry.AbstractListCell<WeightEntry, WeightListCell, WeightListEntry> {

    private final TextFieldWidget idWidget;
    private final TextFieldWidget weightWidget;

    public WeightListCell(WeightEntry value, WeightListEntry listListEntry) {
        super(
                value == null ? new WeightEntry("", "") : value,
                listListEntry
        );

        if (value == null) {
            value = new WeightEntry("", "");
        }

        var textRenderer = MinecraftClient.getInstance().textRenderer;

        idWidget = new TextFieldWidget(
                textRenderer, 0, 0, 180, 18, Text.literal("Item or tag ID")
        );
        idWidget.setMaxLength(256);
        idWidget.setText(value.getId());

        weightWidget = new TextFieldWidget(
                textRenderer, 0, 0, 70, 18, Text.literal("Weight")
        );
        weightWidget.setMaxLength(20);
        weightWidget.setText(value.getWeight());
    }

    @Override
    public WeightEntry getValue() {
        return new WeightEntry(idWidget.getText(), weightWidget.getText());
    }

    @Override
    public Optional<Text> getError() {
        String id = idWidget.getText().trim();
        String weightText = weightWidget.getText().trim();

        if (id.isEmpty()) {
            return Optional.of(Text.literal("ID cannot be empty."));
        }

        boolean isTag = id.startsWith("#");
        if (isTag) {
            id = id.substring(1).trim();
        }

        Identifier identifier = Identifier.tryParse(id);
        if (identifier == null) {
            return Optional.of(Text.literal("Invalid item or tag ID."));
        }

        if (!isTag && !Registries.ITEM.containsId(identifier)) {
            return Optional.of(Text.literal("Unknown item ID."));
        }

        try {
            double weight = Double.parseDouble(weightText);

            if (!Double.isFinite(weight) || weight <= 0.0) {
                return Optional.of(Text.literal("Weight must be a positive number."));
            }
        } catch (NumberFormatException e) {
            return Optional.of(Text.literal("Invalid weight."));
        }

        return Optional.empty();
    }

    @Override
    public int getCellHeight() {
        return 22;
    }

    @Override
    public void render(
            DrawContext context,
            int index,
            int y,
            int x,
            int entryWidth,
            int entryHeight,
            int mouseX,
            int mouseY,
            boolean isSelected,
            float delta
    ) {
        int weightWidth = 75;
        int gap = 6;
        int idWidth = entryWidth - weightWidth - gap;

        idWidget.setX(x);
        idWidget.setY(y + 2);
        idWidget.setWidth(idWidth);

        weightWidget.setX(x + idWidth + gap);
        weightWidget.setY(y + 2);
        weightWidget.setWidth(weightWidth);

        idWidget.setEditable(listListEntry.isEditable());
        weightWidget.setEditable(listListEntry.isEditable());

        idWidget.setFocused(isSelected && getFocused() == idWidget);
        weightWidget.setFocused(isSelected && getFocused() == weightWidget);

        idWidget.render(context, mouseX, mouseY, delta);
        weightWidget.render(context, mouseX, mouseY, delta);
    }

    @Override
    public List<? extends Element> children() {
        return List.of(idWidget, weightWidget);
    }

    @Override
    public void appendNarrations(NarrationMessageBuilder builder) {
        idWidget.appendNarrations(builder);
        weightWidget.appendNarrations(builder);
    }

    @Override
    public Selectable.SelectionType getType() {
        if (getFocused() != null) {
            return Selectable.SelectionType.FOCUSED;
        }
        return Selectable.SelectionType.NONE;
    }
}
