package com.clanes.war;

import com.booksaw.betterTeams.Team;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

/**
 * Comando /clanwar para gestionar guerras
 */
public class WarCommand implements CommandExecutor {

    private final ClanWar plugin;

    public WarCommand(ClanWar plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(ClanWar.colorize("&4Este comando solo puede ser usado por jugadores."));
            return true;
        }

        Player player = (Player) sender;
        Team playerTeam = Team.getTeam(player);

        if (playerTeam == null) {
            player.sendMessage(ClanWar.colorize("&4Debes estar en un clan para usar este comando."));
            return true;
        }

        if (args.length == 0) {
            showHelp(player);
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "declare":
            case "declarar":
                handleDeclare(player, playerTeam, args);
                break;

            case "status":
            case "estado":
                handleStatus(player);
                break;

            case "score":
            case "puntuacion":
                handleScore(player);
                break;

            case "surrender":
            case "rendirse":
                handleSurrender(player, playerTeam);
                break;

            case "accept":
            case "aceptar":
                handleAccept(player, playerTeam, args);
                break;

            case "admin":
                if (player.hasPermission("clanwar.admin")) {
                    handleAdmin(player, args);
                } else {
                    player.sendMessage(ClanWar.colorize("&4No tienes permiso."));
                }
                break;

            default:
                showHelp(player);
                break;
        }

