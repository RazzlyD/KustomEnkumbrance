

package kustomenkumbrance;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

public class EncumbranceHud {

    private static Identifier getTexture(int score) {

        int band = ((score + 9) / 10) * 10;

        return switch (band) {
            case 10 -> Identifier.of("kustomenkumbrance", "textures/gui/kettlebell10.png");
            case 20 -> Identifier.of("kustomenkumbrance", "textures/gui/kettlebell20.png");
            case 30 -> Identifier.of("kustomenkumbrance", "textures/gui/kettlebell30.png");
            case 40 -> Identifier.of("kustomenkumbrance", "textures/gui/kettlebell40.png");
            case 50 -> Identifier.of("kustomenkumbrance", "textures/gui/kettlebell50.png");
            case 60 -> Identifier.of("kustomenkumbrance", "textures/gui/kettlebell60.png");
            case 70 -> Identifier.of("kustomenkumbrance", "textures/gui/kettlebell70.png");
            case 80 -> Identifier.of("kustomenkumbrance", "textures/gui/kettlebell80.png");
            case 90 -> Identifier.of("kustomenkumbrance", "textures/gui/kettlebell90.png");
            case 100 -> Identifier.of("kustomenkumbrance", "textures/gui/kettlebell100.png");
            default -> null;
        };
    }

    public static void register() {
        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            render(drawContext);
        });
    }

    private static void render(DrawContext drawContext) {

        if (!KustomEnkumbrance.CONFIG.settings.showIndicator) {
            return;
        }

        int score = KustomEnkumbranceClient.currentEncumbranceScore;

        if (score <= 0 || score > 100) {
            return;
        }

        Identifier texture = getTexture(score);

        if (texture == null) {
            return;
        }

        int screenWidth = drawContext.getScaledWindowWidth();
        int screenHeight = drawContext.getScaledWindowHeight();

        int x;
        int y;

        switch (KustomEnkumbrance.CONFIG.settings.indicatorPosition) {
            case "top_left" -> {
                x = 4;
                y = 4;
            }
            case "top_right" -> {
                x = screenWidth - 20;
                y = 4;
            }
            case "bottom_left" -> {
                x = 4;
                y = screenHeight - 20;
            }
            case "bottom_right" -> {
                x = screenWidth - 20;
                y = screenHeight - 20;
            }
            default -> {
                x = screenWidth / 2 + 95;
                y = screenHeight - 19;
            }
        }

        x += KustomEnkumbrance.CONFIG.settings.indicatorOffsetX;
        y += KustomEnkumbrance.CONFIG.settings.indicatorOffsetY;

        drawContext.drawTexture(
                texture,
                x, y,
                0.0F, 0.0F,
                16, 16,
                16, 16
        );
    }
}
