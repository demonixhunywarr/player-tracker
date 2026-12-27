package dev.playertracker;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class PlayerTracker implements ClientModInitializer {
	static Config config;

	@Override
	public void onInitializeClient() {
		config = Config.load();

		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("playertracker", "main"));
		KeyMapping edit = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.playertracker.edit", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_O, category));
		KeyMapping toggle = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.playertracker.toggle", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_H, category));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (edit.consumeClick()) client.setScreen(new EditScreen(client.screen));
			while (toggle.consumeClick()) {
				config.visible = !config.visible;
				config.save();
			}
		});

		HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("playertracker", "tracker"), (g, delta) -> {
			var mc = net.minecraft.client.Minecraft.getInstance();
			if (config.visible && !mc.options.hideGui && !(mc.screen instanceof EditScreen)) Hud.draw(g, false);
		});
	}
}
