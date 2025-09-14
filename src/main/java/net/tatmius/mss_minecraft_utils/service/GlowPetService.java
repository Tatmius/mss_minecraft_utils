package net.tatmius.mss_minecraft_utils.service;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public class GlowPetService {
  private final Plugin plugin;
  private final Map<String, Integer> userEntityTasks = new ConcurrentHashMap<>();

  private static final long GLOW_DURATION_TICKS = 100L * 20L; // 100秒

  public GlowPetService(Plugin plugin) {
    this.plugin = plugin;
  }

  public void startGlowForPlayer(Player player, Entity entity) {
    String key = player.getUniqueId() + "_" + entity.getUniqueId();

    cancelExistingGlowForUser(key);

    entity.setGlowing(true);

    int taskId = Bukkit.getScheduler().runTaskLater(plugin, () -> {
      try {
        if (!entity.isDead()) {
          entity.setGlowing(false);
        }
      } catch (Exception e) {
        plugin.getLogger().warning("発光解除でエラー: " + e.getMessage());
      } finally {
        userEntityTasks.remove(key);
      }
    }, GLOW_DURATION_TICKS).getTaskId();

    userEntityTasks.put(key, taskId);
  }

  public void cancelGlowForEntity(UUID entityId) {
    userEntityTasks.entrySet().removeIf(entry -> {
      if (entry.getKey().endsWith("_" + entityId)) {
        Bukkit.getScheduler().cancelTask(entry.getValue());
        return true;
      }
      return false;
    });
  }

  public void cleanup() {
    for (int taskId : userEntityTasks.values()) {
      Bukkit.getScheduler().cancelTask(taskId);
    }

    // 現在追跡しているエンティティの発光を解除
    Set<java.util.UUID> entityIds = new HashSet<>();
    for (String key : userEntityTasks.keySet()) {
      int idx = key.lastIndexOf('_');
      if (idx > 0 && idx + 1 < key.length()) {
        String uuidStr = key.substring(idx + 1);
        try {
          java.util.UUID id = java.util.UUID.fromString(uuidStr);
          entityIds.add(id);
        } catch (IllegalArgumentException e) {
          plugin.getLogger().warning("想定外形式のキー: " + key + " " + e.getMessage());
        }
      }
    }

    for (java.util.UUID id : entityIds) {
      Entity entity = Bukkit.getEntity(id);
      if (entity != null) {
        try {
          entity.setGlowing(false);
        } catch (Exception e) {
          plugin.getLogger().warning("発光解除(cleanup)でエラー: " + e.getMessage());
        }
      }
    }

    userEntityTasks.clear();
  }

  private void cancelExistingGlowForUser(String key) {
    Integer taskId = userEntityTasks.get(key);
    if (taskId != null) {
      Bukkit.getScheduler().cancelTask(taskId);
      userEntityTasks.remove(key);
    }
  }

  public void cancelAllTasksForPlayer(UUID playerId) {
    userEntityTasks.entrySet().removeIf(entry -> {
      return entry.getKey().startsWith(playerId + "_");
    });
  }
}


