package kustomenkumbrance.mixin;

import me.shedaniel.clothconfig2.gui.ClothConfigScreen;
import me.shedaniel.clothconfig2.gui.widget.SearchFieldEntry;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClothConfigScreen.class)
public class ClothConfigScreenMixin {

    @Inject(method = "init", at = @At("TAIL"))
    private void kustomenkumbrance$hideSearchField(CallbackInfo ci) {
        ClothConfigScreen screen = (ClothConfigScreen) (Object) this;

        if (!screen.getTitle().getString().equals("Kustom Enkumbrance Settings")) {
            return;
        }

        screen.listWidget.children().removeIf(entry ->
                (Object) entry instanceof SearchFieldEntry
        );
    }
}