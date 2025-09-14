package net.tatmius.mss_minecraft_utils.listeners;

import net.tatmius.mss_minecraft_utils.service.GlowPetService;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityRemoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class GlowPetServiceCleanupListener implements Listener {
  private final GlowPetService glowPetService;

  public GlowPetServiceCleanupListener(GlowPetService glowPetService) {
    this.glowPetService = glowPetService;
  }

  @EventHandler
  public void onEntityDeath(EntityDeathEvent event) {
    glowPetService.cancelGlowForEntity(event.getEntity().getUniqueId());
  }

  @EventHandler
  public void onEntityRemove(EntityRemoveEvent event) {
    glowPetService.cancelGlowForEntity(event.getEntity().getUniqueId());
  }

  @EventHandler
  public void onPlayerQuit(PlayerQuitEvent event) {
      glowPetService.cancelAllTasksForPlayer(event.getPlayer().getUniqueId());
  }
}


