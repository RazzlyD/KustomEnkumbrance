package kustomenkumbrance;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;

@Environment(EnvType.CLIENT)
public class KustomEnkumbranceModMenu implements ModMenuApi {

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {

        if (!FabricLoader.getInstance().isModLoaded("cloth-config")) {
            return null;
        }

        return parent -> EncumbranceConfigScreen.create(parent);
    }
}