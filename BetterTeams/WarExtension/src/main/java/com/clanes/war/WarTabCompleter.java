package com.clanes.war;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Auto-completado para el comando /clanwar
 */
public class WarTabCompleter implements TabCompleter {

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            completions.addAll(Arrays.asList("declare", "declarar", "status", "estado",
                    "score", "puntuacion", "surrender", "rendirse", "accept", "aceptar"));
            if (sender.hasPermission("clanwar.admin")) {
                completions.add("admin");
            }
        } else if (args.length == 2) {
            if (args[0].equalsIgnoreCase("declare") || args[0].equalsIgnoreCase("declarar")) {
                // Aquí se podrían listar los clanes, pero BetterTeams no expone la lista directamente
                completions.add("<clan>");
            } else if (args[0].equalsIgnoreCase("admin")) {
                completions.add("stop");
            }
        }

        return completions;
    }
}