        return true;
    }

    private void handleDeclare(Player player, Team playerTeam, String[] args) {
        if (args.length < 2) {
            player.sendMessage(ClanWar.colorize("&6Uso: /clanwar declare <clan>"));
            return;
        }

        // Verificar cooldown
        if (plugin.isInCooldown(playerTeam)) {
            long remaining = plugin.getCooldownRemaining(playerTeam);
            String msg = plugin.getWarConfig().getString("messages.cooldown", "&4Debes esperar {TIME} minutos")
                    .replace("{TIME}", String.valueOf(remaining));
            player.sendMessage(ClanWar.colorize(msg));
            return;
        }

        // Verificar si ya hay una guerra activa
        if (plugin.getCurrentWar() != null) {
            player.sendMessage(ClanWar.colorize(plugin.getWarConfig().getString("messages.alreadyWar",
                    "&4Ya hay una guerra en curso")));
            return;
        }

        // Verificar jugadores online mínimos
        int minPlayers = plugin.getWarConfig().getInt("minPlayersOnline", 2);
        if (playerTeam.getOnlineMembers().size() < minPlayers) {
            String msg = plugin.getWarConfig().getString("messages.insufficientPlayers",
                    "&4Necesitas al menos {MIN} jugadores online")
                    .replace("{MIN}", String.valueOf(minPlayers));
            player.sendMessage(ClanWar.colorize(msg));
            return;
        }

        // Buscar clan objetivo
        Team targetTeam = Team.getTeam(args[1]);
        if (targetTeam == null) {
            player.sendMessage(ClanWar.colorize("&4Ese clan no existe."));
            return;
        }

        if (targetTeam.equals(playerTeam)) {
            player.sendMessage(ClanWar.colorize("&4No puedes declararte guerra a ti mismo."));
            return;
        }

        // Verificar que el clan objetivo tenga suficientes jugadores
        if (targetTeam.getOnlineMembers().size() < minPlayers) {
            player.sendMessage(ClanWar.colorize("&4El clan objetivo no tiene suficientes jugadores online."));
            return;
        }

        // Iniciar guerra
        plugin.startWar(playerTeam, targetTeam);
    }

    private void handleStatus(Player player) {
        War currentWar = plugin.getCurrentWar();

        if (currentWar == null || !currentWar.isActive()) {
            player.sendMessage(ClanWar.colorize(plugin.getWarConfig().getString("messages.noWar",
                    "&4No hay guerra activa actualmente")));
            return;
        }

        player.sendMessage(ClanWar.colorize("&6===== &lESTADO DE GUERRA&6 ====="));
        player.sendMessage(ClanWar.colorize("&eDesafiante: &f" + currentWar.getChallenger().getName()));
        player.sendMessage(ClanWar.colorize("&eDefensor: &f" + currentWar.getDefender().getName()));
        player.sendMessage(ClanWar.colorize("&ePuntuación:"));
        player.sendMessage(ClanWar.colorize("  &7- " + currentWar.getChallenger().getName() + ": &a" + currentWar.getScore(currentWar.getChallenger())));
        player.sendMessage(ClanWar.colorize("  &7- " + currentWar.getDefender().getName() + ": &a" + currentWar.getScore(currentWar.getDefender())));
        player.sendMessage(ClanWar.colorize("&eDuración: &f" + currentWar.getDuration() + " minutos"));
    }

    private void handleScore(Player player) {
        War currentWar = plugin.getCurrentWar();

        if (currentWar == null || !currentWar.isActive()) {
            player.sendMessage(ClanWar.colorize(plugin.getWarConfig().getString("messages.noWar",
                    "&4No hay guerra activa actualmente")));
            return;
        }

        Team challenger = currentWar.getChallenger();
        Team defender = currentWar.getDefender();

        player.sendMessage(ClanWar.colorize("&6===== &lPUNTUACIÓN&6 ====="));
        player.sendMessage(ClanWar.colorize("&b" + challenger.getName() + ": &6" + currentWar.getScore(challenger) + " puntos"));
        player.sendMessage(ClanWar.colorize("&b" + defender.getName() + ": &6" + currentWar.getScore(defender) + " puntos"));
    }

    private void handleSurrender(Player player, Team playerTeam) {
        War currentWar = plugin.getCurrentWar();

        if (currentWar == null || !currentWar.isActive()) {
            player.sendMessage(ClanWar.colorize(plugin.getWarConfig().getString("messages.noWar",
                    "&4No hay guerra activa actualmente")));
            return;
        }

        // Verificar que es líder del clan
        if (!playerTeam.getRank(player.getUniqueId()).equals(TeamRank.OWNER) &&
            !playerTeam.getRank(player.getUniqueId()).equals(TeamRank.ADMIN)) {
            player.sendMessage(ClanWar.colorize("&4Solo líderes o administradores pueden rendirse."));
            return;
        }

        // Rendirse = el otro equipo gana
        Team winner = (playerTeam.equals(currentWar.getChallenger())) ? currentWar.getDefender() : currentWar.getChallenger();
        plugin.endWar(winner);
    }

    private void handleAccept(Player player, Team playerTeam, String[] args) {
        player.sendMessage(ClanWar.colorize("&6Las guerras se inician automáticamente cuando se declaran."));
        player.sendMessage(ClanWar.colorize("&6Usa /clanwar status para ver el estado actual."));
    }

    private void handleAdmin(Player player, String[] args) {
        if (args.length < 2) {
            player.sendMessage(ClanWar.colorize("&6Comandos admin: stop"));
            return;
        }

        if (args[1].equalsIgnoreCase("stop")) {
            if (plugin.getCurrentWar() != null) {
                plugin.endWar(null);
                player.sendMessage(ClanWar.colorize("&aGuerra detenida por administrador."));
            } else {
                player.sendMessage(ClanWar.colorize("&4No hay guerra activa."));
            }
        }
    }

    private void showHelp(Player player) {
        player.sendMessage(ClanWar.colorize("&6===== &lSISTEMA DE GUERRAS&6 ====="));
        player.sendMessage(ClanWar.colorize("&e/clanwar declare <clan> &7- Declarar guerra a un clan"));
        player.sendMessage(ClanWar.colorize("&e/clanwar status &7- Ver estado de la guerra actual"));
        player.sendMessage(ClanWar.colorize("&e/clanwar score &7- Ver puntuación de la guerra"));
        player.sendMessage(ClanWar.colorize("&e/clanwar surrender &7- Rendirse (líderes/admin)"));
        player.sendMessage(ClanWar.colorize("&6================================"));
        player.sendMessage(ClanWar.colorize("&7Gana puntos matando jugadores del clan enemigo."));
        player.sendMessage(ClanWar.colorize("&7El primer clan en llegar a 10 puntos gana la guerra."));
        player.sendMessage(ClanWar.colorize("&7¡Los ganadores reciben una &6&lLLAVE KOTH&7!"));
    }
}
