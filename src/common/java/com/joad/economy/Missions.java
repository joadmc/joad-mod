package com.joad.economy;

import java.util.List;

/** Definición de las misiones, compartida por el cliente (pantalla) y el servidor (progreso y premios). */
public final class Missions {
    private Missions() {}

    /** Lo máximo que puede dar una sola misión. */
    public static final int MAX_MISSION_REWARD = 100_000;

    public enum Stat {
        WALK, SPRINT, SNEAK, SWIM, FLY, RIDE, CLIMB, JUMP, MINE, ORE, DIAMOND, LOG,
        KILL, KILL_HOSTILE, KILL_ZOMBIE, KILL_SKELETON, KILL_CREEPER, KILL_ENDERMAN, KILL_BOSS, HIT,
        EAT, XP_LEVEL, NETHER_MIN, END_MIN, DEEP_MIN, PLAY_MIN, OPEN_CRATE
    }

    public enum Difficulty {
        EASY("Fácil", 0x3BD16F), NORMAL("Normal", 0x4FA8FF), HARD("Difícil", 0xB25CFF),
        EXTREME("Extremo", 0xFFAA00), LEGENDARY("Legendario", 0xFF3B4E), MYTHIC("Mítico", 0xFF4FD8);

        private final String label;
        public final int color;

        public String label() { return com.joad.cosmetics.Tr.of("difficulty.joad." + name().toLowerCase(java.util.Locale.ROOT), label); }

        Difficulty(String label, int color) {
            this.label = label;
            this.color = color;
        }
    }

    /** itemId: cosmético exclusivo que se gana la primera vez que reclamas la misión (o null). */
    public record Mission(String id, String title, Stat stat, int goal, Difficulty diff, int reward, String itemId) {
        public Mission {
            reward = Math.min(reward, MAX_MISSION_REWARD);
        }

        /** Título en el idioma del juego (en el servidor, el texto original). */
        @Override
        public String title() { return com.joad.cosmetics.Tr.of("mission.joad." + id, title); }
    }

