

package kustomenkumbrance;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;

import java.util.List;

public class EncumbranceManager {

    private static int tickCounter = 0;

    private static final Identifier MODIFIER_ID =
            Identifier.of("kustomenkumbrance", "encumbrance");

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {

            tickCounter++;

            if (tickCounter < 10) {
                return;
            }

            tickCounter = 0;

            server.getPlayerManager().getPlayerList().forEach(player -> {

                double score = getEncumbranceScore(player);

                applyEncumbrance(player, score);

                ServerPlayNetworking.send(
                        player,
                        new EncumbrancePayload((int) Math.round(score))
                );
            });
        });
    }

    public static double getEncumbranceScore(ServerPlayerEntity player) {

        if (!KustomEnkumbrance.CONFIG.enabled) {
            return 0.0;
        }

        PlayerInventory inventory = player.getInventory();

        double totalWeight = 0.0;

        totalWeight += calculateWeight(inventory.main);
        totalWeight += calculateWeight(inventory.armor);
        totalWeight += calculateWeight(inventory.offHand);

        return Math.min(100.0, totalWeight);
    }

    private static double calculateWeight(List<ItemStack> items) {

        double total = 0.0;

        for (ItemStack stack : items) {

            if (stack.isEmpty()) {
                continue;
            }

            double itemWeight = getItemWeight(stack);

            total += itemWeight * stack.getCount();
        }

        return total;
    }
    public static double getItemWeight(ItemStack stack) {

        // First, check for an explicit item weight.
        String itemId = Registries.ITEM.getId(stack.getItem()).toString();

        Double itemWeight = KustomEnkumbrance.CONFIG.items.get(itemId);

        if (itemWeight != null) {
            return itemWeight;
        }

        double highestTagWeight = 0.0;

        for (var entry : KustomEnkumbrance.CONFIG.tags.entrySet()) {

            Identifier tagId = Identifier.tryParse(entry.getKey());

            if (tagId == null) {
                continue;
            }

            var tagKey = net.minecraft.registry.tag.TagKey.of(
                    Registries.ITEM.getKey(),
                    tagId
            );

            if (stack.isIn(tagKey)) {
                highestTagWeight = Math.max(highestTagWeight, entry.getValue());
            }
        }

        return highestTagWeight;
    }

    private static void applyEncumbrance(
            ServerPlayerEntity player,
            double score
    ) {

        EntityAttributeInstance attribute = player.getAttributeInstance(
                EntityAttributes.GENERIC_MOVEMENT_SPEED
        );

        if (attribute == null) {
            return;
        }

        EntityAttributeModifier existing = attribute.getModifier(MODIFIER_ID);

        double threshold = KustomEnkumbrance.CONFIG.speedLossThreshold;
        double maxReduction = KustomEnkumbrance.CONFIG.maxSpeedReduction;

        double reduction = 0.0;

        if (score > threshold) {

            double progression = (score - threshold) / (100.0 - threshold);

            reduction = progression * maxReduction;
        }

        double amount = -reduction;

        if (reduction <= 0.0) {

            if (existing != null) {
                attribute.removeModifier(MODIFIER_ID);
            }

            return;
        }

        if (existing != null
                && Double.compare(existing.value(), amount) == 0
                && existing.operation() == EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL) {
            return;
        }

        if (existing != null) {
            attribute.removeModifier(MODIFIER_ID);
        }

        EntityAttributeModifier modifier = new EntityAttributeModifier(
                MODIFIER_ID,
                amount,
                EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
        );

        attribute.addTemporaryModifier(modifier);
    }
}
