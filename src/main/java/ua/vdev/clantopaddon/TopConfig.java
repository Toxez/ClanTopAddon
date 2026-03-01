package ua.vdev.clantopaddon;

import org.bukkit.configuration.file.FileConfiguration;

import java.util.List;

public class TopConfig {

    private final ClanTopAddon addon;

    public TopConfig(ClanTopAddon addon) {
        this.addon = addon;
    }

    public String getEmptySlot() {
        return get().getString("empty-slot");
    }

    public List<String> getExpTopLines() {
        return get().getStringList("clan-top-exp");
    }

    public List<String> getMoneyTopLines() {
        return get().getStringList("clan-top-money");
    }

    public List<String> getKillTopLines() {
        return get().getStringList("clan-top-kill");
    }

    public String getMsgUsage() {
        return get().getString("messages.usage");
    }

    public String getMsgUnknownType() {
        return get().getString("messages.unknown-type");
    }

    public void reload() {
        addon.reloadConfig();
    }

    private FileConfiguration get() {
        return addon.getConfig();
    }
}