    public static final List<Mission> ALL = List.of(
        // Fácil
        new Mission("walk_1", "Camina 500 bloques", Stat.WALK, 500, Difficulty.EASY, 150, null),
        new Mission("jump_1", "Salta 100 veces", Stat.JUMP, 100, Difficulty.EASY, 100, null),
        new Mission("mine_1", "Rompe 64 bloques", Stat.MINE, 64, Difficulty.EASY, 200, null),
        new Mission("play_1", "Juega 15 minutos", Stat.PLAY_MIN, 15, Difficulty.EASY, 150, null),
        new Mission("kill_1", "Derrota 5 criaturas", Stat.KILL, 5, Difficulty.EASY, 250, null),
        new Mission("log_1", "Tala 32 troncos", Stat.LOG, 32, Difficulty.EASY, 200, null),
        new Mission("sprint_1", "Corre 300 bloques", Stat.SPRINT, 300, Difficulty.EASY, 150, null),
        new Mission("sneak_1", "Camina agachado 50 bloques", Stat.SNEAK, 50, Difficulty.EASY, 120, null),
        new Mission("eat_1", "Come 10 veces", Stat.EAT, 10, Difficulty.EASY, 120, null),
        new Mission("hit_1", "Da 50 golpes a criaturas", Stat.HIT, 50, Difficulty.EASY, 150, null),
        new Mission("climb_1", "Sube 30 bloques por escaleras o lianas", Stat.CLIMB, 30, Difficulty.EASY, 180, null),
        new Mission("zombie_1", "Derrota 5 zombis", Stat.KILL_ZOMBIE, 5, Difficulty.EASY, 300, null),
        new Mission("ore_1", "Mina 10 menas", Stat.ORE, 10, Difficulty.EASY, 350, null),
        new Mission("crate_1", "Abre 1 caja", Stat.OPEN_CRATE, 1, Difficulty.EASY, 100, null),
        new Mission("xp_1", "Sube 5 niveles de experiencia", Stat.XP_LEVEL, 5, Difficulty.EASY, 400, null),
        // Normal
        new Mission("walk_2", "Camina 3,000 bloques", Stat.WALK, 3000, Difficulty.NORMAL, 600, null),
        new Mission("swim_2", "Nada 300 bloques", Stat.SWIM, 300, Difficulty.NORMAL, 600, null),
        new Mission("mine_2", "Rompe 500 bloques", Stat.MINE, 500, Difficulty.NORMAL, 700, null),
        new Mission("kill_2", "Derrota 25 monstruos", Stat.KILL_HOSTILE, 25, Difficulty.NORMAL, 900, null),
        new Mission("play_2", "Juega 1 hora", Stat.PLAY_MIN, 60, Difficulty.NORMAL, 800, null),
        new Mission("skeleton_2", "Derrota 20 esqueletos", Stat.KILL_SKELETON, 20, Difficulty.NORMAL, 1000, null),
        new Mission("creeper_2", "Derrota 15 creepers", Stat.KILL_CREEPER, 15, Difficulty.NORMAL, 1200, null),
        new Mission("log_2", "Tala 256 troncos", Stat.LOG, 256, Difficulty.NORMAL, 900, null),
        new Mission("ore_2", "Mina 64 menas", Stat.ORE, 64, Difficulty.NORMAL, 1100, null),
        new Mission("ride_2", "Recorre 1,000 bloques montado (caballo, barco, cerdo…)", Stat.RIDE, 1000, Difficulty.NORMAL, 900, null),
        new Mission("deep_2", "Pasa 15 minutos bajo la capa 0", Stat.DEEP_MIN, 15, Difficulty.NORMAL, 1000, null),
        new Mission("nether_2", "Pasa 10 minutos en el Nether", Stat.NETHER_MIN, 10, Difficulty.NORMAL, 1300, null),
        new Mission("crate_2", "Abre 5 cajas", Stat.OPEN_CRATE, 5, Difficulty.NORMAL, 700, null),
        new Mission("eat_2", "Come 64 veces", Stat.EAT, 64, Difficulty.NORMAL, 800, null),
        new Mission("xp_2", "Sube 30 niveles de experiencia", Stat.XP_LEVEL, 30, Difficulty.NORMAL, 1500, null),
        // Difícil
        new Mission("walk_3", "Camina 15,000 bloques", Stat.WALK, 15000, Difficulty.HARD, 2000, null),
        new Mission("mine_3", "Rompe 2,500 bloques", Stat.MINE, 2500, Difficulty.HARD, 2500, null),
        new Mission("kill_3", "Derrota 150 monstruos", Stat.KILL_HOSTILE, 150, Difficulty.HARD, 3000, null),
        new Mission("jump_3", "Salta 2,000 veces", Stat.JUMP, 2000, Difficulty.HARD, 2000, null),
        new Mission("diamond_3", "Mina 16 diamantes", Stat.DIAMOND, 16, Difficulty.HARD, 4000, null),
        new Mission("enderman_3", "Derrota 20 endermans", Stat.KILL_ENDERMAN, 20, Difficulty.HARD, 4500, null),
        new Mission("fly_3", "Vuela 5,000 bloques con élitros", Stat.FLY, 5000, Difficulty.HARD, 4000, null),
        new Mission("sprint_3", "Corre 10,000 bloques", Stat.SPRINT, 10000, Difficulty.HARD, 2500, null),
        new Mission("nether_3", "Pasa 1 hora en el Nether", Stat.NETHER_MIN, 60, Difficulty.HARD, 5000, null),
        new Mission("climb_3", "Sube 500 bloques por escaleras o lianas", Stat.CLIMB, 500, Difficulty.HARD, 2500, null),
        new Mission("zombie_3", "Derrota 100 zombis", Stat.KILL_ZOMBIE, 100, Difficulty.HARD, 3500, null),
        // Extremo
        new Mission("mine_4", "Rompe 10,000 bloques", Stat.MINE, 10000, Difficulty.EXTREME, 6000, null),
        new Mission("kill_4", "Derrota 600 monstruos", Stat.KILL_HOSTILE, 600, Difficulty.EXTREME, 8000, null),
        new Mission("swim_4", "Nada 5,000 bloques", Stat.SWIM, 5000, Difficulty.EXTREME, 6000, null),
        new Mission("play_4", "Juega 8 horas", Stat.PLAY_MIN, 480, Difficulty.EXTREME, 7000, null),
        new Mission("diamond_4", "Mina 64 diamantes", Stat.DIAMOND, 64, Difficulty.EXTREME, 12000, null),
        new Mission("boss_4", "Derrota a un jefe (Wither, Dragón, Warden o Guardián Anciano)", Stat.KILL_BOSS, 1, Difficulty.EXTREME, 15000, null),
        new Mission("end_4", "Pasa 30 minutos en el End", Stat.END_MIN, 30, Difficulty.EXTREME, 9000, null),
        new Mission("fly_4", "Vuela 25,000 bloques con élitros", Stat.FLY, 25000, Difficulty.EXTREME, 10000, null),
        new Mission("ride_4", "Recorre 20,000 bloques montado", Stat.RIDE, 20000, Difficulty.EXTREME, 8000, null),
        new Mission("xp_4", "Sube 150 niveles de experiencia", Stat.XP_LEVEL, 150, Difficulty.EXTREME, 10000, null),
        // Legendario
        new Mission("walk_5", "Camina 100,000 bloques", Stat.WALK, 100000, Difficulty.LEGENDARY, 20000, null),
        new Mission("mine_5", "Rompe 50,000 bloques", Stat.MINE, 50000, Difficulty.LEGENDARY, 20000, null),
        new Mission("kill_5", "Derrota 2,500 monstruos", Stat.KILL_HOSTILE, 2500, Difficulty.LEGENDARY, 25000, null),
        new Mission("boss_5", "Derrota 5 jefes", Stat.KILL_BOSS, 5, Difficulty.LEGENDARY, 40000, null),
        new Mission("diamond_5", "Mina 200 diamantes", Stat.DIAMOND, 200, Difficulty.LEGENDARY, 30000, null),
        new Mission("fly_5", "Vuela 100,000 bloques con élitros", Stat.FLY, 100000, Difficulty.LEGENDARY, 30000, null),
        new Mission("play_5", "Juega 48 horas", Stat.PLAY_MIN, 2880, Difficulty.LEGENDARY, 35000, null),
        new Mission("ore_5", "Mina 5,000 menas", Stat.ORE, 5000, Difficulty.LEGENDARY, 25000, null),
        // Mítico
        new Mission("kill_6", "Derrota 10,000 monstruos", Stat.KILL_HOSTILE, 10000, Difficulty.MYTHIC, 100000, "acc_legend_crown"),
        new Mission("fly_6", "Vuela 250,000 bloques con élitros", Stat.FLY, 250000, Difficulty.MYTHIC, 80000, "wings_champion"),
        new Mission("diamond_6", "Mina 500 diamantes", Stat.DIAMOND, 500, Difficulty.MYTHIC, 90000, "pet_trophy"),
        new Mission("boss_6", "Derrota 20 jefes", Stat.KILL_BOSS, 20, Difficulty.MYTHIC, 100000, null),
        new Mission("walk_6", "Camina 500,000 bloques", Stat.WALK, 500000, Difficulty.MYTHIC, 75000, null),
        new Mission("play_6", "Juega 200 horas", Stat.PLAY_MIN, 12000, Difficulty.MYTHIC, 60000, null)
    );

    /** Misión que regala este cosmético, o null. */
    public static Mission missionFor(String itemId) {
        for (Mission m : ALL) if (itemId.equals(m.itemId())) return m;
        return null;
    }

    public static Mission byId(String id) {
        for (Mission m : ALL) if (m.id().equals(id)) return m;
        return null;
    }
}
