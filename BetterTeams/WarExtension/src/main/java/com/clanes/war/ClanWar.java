package com.clanes.war;

import org.bukkit.plugin.java.JavaPlugin;
import com.booksaw.betterTeams.BetterTeams;
import com.booksaw.betterTeams.Team;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.scheduler.BukkitRunnable;

import java.io.File;
import java.util.*;

/**
 * Extension de BetterTeams para Sistema de Guerras entre Clanes
 * Compatible con BetterTeams
 */
public class ClanWar extends JavaPlugin implements Listener {

    private static ClanWar instance;
    private BetterTeams betterTeams;
    private FileConfiguration warConfig;

    // Estado de la guerra actual
    private War currentWar;
    private Map<String, Long> warCooldowns = new HashMap<>();
    private File warConfigFile;

    @Override
    public void onEnable() {
        instance = this;

        // Verificar que BetterTeams está instalado
        if (Bukkit.getPluginManager().getPlugin("BetterTeams") == null) {
            getLogger().severe("BetterTeams no está instalado. Este plugin requiere BetterTeams.");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        betterTeams = BetterTeams.getPlugin(BetterTeams.class);

        // Cargar configuración
        saveDefaultConfig();
        loadWarConfig();

        // Registrar eventos
        getServer().getPluginManager().registerEvents(this, this);

        // Registrar comandos
        getCommand("clanwar").setExecutor(new WarCommand(this));
        getCommand("clanwar").setTabCompleter(new WarTabCompleter());

        getLogger().info("Sistema de Guerras de Clanes activado!");
    }

    @Override
    public void onDisable() {
        if (currentWar != null) {
            currentWar.endWar(null); // Terminar guerra sin ganador
        }
        getLogger().info("Sistema de Guerras de Clanes desactivado.");
    }

    public static ClanWar getInstance() {
        return instance;
    }

    public BetterTeams getBetterTeams() {
        return betterTeams;
    }

    public FileConfiguration getWarConfig() {
        return warConfig;
    }

    private void loadWarConfig() {
        warConfigFile = new File(getDataFolder(), "warconfig.yml");
        if (!warConfigFile.exists()) {
            warConfigFile.getParentFile().mkdirs();
            saveResource("warconfig.yml", false);
        }
        warConfig = YamlConfiguration.loadConfiguration(warConfigFile);
    }

    public War getCurrentWar() {
        return currentWar;
    }

    public void startWar(Team challenger, Team defender) {
        if (currentWar != null) return;

        currentWar = new War(challenger, defender, this);
        currentWar.start();

        // Programar fin de guerra
        int duration = warConfig.getInt("warDuration", 30) * 20 * 60; // Convertir a ticks
        new BukkitRunnable() {
            @Override
            public void run() {
                if (currentWar != null && currentWar.isActive()) {
                    currentWar.endByTime();
                }
            }
        }.runTaskLater(this, duration);
    }

    public void endWar(Team winner) {
        if (currentWar == null) return;

        Team loser = (winner == currentWar.getChallenger()) ? currentWar.getDefender() : currentWar.getChallenger();
        currentWar.endWar(winner);

        // Dar recompensas
        if (winner != null) {
            giveWarRewards(winner, loser);
        }

        // Establecer cooldown
        int cooldown = warConfig.getInt("warCooldown", 60);
        warCooldowns.put(winner != null ? winner.getName() : currentWar.getChallenger().getName(),
                System.currentTimeMillis() + (cooldown * 60 * 1000));
        warCooldowns.put(currentWar.getDefender().getName(),
                System.currentTimeMillis() + (cooldown * 60 * 1000));

        currentWar = null;
    }

    private void giveWarRewards(Team winner, Team loser) {
        // Dar llave KOTH a cada miembro del clan ganador
        String rewardCmd = warConfig.getString("rewardCommand",
                "give %player% tripwire_hook{display:{Name:'\\\"\\u00a76Llave KOTH\\u00a7r\\\"'}} 1");

        for (Player player : winner.getOnlineMembers()) {
            String cmd = rewardCmd.replace("%player%", player.getName());
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), cmd);
            player.sendMessage(colorize("&6&l¡Has recibido una &e&lLlave KOTH &6&lpor ganar la guerra!"));
        }

        // Dar dinero al clan (si Vault está activo)
        double moneyReward = warConfig.getDouble("rewards.money", 1000);
        if (moneyReward > 0 && betterTeams.isVaultEnabled()) {
            winner.setMoney(winner.getMoney() + moneyReward);
        }

        // Dar score al clan
        int scoreReward = warConfig.getInt("rewards.score", 50);
        if (scoreReward > 0) {
            winner.setScore(winner.getScore() + scoreReward);
        }

        // Ejecutar comandos adicionales
        List<String> extraCommands = warConfig.getStringList("rewards.extraCommands");
        for (String cmd : extraCommands) {
            String formattedCmd = cmd.replace("{WINNER}", winner.getName())
                    .replace("{LOSER}", loser.getName());
            Bukkit.dispatchCommand(Bukkit.getConsoleSender(), formattedCmd);
        }
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        if (currentWar == null || !currentWar.isActive()) return;

        Player victim = event.getEntity();
        Player killer = victim.getKiller();

        if (killer == null) return;

        Team victimTeam = Team.getTeam(victim);
        Team killerTeam = Team.getTeam(killer);

        if (victimTeam == null || killerTeam == null) return;

        // Verificar si son de clanes en guerra
        if ((victimTeam.equals(currentWar.getChallenger()) && killerTeam.equals(currentWar.getDefender())) ||
            (victimTeam.equals(currentWar.getDefender()) && killerTeam.equals(currentWar.getChallenger()))) {

            // Es un kill de guerra
            int points = warConfig.getInt("warEvents.enemyKill.points", 1);

            // Bonus si es el líder
            if (victimTeam.getRank(victim.getUniqueId()).equals(TeamRank.OWNER)) {
                points += warConfig.getInt("warEvents.leaderKill.points", 3) - 1;
            }

            currentWar.addScore(killerTeam, points);

            // Mensaje
            String msg = warConfig.getString("messages.killPoints", "&6&l+{POINTS} &6punto de guerra para &b{CLAN}")
                    .replace("{POINTS}", String.valueOf(points))
                    .replace("{CLAN}", killerTeam.getName());

            killer.sendMessage(colorize(msg));

            // Verificar victoria por puntos
            int scoreToWin = warConfig.getInt("scoreToWin", 10);
            if (currentWar.getScore(killerTeam) >= scoreToWin) {
                endWar(killerTeam);
            }
        }
    }

    public boolean isInCooldown(Team team) {
        if (!warCooldowns.containsKey(team.getName())) return false;
        return System.currentTimeMillis() < warCooldowns.get(team.getName());
    }

    public long getCooldownRemaining(Team team) {
        if (!isInCooldown(team)) return 0;
        return (warCooldowns.get(team.getName()) - System.currentTimeMillis()) / (60 * 1000);
    }

    public static String colorize(String message) {
        return message.replaceAll("&([0-9a-fk-or])", "\u00a7$1");
    }
}
