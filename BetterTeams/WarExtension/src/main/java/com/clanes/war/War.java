package com.clanes.war;

import com.booksaw.betterTeams.Team;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

/**
 * Representa una guerra entre dos clanes
 */
public class War {

    private final Team challenger;
    private final Team defender;
    private final ClanWar plugin;
    private final Map<Team, Integer> scores;
    private boolean active;
    private long startTime;

    public War(Team challenger, Team defender, ClanWar plugin) {
        this.challenger = challenger;
        this.defender = defender;
        this.plugin = plugin;
        this.scores = new HashMap<>();
        this.scores.put(challenger, 0);
        this.scores.put(defender, 0);
        this.active = false;
    }

    public void start() {
        this.active = true;
        this.startTime = System.currentTimeMillis();

        // Anunciar inicio de guerra
        String startMsg = plugin.getWarConfig().getString("messages.warStart",
                "&4&l¡GUERRA! &cEl clan {CHALLENGER} ha declarado guerra a {DEFENDER}!")
                .replace("{CHALLENGER}", challenger.getName())
                .replace("{DEFENDER}", defender.getName());

        for (Player player : challenger.getOnlineMembers()) {
            player.sendTitle("&4&l¡GUERRA!", "&cContra " + defender.getName(), 10, 70, 20);
            player.sendMessage(ClanWar.colorize(startMsg));
        }

        for (Player player : defender.getOnlineMembers()) {
            player.sendTitle("&4&l¡GUERRA!", "&cContra " + challenger.getName(), 10, 70, 20);
            player.sendMessage(ClanWar.colorize(startMsg));
        }
    }

    public void endWar(Team winner) {
        this.active = false;

        Team loser = (winner == challenger) ? defender : challenger;

        if (winner != null) {
            String endMsg = plugin.getWarConfig().getString("messages.warEnd",
                    "&2&l¡VICTORIA! &aEl clan {WINNER} ha ganado la guerra contra {LOSER}!")
                    .replace("{WINNER}", winner.getName())
                    .replace("{LOSER}", loser.getName());

            for (Player player : winner.getOnlineMembers()) {
                player.sendTitle("&2&l¡VICTORIA!", "&aHas ganado la guerra", 10, 100, 20);
                player.sendMessage(ClanWar.colorize(endMsg));
            }

            for (Player player : loser.getOnlineMembers()) {
                player.sendTitle("&4DERROTA", "&cHas perdido la guerra", 10, 100, 20);
                player.sendMessage(ClanWar.colorize(endMsg));
            }
        } else {
            // Guerra terminada por tiempo sin ganador
            String endMsg = "&7La guerra ha terminado sin un ganador claro.";

            for (Player player : challenger.getOnlineMembers()) {
                player.sendMessage(ClanWar.colorize(endMsg));
            }

            for (Player player : defender.getOnlineMembers()) {
                player.sendMessage(ClanWar.colorize(endMsg));
            }
        }
    }

    public void endByTime() {
        // Determinar ganador por puntos
        int challengerScore = scores.get(challenger);
        int defenderScore = scores.get(defender);

        Team winner = null;
        if (challengerScore > defenderScore) {
            winner = challenger;
        } else if (defenderScore > challengerScore) {
            winner = defender;
        }

        plugin.endWar(winner);
    }

    public void addScore(Team team, int points) {
        scores.put(team, scores.getOrDefault(team, 0) + points);
    }

    public int getScore(Team team) {
        return scores.getOrDefault(team, 0);
    }

    public Team getChallenger() {
        return challenger;
    }

    public Team getDefender() {
        return defender;
    }

    public boolean isActive() {
        return active;
    }

    public long getStartTime() {
        return startTime;
    }

    public int getDuration() {
        return (int) ((System.currentTimeMillis() - startTime) / 1000 / 60);
    }
}
