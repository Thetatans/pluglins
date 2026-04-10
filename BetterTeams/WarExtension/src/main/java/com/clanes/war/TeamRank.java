package com.clanes.war;

/**
 * Enum para los rangos de un clan en BetterTeams
 * Basado en la API de BetterTeams
 */
public enum TeamRank {
    OWNER("owner"),
    ADMIN("admin"),
    DEFAULT("default");

    private final String name;

    TeamRank(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public static TeamRank fromString(String rank) {
        try {
            return valueOf(rank.toUpperCase());
        } catch (IllegalArgumentException e) {
            return DEFAULT;
        }
    }
}
