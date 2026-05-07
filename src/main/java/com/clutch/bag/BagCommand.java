package com.clutch.bag;

import java.util.Collections;
import java.util.List;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class BagCommand implements CommandExecutor, TabCompleter {
    private final BagManager bagManager;

    public BagCommand(BagManager bagManager) {
        this.bagManager = bagManager;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ClutchBagPlugin.PREFIX + "플레이어만 사용할 수 있는 명령어입니다.");
            return true;
        }

        bagManager.openBag(player);
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                                @NotNull String alias, String[] args) {
        return Collections.emptyList();
    }
}
