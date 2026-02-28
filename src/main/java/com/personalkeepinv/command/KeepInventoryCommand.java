package com.personalkeepinv.command;

import com.mojang.brigadier.CommandDispatcher;
import com.personalkeepinv.data.KeepInventoryData;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.UUID;

public class KeepInventoryCommand {

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        // /ki and /keepinventory both registered
        for (String name : new String[]{"ki", "keepinventory"}) {
            dispatcher.register(
                CommandManager.literal(name)
                    // /ki  — toggle self
                    .executes(ctx -> toggleSelf(ctx.getSource()))

                    // /ki status
                    .then(CommandManager.literal("status")
                        .executes(ctx -> showStatus(ctx.getSource())))

                    // /ki on
                    .then(CommandManager.literal("on")
                        .executes(ctx -> setSelf(ctx.getSource(), true)))

                    // /ki off
                    .then(CommandManager.literal("off")
                        .executes(ctx -> setSelf(ctx.getSource(), false)))

                    // /ki set <player> on|off  (requires op level 2)
                    .then(CommandManager.literal("set")
                        .requires(src -> src.hasPermissionLevel(2))
                        .then(CommandManager.argument("player", EntityArgumentType.player())
                            .then(CommandManager.literal("on")
                                .executes(ctx -> setOther(ctx.getSource(),
                                    EntityArgumentType.getPlayer(ctx, "player"), true)))
                            .then(CommandManager.literal("off")
                                .executes(ctx -> setOther(ctx.getSource(),
                                    EntityArgumentType.getPlayer(ctx, "player"), false)))))
            );
        }
    }

    private static int toggleSelf(ServerCommandSource source) {
        ServerPlayerEntity player = source.getPlayer();
        if (player == null) {
            source.sendError(Text.literal("Only players can use this command."));
            return 0;
        }
        boolean nowEnabled = KeepInventoryData.toggle(player.getUuid());
        sendToggleMessage(player, nowEnabled, false);
        KeepInventoryData.save(source.getServer());
        return 1;
    }

    private static int showStatus(ServerCommandSource source) {
        ServerPlayerEntity player = source.getPlayer();
        if (player == null) {
            source.sendError(Text.literal("Only players can use this command."));
            return 0;
        }
        boolean enabled = KeepInventoryData.hasKeepInventory(player.getUuid());
        player.sendMessage(
            Text.literal("Your Keep Inventory: ").append(
                enabled
                    ? Text.literal("ENABLED ✔").formatted(Formatting.GREEN)
                    : Text.literal("DISABLED ✘").formatted(Formatting.RED)
            ), false
        );
        return 1;
    }

    private static int setSelf(ServerCommandSource source, boolean enable) {
        ServerPlayerEntity player = source.getPlayer();
        if (player == null) {
            source.sendError(Text.literal("Only players can use this command."));
            return 0;
        }
        if (enable) KeepInventoryData.enable(player.getUuid());
        else        KeepInventoryData.disable(player.getUuid());
        sendToggleMessage(player, enable, false);
        KeepInventoryData.save(source.getServer());
        return 1;
    }

    private static int setOther(ServerCommandSource source, ServerPlayerEntity target, boolean enable) {
        if (enable) KeepInventoryData.enable(target.getUuid());
        else        KeepInventoryData.disable(target.getUuid());
        sendToggleMessage(target, enable, true);
        source.sendFeedback(() ->
            Text.literal("Keep Inventory " + (enable ? "enabled" : "disabled") + " for ")
                .append(Text.literal(target.getName().getString()).formatted(Formatting.YELLOW)),
            true
        );
        KeepInventoryData.save(source.getServer());
        return 1;
    }

    private static void sendToggleMessage(ServerPlayerEntity player, boolean enabled, boolean byAdmin) {
        String suffix = byAdmin ? " (set by an admin)" : "";
        if (enabled) {
            player.sendMessage(
                Text.literal("✔ Keep Inventory ").append(
                    Text.literal("ENABLED").formatted(Formatting.GREEN)
                ).append(Text.literal(" — you will keep items on death." + suffix)), false
            );
        } else {
            player.sendMessage(
                Text.literal("✘ Keep Inventory ").append(
                    Text.literal("DISABLED").formatted(Formatting.RED)
                ).append(Text.literal(" — you will drop items on death." + suffix)), false
            );
        }
    }
}
