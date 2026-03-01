package ua.vdev.clantopaddon.command;

import org.bukkit.entity.Player;
import ua.vdev.clantopaddon.ClanTopAddon;
import ua.vdev.clantopaddon.TopConfig;
import ua.vdev.clantopaddon.database.KillStorage;
import ua.vdev.primeclans.PrimeClans;
import ua.vdev.primeclans.api.ClanProvider;
import ua.vdev.primeclans.api.command.AddonSubCommand;
import ua.vdev.primeclans.model.Clan;
import ua.vdev.vlibapi.player.PlayerMsg;

import java.util.*;
import java.util.stream.Collectors;

public class TopCommand implements AddonSubCommand {

    private final ClanTopAddon addon;

    public TopCommand(ClanTopAddon addon) {
        this.addon = addon;
    }

    @Override
    public String getName() { return "top"; }

    @Override
    public boolean requiresClan() { return false; }

    @Override
    public boolean requiresNoClan() { return false; }

    @Override
    public void execute(Player player, String[] args) {
        TopConfig config = addon.getTopConfig();

        if (args.length < 2) {
            PlayerMsg.send(player, config.getMsgUsage());
            return;
        }

        switch (args[1].toLowerCase()) {
            case "exp" -> sendTop(player, TopType.EXP);
            case "money" -> sendTop(player, TopType.MONEY);
            case "kill" -> sendTop(player, TopType.KILL);
            default -> PlayerMsg.send(player, config.getMsgUnknownType());
        }
    }

    @Override
    public List<String> tabComplete(Player player, String[] args) {
        if (args.length == 2) {
            String input = args[1].toLowerCase();
            return List.of("exp", "money", "kill").stream()
                    .filter(s -> s.startsWith(input))
                    .collect(Collectors.toList());
        }
        return List.of();
    }

    private void sendTop(Player player, TopType type) {
        TopConfig config = addon.getTopConfig();
        ClanProvider provider = addon.getClanProvider();
        KillStorage storage = addon.getKillStorage();
        String empty = config.getEmptySlot();

        List<String> lines = switch (type) {
            case EXP -> config.getExpTopLines();
            case MONEY -> config.getMoneyTopLines();
            case KILL -> config.getKillTopLines();
        };

        if (lines.isEmpty()) return;

        List<Clan> allClans = collectAllClans(provider);
        Map<String, String> placeholders = switch (type) {
            case EXP -> buildExpPlaceholders(allClans);
            case MONEY -> buildMoneyPlaceholders(allClans);
            case KILL -> buildKillPlaceholders(allClans, storage);
        };

        for (String line : lines) {
            String result = replacePlaceholders(line, placeholders);
            result = result.replaceAll("\\{[^}]+}", empty);
            PlayerMsg.send(player, result);
        }
    }

    private Map<String, String> buildExpPlaceholders(List<Clan> clans) {
        List<Clan> sorted = clans.stream()
                .sorted(Comparator.comparingLong(Clan::exp).reversed())
                .collect(Collectors.toList());

        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < sorted.size(); i++) {
            int rank = i + 1;
            map.put("clan_name_exp_" + rank, sorted.get(i).name());
            map.put("value_exp_" + rank, String.valueOf(sorted.get(i).exp()));
        }
        return map;
    }

    private Map<String, String> buildMoneyPlaceholders(List<Clan> clans) {
        List<Clan> sorted = clans.stream()
                .sorted(Comparator.comparingDouble(Clan::balance).reversed())
                .collect(Collectors.toList());

        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < sorted.size(); i++) {
            int rank = i + 1;
            map.put("clan_name_money_" + rank, sorted.get(i).name());
            map.put("value_money_" + rank, formatMoney(sorted.get(i).balance()));
        }
        return map;
    }

    private Map<String, String> buildKillPlaceholders(List<Clan> clans, KillStorage storage) {
        List<Map.Entry<String, Long>> sorted = clans.stream()
                .map(c -> Map.entry(c.name(), storage.getKills(c.name())))
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .collect(Collectors.toList());

        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < sorted.size(); i++) {
            int rank = i + 1;
            map.put("clan_name_kill_" + rank, sorted.get(i).getKey());
            map.put("value_kill_" + rank, String.valueOf(sorted.get(i).getValue()));
        }
        return map;
    }

    private List<Clan> collectAllClans(ClanProvider provider) {
        return provider.getClanNames().stream()
                .map(provider::getClan)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .collect(Collectors.toList());
    }

    private String replacePlaceholders(String text, Map<String, String> map) {
        String result = text;
        for (Map.Entry<String, String> entry : map.entrySet()) {
            result = result.replace("{" + entry.getKey() + "}", entry.getValue());
        }
        return result;
    }

    private String formatMoney(double amount) {
        try {
            return PrimeClans.getInstance()
                    .getEconomyManager()
                    .format(amount);
        } catch (Exception e) {
            return String.valueOf(amount);
        }
    }

    private enum TopType { EXP, MONEY, KILL }
}