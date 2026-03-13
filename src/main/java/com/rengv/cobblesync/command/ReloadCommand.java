package com.rengv.cobblesync.command;

import com.mojang.brigadier.CommandDispatcher;
import com.rengv.cobblesync.CobbleSync;
import com.rengv.cobblesync.config.ModConfig;
import com.rengv.cobblesync.storage.DbManager;
import com.rengv.cobblesync.utils.ThreadUtil;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;

public class ReloadCommand {
    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(
                CommandManager.literal("reloadcobblesync")
                        .requires(source -> source.hasPermissionLevel(2))
                        .executes(context -> {
                            ServerCommandSource source = context.getSource();

                            try {
                                ModConfig.reload();

                                ThreadUtil.runAsync(() -> {
                                    DbManager.init();
                                    source.sendFeedback(
                                            () -> Text.literal(
                                                    "§aCobbleSync database reloaded successfully."
                                            ),
                                            false
                                    );
                                });
                            } catch (Exception e) {

                                CobbleSync.LOGGER.error("Failed to reload CobbleSync", e);

                                source.sendError(Text.literal("§cCobbleSync Reload failed. Check console."));
                            }

                            return 1;
                        })
        );
    }
}
