package net.tatmius.mss_minecraft_utils.util;

import java.lang.reflect.Method;
import java.util.UUID;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Fox;
import org.bukkit.entity.Ocelot;
import org.bukkit.entity.Tameable;
import org.bukkit.plugin.Plugin;

public final class OwnershipUtil {
  private OwnershipUtil() {}

  public static boolean isOwnedOrTrustedBy(Entity entity, UUID playerId, Plugin loggerPlugin) {
    if (entity instanceof Tameable) {
      Tameable tameable = (Tameable) entity;
      return tameable.isTamed() && tameable.getOwnerUniqueId() != null && tameable.getOwnerUniqueId().equals(playerId);
    }

    if (entity instanceof Fox) {
      try {
        Method getTrustedPlayers = entity.getClass().getMethod("getTrustedPlayers");
        Object result = getTrustedPlayers.invoke(entity);
        if (result instanceof Iterable) {
          for (Object o : (Iterable<?>) result) {
            if (o instanceof UUID && o.equals(playerId)) {
              return true;
            }
          }
        }
      } catch (ReflectiveOperationException ignored) {
        try {
          Method getFirstTrustedPlayer = entity.getClass().getMethod("getFirstTrustedPlayer");
          Object first = getFirstTrustedPlayer.invoke(entity);
          if (first instanceof UUID && first.equals(playerId)) return true;
        } catch (ReflectiveOperationException e) {
          if (loggerPlugin != null) {
            loggerPlugin.getLogger().warning("Fox信頼システムのリフレクションに失敗: " + e.getMessage());
          }
          return false;
        }
      }
    }

    if (entity instanceof Ocelot) {
      // Ocelotの"trusting"はプレイヤー個別ではないが、逃げなくなる状態として扱う
      return ((Ocelot) entity).isTrusting();
    }

    return false;
  }
}


