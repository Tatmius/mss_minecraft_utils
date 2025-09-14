package net.tatmius.mss_minecraft_utils.commands;

import java.util.List;
import java.util.stream.Collectors;
import net.kyori.adventure.text.Component;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class MssCommand implements CommandExecutor, TabCompleter {

  private static final String PLUGIN_NAME = "MssMinecraftUtils";
  private static final String PLUGIN_PERMISSION = "mss.use";
  private static final String NO_PERMISSION_MESSAGE = "権限がありません";
  private static final String USAGE_MESSAGE = PLUGIN_NAME + ": /%s [ping|help]";
  private static final String HELP_MESSAGE = "利用可能なサブコマンド: ping, help";
  private static final String EXCECUTION_ERROR_MESSAGE = "エラーが発生しました: %s";
  private static final String SUBCOMMAND_PING = "ping";
  private static final String SUBCOMMAND_HELP = "help";
  private static final List<String> SUBCOMMANDS = List.of(SUBCOMMAND_PING, SUBCOMMAND_HELP);

  @Override
  public boolean onCommand(
      @NotNull CommandSender sender,
      @NotNull Command command,
      @NotNull String label,
      @NotNull String[] args
  ) {
    try {
      if (!sender.hasPermission(PLUGIN_PERMISSION)) {
        sender.sendMessage(Component.text(NO_PERMISSION_MESSAGE));
        return true;
      }

      if (args.length == 0) {
        sender.sendMessage(Component.text(String.format(USAGE_MESSAGE, label)));
        return true;
      }

      String sub = args[0].toLowerCase();
      switch (sub) {
        case SUBCOMMAND_PING:
          sender.sendMessage(Component.text(SUBCOMMAND_PING));
          return true;
        case SUBCOMMAND_HELP:
          sender.sendMessage(Component.text(HELP_MESSAGE));
          return true;
        default:
          return false;
      }
    } catch (Exception e) {
      sender.sendMessage(Component.text(String.format(EXCECUTION_ERROR_MESSAGE, e.getMessage())));
      return false;
    }
  }

  @Override
  public @Nullable List<String> onTabComplete(
      @NotNull CommandSender sender,
      @NotNull Command command,
      @NotNull String alias,
      @NotNull String[] args
  ) {
    if (args.length == 1) {
      String prefix = args[0].toLowerCase();
      return SUBCOMMANDS.stream()
          .filter(cmd -> cmd.startsWith(prefix))
          .collect(Collectors.toList());
  }
    return List.of();
  }
}
