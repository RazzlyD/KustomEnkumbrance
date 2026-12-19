package kustomenkumbrance;

import net.fabricmc.api.ModInitializer;

public class KustomEnkumbrance implements ModInitializer {

	public static EncumbranceConfig CONFIG;

	@Override
	public void onInitialize() {
		CONFIG = EncumbranceConfigManager.load();
		EncumbranceNetworking.register();
		EncumbranceManager.register();
	}
}