package ham.autofill.client;

import net.fabricmc.api.ClientModInitializer;

public class AutoRefillMODClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		AutoRefillController.register();
	}
}
