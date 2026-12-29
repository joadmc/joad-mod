package com.joad.economy;

import com.joad.JoadMod;
import com.joad.economy.Missions.Stat;
//? >=1.20.5
import net.minecraft.core.component.DataComponents;
//? end
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.ServerStatsCounter;
import net.minecraft.stats.Stats;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Lee el progreso de las misiones en el servidor a partir de las estadísticas de Minecraft (las mismas de la pantalla
 * de Estadísticas), así un cliente modificado no puede inventarse el progreso. Lo que Minecraft no cuenta
 * (golpes, minutos en el Nether/End/bajo tierra, niveles subidos, cajas) lo cuenta {@link ServerEconomy}.
 */
public final class MissionStats {
    private MissionStats() {}

    private static List<Block> ores = List.of(), logs = List.of(), diamonds = List.of();
    private static List<Item> foods = List.of();
    private static List<EntityType<?>> monsters = List.of();
    //? >=1.19
    private static final List<EntityType<?>> BOSSES = List.of(EntityType.WITHER, EntityType.ENDER_DRAGON, EntityType.WARDEN, EntityType.ELDER_GUARDIAN);
    //? else
    private static final List<EntityType<?>> BOSSES = List.of(EntityType.WITHER, EntityType.ENDER_DRAGON, EntityType.ELDER_GUARDIAN);
    //? end

    /** Arma las listas de menas, troncos, comidas y monstruos (hace falta que las etiquetas ya estén cargadas). */
    public static void rebuildCaches() {
        List<Block> o = new ArrayList<>(), l = new ArrayList<>();
        for (Block b : BuiltInRegistries.BLOCK) {
            var s = b.defaultBlockState();
            if (s.is(com.joad.OreTags.COAL_ORES) || s.is(com.joad.OreTags.IRON_ORES) || s.is(com.joad.OreTags.GOLD_ORES) || s.is(com.joad.OreTags.COPPER_ORES)
                || s.is(com.joad.OreTags.DIAMOND_ORES) || s.is(com.joad.OreTags.EMERALD_ORES) || s.is(com.joad.OreTags.LAPIS_ORES) || s.is(com.joad.OreTags.REDSTONE_ORES)
                || b == Blocks.NETHER_QUARTZ_ORE || b == Blocks.ANCIENT_DEBRIS || b == JoadMod.COIN_ORE || b == JoadMod.DEEPSLATE_COIN_ORE) o.add(b);
            if (s.is(BlockTags.LOGS)) l.add(b);
        }
        List<Item> f = new ArrayList<>();
        //? >=1.20.5
        for (Item i : BuiltInRegistries.ITEM) if (i.components().has(DataComponents.FOOD)) f.add(i);
        //? else
        for (Item i : BuiltInRegistries.ITEM) if (i.isEdible()) f.add(i);
        //? end
        List<EntityType<?>> m = new ArrayList<>();
        for (EntityType<?> t : BuiltInRegistries.ENTITY_TYPE) if (t.getCategory() == MobCategory.MONSTER) m.add(t);
        ores = o; logs = l; foods = f; monsters = m;
        diamonds = List.of(Blocks.DIAMOND_ORE, Blocks.DEEPSLATE_DIAMOND_ORE);
    }

    private static long custom(ServerStatsCounter s, Identifier id) {
        return s.getValue(Stats.CUSTOM.get(id));
    }

    private static long mined(ServerStatsCounter s, List<Block> blocks) {
        long n = 0;
        for (Block b : blocks) n += s.getValue(Stats.BLOCK_MINED.get(b));
        return n;
    }

    private static long killed(ServerStatsCounter s, List<EntityType<?>> types) {
        long n = 0;
        for (EntityType<?> t : types) n += s.getValue(Stats.ENTITY_KILLED.get(t));
        return n;
    }

    /** Valor actual de cada estadística, en las unidades de las misiones (bloques, veces, minutos). */
    public static Map<Stat, Long> read(ServerPlayer p, ServerEconomy.PlayerData d) {
        ServerStatsCounter s = p.getStats();
        Map<Stat, Long> out = new EnumMap<>(Stat.class);
        out.put(Stat.WALK, custom(s, Stats.WALK_ONE_CM) / 100);
        out.put(Stat.SPRINT, custom(s, Stats.SPRINT_ONE_CM) / 100);
        out.put(Stat.SNEAK, custom(s, Stats.CROUCH_ONE_CM) / 100);
        out.put(Stat.SWIM, (custom(s, Stats.SWIM_ONE_CM) + custom(s, Stats.WALK_UNDER_WATER_ONE_CM)) / 100);
        out.put(Stat.FLY, custom(s, Stats.AVIATE_ONE_CM) / 100);
        out.put(Stat.RIDE, (custom(s, Stats.HORSE_ONE_CM) + custom(s, Stats.BOAT_ONE_CM) + custom(s, Stats.PIG_ONE_CM)
            + custom(s, Stats.MINECART_ONE_CM) + custom(s, Stats.STRIDER_ONE_CM)) / 100);
        out.put(Stat.CLIMB, custom(s, Stats.CLIMB_ONE_CM) / 100);
        out.put(Stat.JUMP, custom(s, Stats.JUMP));
        long allMined = 0;
        for (Block b : BuiltInRegistries.BLOCK) allMined += s.getValue(Stats.BLOCK_MINED.get(b));
        out.put(Stat.MINE, allMined);
        out.put(Stat.ORE, mined(s, ores));
        out.put(Stat.DIAMOND, mined(s, diamonds));
        out.put(Stat.LOG, mined(s, logs));
        out.put(Stat.KILL, custom(s, Stats.MOB_KILLS));
        out.put(Stat.KILL_HOSTILE, killed(s, monsters));
        out.put(Stat.KILL_ZOMBIE, (long) s.getValue(Stats.ENTITY_KILLED.get(EntityType.ZOMBIE)));
        out.put(Stat.KILL_SKELETON, (long) s.getValue(Stats.ENTITY_KILLED.get(EntityType.SKELETON)));
        out.put(Stat.KILL_CREEPER, (long) s.getValue(Stats.ENTITY_KILLED.get(EntityType.CREEPER)));
        out.put(Stat.KILL_ENDERMAN, (long) s.getValue(Stats.ENTITY_KILLED.get(EntityType.ENDERMAN)));
        out.put(Stat.KILL_BOSS, killed(s, BOSSES));
        long eaten = 0;
        for (Item i : foods) eaten += s.getValue(Stats.ITEM_USED.get(i));
        out.put(Stat.EAT, eaten);
        out.put(Stat.PLAY_MIN, custom(s, Stats.PLAY_TIME) / 1200);
        out.put(Stat.HIT, d.hits);
        out.put(Stat.XP_LEVEL, d.levelsGained);
        out.put(Stat.NETHER_MIN, d.netherSeconds / 60);
        out.put(Stat.END_MIN, d.endSeconds / 60);
        out.put(Stat.DEEP_MIN, d.deepSeconds / 60);
        out.put(Stat.OPEN_CRATE, (long) d.cratesOpened);
        return out;
    }
}
