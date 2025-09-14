package net.tatmius.mss_minecraft_utils.commands;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import net.kyori.adventure.text.Component;
import net.tatmius.mss_minecraft_utils.service.GlowPetService;
import net.tatmius.mss_minecraft_utils.util.OwnershipUtil;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class GlowPetCommand implements CommandExecutor, TabCompleter {
  private final Plugin plugin;
  private final GlowPetService glowService;

  private static final String PLUGIN_NAME = "MssMinecraftUtils";
  private static final String PLUGIN_PERMISSION = "mss.glowpet";
  private static final String NO_PERMISSION_MESSAGE = "権限がありません";
  private static final String USAGE_MESSAGE = PLUGIN_NAME + ": /%s <mobType> [radius]";
  private static final String ERROR_MESSAGE = "未対応のタイプです: %s";
  private static final String RADIUS_ERROR_MESSAGE = "radius は数値で指定してください。";
  private static final String NOT_PLAYER_MESSAGE = "このコマンドはプレイヤーのみ実行できます。";
  private static final String NO_TARGET_MESSAGE = "対象のペットは見つかりませんでした。";
  private static final String AFFECTED_MESSAGE = "%d体の%sを100秒間、発光させました。";
  private static final String EXCECUTION_ERROR_MESSAGE = "エラーが発生しました: %s";

  private static final int DEFAULT_RADIUS = 64;
  private static final int MIN_RADIUS = 1;

  private static final Set<String> SUPPORTED_TYPES = new HashSet<>(Arrays.asList(
      "CAT",
      "WOLF",
      "HORSE",
      "DONKEY",
      "MULE",
      "LLAMA",
      "TRADER_LLAMA",
      "PARROT",
      "FOX",
      "ALLAY",
      "AXOLOTL",
      "OCELOT"
  ));

  public GlowPetCommand(Plugin plugin, GlowPetService glowService) {
    this.plugin = plugin;
    this.glowService = glowService;
  }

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
      if (!(sender instanceof Player)) {
        sender.sendMessage(Component.text(NOT_PLAYER_MESSAGE));
        return true;
      }

      Player player = (Player) sender;

      ParseResult parsed = parseTargetTypeAndRadius(label, args);
      if (!parsed.ok()) {
        sender.sendMessage(Component.text(parsed.error()));
        return false;
      }

      List<Entity> targets = findTargets(player, parsed.type(), parsed.radius());
      int affected = applyGlow(player, targets);
      sendResult(player, parsed.type(), affected);

      return true;
    } catch (Exception e) {
      sender.sendMessage(Component.text(String.format(EXCECUTION_ERROR_MESSAGE, e.getMessage())));
      return false;
    }
  }

  private ParseResult parseTargetTypeAndRadius(String label, String[] args) {
    if (args.length < 1) {
      return ParseResult.error(String.format(USAGE_MESSAGE, label));
    }

    String typeArg = normalize(args[0]);
    if (!SUPPORTED_TYPES.contains(typeArg)) {
      return ParseResult.error(String.format(ERROR_MESSAGE, args[0]));
    }

    int radius = DEFAULT_RADIUS;
    if (args.length >= 2) {
      try {
        radius = Math.max(MIN_RADIUS, Integer.parseInt(args[1]));
      } catch (NumberFormatException ignored) {
        return ParseResult.error(RADIUS_ERROR_MESSAGE);
      }
    }

    return ParseResult.success(EntityType.valueOf(typeArg), radius);
  }

  private List<Entity> findTargets(Player player, EntityType targetType, int radius) {
    World world = player.getWorld();
    UUID playerId = player.getUniqueId();
    List<Entity> targets = new ArrayList<>();
    for (Entity entity : world.getNearbyEntities(player.getLocation(), radius, radius, radius)) {
      if (entity.getType() != targetType) continue;
      if (!OwnershipUtil.isOwnedOrTrustedBy(entity, playerId, plugin)) continue;
      targets.add(entity);
    }
    return targets;
  }

  private int applyGlow(Player player, List<Entity> targets) {
    int affected = 0;
    for (Entity entity : targets) {
      glowService.startGlowForPlayer(player, entity);
      affected++;
    }
    return affected;
  }

  private void sendResult(Player player, EntityType type, int affected) {
    if (affected == 0) {
      player.sendMessage(Component.text(NO_TARGET_MESSAGE));
    } else {
      player.sendMessage(Component.text(String.format(AFFECTED_MESSAGE, affected, type.name())));
    }
  }

  private record ParseResult(boolean ok, String error, EntityType type, int radius) {
    private static ParseResult success(EntityType type, int radius) {
      return new ParseResult(true, null, type, radius);
    }

    private static ParseResult error(String message) {
      return new ParseResult(false, message, null, 0);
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
      String prefix = args[0].toLowerCase(Locale.ROOT);
      return SUPPORTED_TYPES.stream()
          .map(s -> s.toLowerCase(Locale.ROOT))
          .filter(s -> s.startsWith(prefix))
          .collect(Collectors.toList());
    }
    return List.of();
  }

  private static String normalize(String s) {
    return s.trim().toUpperCase(Locale.ROOT).replace('-', '_');
  }

}


