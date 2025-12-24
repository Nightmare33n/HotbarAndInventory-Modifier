package nightamre.mod;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class SmallHotbarClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		KeyBinding configKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
			"key.smallhotbar.config",
			InputUtil.Type.KEYSYM,
			GLFW.GLFW_KEY_J,
			"category.smallhotbar"
		));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (configKey.wasPressed()) {
				openConfigScreen(client);
			}
		});
	}

	private void openConfigScreen(MinecraftClient client) {
		if (client == null) {
			return;
		}
		client.setScreen(new SmallHotbarConfigScreen(client.currentScreen));
	}
}