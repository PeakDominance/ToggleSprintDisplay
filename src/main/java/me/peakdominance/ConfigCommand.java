package me.peakdominance;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.network.chat.Component;

import java.io.IOException;
import java.nio.file.Files;

public class ConfigCommand {
    static public int executePosition(CommandContext<FabricClientCommandSource> context) {
        try {
            ToggleSprintDisplay.position = IntegerArgumentType.getInteger(context, "value");
            Files.writeString(ToggleSprintDisplay.configFilePath, ToggleSprintDisplay.generateConfigObject(ToggleSprintDisplay.position, ToggleSprintDisplay.background).toString());
            context.getSource().sendFeedback(Component.literal(String.format("> Position changed to %s", ToggleSprintDisplay.position)));
            return Command.SINGLE_SUCCESS;
        } catch (IOException e) {
            ToggleSprintDisplay.LOGGER.info("Failed to read/write; an I/O error occurred or the parent directory does not exist");
            throw new Error(e);
        }
    }

    static public int executeBackground(CommandContext<FabricClientCommandSource> context) {
        try {
            ToggleSprintDisplay.background = BoolArgumentType.getBool(context, "value");
            Files.writeString(ToggleSprintDisplay.configFilePath, ToggleSprintDisplay.generateConfigObject(ToggleSprintDisplay.position, ToggleSprintDisplay.background).toString());
            context.getSource().sendFeedback(Component.literal(String.format("> Background changed to %s", ToggleSprintDisplay.background)));
            return Command.SINGLE_SUCCESS;
        } catch (IOException e) {
            ToggleSprintDisplay.LOGGER.info("Failed to read/write; an I/O error occurred or the parent directory does not exist");
            throw new Error(e);
        }
    }
}
