package me.peakdominance;

import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ToggleSprintDisplay implements ModInitializer {
	public static final String MOD_ID = "toggle-sprint-display";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	public static boolean sprintToggled = false;

	@Override
	public void onInitialize() {
		HudElementRegistry.addLast(ToggleSprintDisplay.id("sprint_display"), ToggleSprintDisplay::renderSprintDisplay);
		ClientTickEvents.START_CLIENT_TICK.register((minecraft) -> {
			if (minecraft.options.toggleSprint().get() && minecraft.options.keySprint.consumeClick()) sprintToggled = !sprintToggled;
		});

		LOGGER.info("ToggleSprintDisplay loaded!");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	private static void renderSprintDisplay(GuiGraphicsExtractor graphics, DeltaTracker tickCounter) {
		if (Minecraft.getInstance().player == null || !sprintToggled) return;
		graphics.text(Minecraft.getInstance().font, "Sprinting", 10, graphics.guiHeight() - 15, 0xFFFFFFFF, true);
	}
}
