package ua.vdev.clantopaddon;

import org.bukkit.Bukkit;
import ua.vdev.clantopaddon.command.TopCommand;
import ua.vdev.clantopaddon.database.KillDatabase;
import ua.vdev.clantopaddon.database.KillStorage;
import ua.vdev.clantopaddon.listener.KillListener;
import ua.vdev.primeclans.PrimeClans;
import ua.vdev.primeclans.addon.AbstractAddon;
import ua.vdev.primeclans.api.AddonAPI;

public class ClanTopAddon extends AbstractAddon {

    private static ClanTopAddon instance;

    private TopConfig topConfig;
    private KillDatabase killDatabase;
    private KillStorage killStorage;

    @Override
    protected void onEnable() {
        instance = this;
        saveDefaultConfig();
        topConfig = new TopConfig(this);

        killDatabase = new KillDatabase(getDataFolder());
        killDatabase.init();
        killStorage = new KillStorage(killDatabase);

        AddonAPI.onClanDelete(event -> killStorage.deleteClan(event.clan().name()));
        Bukkit.getPluginManager().registerEvents(new KillListener(getClanProvider(), killStorage), PrimeClans.getInstance());
        AddonAPI.registerSubCommand(new TopCommand(this));

        getLogger().info("ClanTopAddon включён");
    }

    @Override
    protected void onDisable() {
        AddonAPI.unregisterSubCommand("top");
        if (killDatabase != null) killDatabase.close();
        getLogger().info("ClanTopAddon выключен");
    }

    public static ClanTopAddon getInstance() { return instance;}
    public TopConfig getTopConfig() { return topConfig;}
    public KillStorage getKillStorage() { return killStorage;}
}