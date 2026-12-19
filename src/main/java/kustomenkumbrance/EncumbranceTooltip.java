
package kustomenkumbrance;

import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.text.Text;

import java.math.BigDecimal;

public class EncumbranceTooltip {

    public static void register() {
        ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> {

            if (!KustomEnkumbrance.CONFIG.settings.showTooltip) {
                return;
            }

            double weight = EncumbranceManager.getItemWeight(stack);

            if (weight <= 0.0) {
                return;
            }

            String formattedWeight = BigDecimal.valueOf(weight)
                    .stripTrailingZeros()
                    .toPlainString();

            Text tooltip = Text.empty()
                    .append(
                            Text.literal("Encumbering")
                                    .styled(style -> style.withColor(0xFF9900))
                    )
                    .append(
                            Text.literal(" (" + formattedWeight + ")")
                                    .styled(style -> style.withColor(0xAAAAAA))
                    );

            lines.add(tooltip);
        });
    }
}
