package me.peakdominance;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ToggleSprintDisplay implements ModInitializer {
    public static final String MOD_ID = "toggle-sprint-display";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final Path configFilePath = FabricLoader.getInstance().getGameDir().resolve("config/.togglesprintdisplay");

    public static int position = 1;
    public static boolean background = false;
    public static boolean sprintToggled = false;

    @Override
    public void onInitialize() {
        try {
            if (!Files.exists(configFilePath)) {
                if (!Files.exists(configFilePath.getParent())) Files.createDirectories(configFilePath.getParent());
                Files.writeString(configFilePath, generateConfigObject(0, false).toString());
                LOGGER.info("Created config file: {}", configFilePath);
            } else loadConfig();
        } catch (IOException e) {
            LOGGER.info("Failed to create config file; an I/O error occurred or the parent directory does not exist");
            throw new Error(e);
        }

        HudElementRegistry.addLast(ToggleSprintDisplay.id("sprint_display"), ToggleSprintDisplay::renderSprintDisplay);
        ClientTickEvents.START_CLIENT_TICK.register((minecraft) -> {
            if (minecraft.options.toggleSprint().get() && minecraft.options.keySprint.consumeClick()) sprintToggled = !sprintToggled;
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, commandBuildContext) -> {
            LiteralArgumentBuilder<FabricClientCommandSource> flySpeedCommand = ClientCommands.literal("tsdconfig")
                    .then(ClientCommands.literal("position")
                            .then(ClientCommands.argument("value", IntegerArgumentType.integer())
                                    .executes(ConfigCommand::executePosition)))
                    .then(ClientCommands.literal("background")
                            .then(ClientCommands.argument("value", BoolArgumentType.bool())
                                    .executes(ConfigCommand::executeBackground)));

            dispatcher.register(flySpeedCommand);
        });

        LOGGER.info("ToggleSprintDisplay loaded!");
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    private static void renderSprintDisplay(GuiGraphicsExtractor graphics, DeltaTracker tickCounter) {
        if (Minecraft.getInstance().player == null || !sprintToggled) return;
        String text = "Sprinting";
        switch (position) {
            // Bottom left corner
            case 0: {
                if (background) graphics.fill(8, graphics.guiHeight() - 4, 12 + Minecraft.getInstance().font.width(text), graphics.guiHeight() - 17, ARGB.black(88));
                graphics.text(Minecraft.getInstance().font, text, 10, graphics.guiHeight() - 15, 0xFFFFFFFF, true);
                break;
            }
            // Top left corner
            case 1: {
                if (background) graphics.fill(8, 3, 12 + Minecraft.getInstance().font.width(text), 15, ARGB.black(88));
                graphics.text(Minecraft.getInstance().font, text, 10, 5, 0xFFFFFFFF, true);
                break;
            }
            // Bottom right corner
            case 2: {
                if (background) graphics.fill(graphics.guiWidth() - 12 - Minecraft.getInstance().font.width(text), graphics.guiHeight() - 4, graphics.guiWidth() - 8, graphics.guiHeight() - 17, ARGB.black(88));
                graphics.text(Minecraft.getInstance().font, text, graphics.guiWidth() - 10 - Minecraft.getInstance().font.width(text), graphics.guiHeight() - 15, 0xFFFFFFFF, true);
                break;
            }
            // Top right corner
            case 3: {
                if (background) graphics.fill(graphics.guiWidth() - 12 - Minecraft.getInstance().font.width(text), 3, graphics.guiWidth() - 8, 15, ARGB.black(88));
                graphics.text(Minecraft.getInstance().font, text, graphics.guiWidth() - 10 - Minecraft.getInstance().font.width(text), 5, 0xFFFFFFFF, true);
                break;
            }
        }
    }

    public static JsonObject generateConfigObject(int position, boolean background) {
        JsonObject newObject = new JsonObject();
        newObject.addProperty("position", position);
        newObject.addProperty("background", background);
        return newObject;
    }

    public static void loadConfig() {
        try {
            String configFileContent = Files.readString(configFilePath);
            JsonObject configObject = configFileContent.isBlank() ? generateConfigObject(0, false) : JsonParser.parseString(configFileContent).getAsJsonObject();
            JsonElement configPosition = configObject.get("position");
            JsonElement configBackground = configObject.get("background");
            if (configPosition.isJsonPrimitive() && configPosition.getAsJsonPrimitive().isNumber())
                position = configPosition.getAsInt();
            if (configPosition.isJsonPrimitive() && configPosition.getAsJsonPrimitive().isBoolean())
                background = configBackground.getAsBoolean();
        } catch (IOException e) {
            LOGGER.error("Failed to load config; an I/O error occurred or the parent directory does not exist");
        } catch (IllegalStateException e) {
            LOGGER.error("Failed to load config; {}", e.getMessage());
        }
    }
}
