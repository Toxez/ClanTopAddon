package ua.vdev.clantopaddon.listener;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import ua.vdev.clantopaddon.database.KillStorage;
import ua.vdev.primeclans.api.ClanProvider;

public class KillListener implements Listener {

    private final ClanProvider clanProvider;
    private final KillStorage killStorage;

    public KillListener(ClanProvider clanProvider, KillStorage killStorage) {
        this.clanProvider = clanProvider;
        this.killStorage  = killStorage;
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        Player killer = victim.getKiller();
        if (killer == null || killer.equals(victim)) return;
        if (clanProvider.isSameClan(killer.getUniqueId(), victim.getUniqueId())) return;

        clanProvider.getPlayerClan(killer.getUniqueId()).ifPresent(clan -> killStorage.increment(clan.name()));
    }
}