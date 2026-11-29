package dev.jmmeadow;

import net.fabricmc.fabric.api.client.model.loading.v1.ExtraModelKey;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BlockStateModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * Catalog of the decoration models (assets/jm_meadow/models/block/decor) and the position-based
 * random choice of what goes on each grass block. Everything is plain block-model geometry
 * baked into the chunk mesh: no entities, no per-frame cost.
 */
public final class Decor {
    /** model name (file name without .json, inside models/block/decor) -> key used to fetch the baked model. */
    public static final Map<String, ExtraModelKey<BlockStateModel>> KEYS = new LinkedHashMap<>();

    // crossed planes: two variants each (v0 / v1 mirror the uv so neighbours do not look identical)
    static final String[] GRASS_LOW = planes("grass_low_a", "grass_low_b");
    static final String[] GRASS_MID = planes("grass_mid_a", "grass_mid_b");
    static final String[] GRASS_TALL = planes("grass_tall_a", "grass_tall_b");
    static final String[] MUSHROOMS = planes("mush_red", "mush_brown", "mush_tan");
    static final String[] FERNS = planes("fern_1", "fern_2");
    static final String[] PUFFS = planes("puff_1", "puff_2");
    static final String[] ACORNS = planes("acorn_1");
    static final String[] CRITTERS = planes("critter_ladybug", "critter_beetle", "critter_snail");
    // flat decals lying on the block: four rotations each
    static final String[] LEAVES = flats("leaf_1", "leaf_2", "leaf_3");
    static final String[] MOSS = flats("moss_1", "moss_2");
    static final String[] ANTS = flats("ants_1", "ants_2");

    private static String[] planes(String... bases) {
        List<String> out = new ArrayList<>();
        for (String b : bases) for (int v = 0; v < 2; v++) out.add(register(b + "_v" + v));
        return out.toArray(new String[0]);
    }

    private static String[] flats(String... bases) {
        List<String> out = new ArrayList<>();
        for (String b : bases) for (int r = 0; r < 4; r++) out.add(register(b + "_r" + r));
        return out.toArray(new String[0]);
    }

    private static String register(String name) {
        KEYS.put(name, ExtraModelKey.create(() -> JmMeadow.MOD_ID + ":" + name));
        return name;
    }

    // ------------------------------------------------------------------ random helpers
    private static final long SEED = 0x6A6D6D6561646F77L;

    private static long mix(long z) {
        z = (z ^ (z >>> 30)) * 0xbf58476d1ce4e5b9L;
        z = (z ^ (z >>> 27)) * 0x94d049bb133111ebL;
        return z ^ (z >>> 31);
    }

    private static double frac(long h) {
        return (h >>> 11) / (double) (1L << 53);
    }

    private static String pick(String[] names, long h) {
        return names[(int) Math.floorMod(h >>> 7, (long) names.length)];
    }

    // ------------------------------------------------------------------ emission
    static void emit(QuadEmitter emitter, BlockAndTintGetter view, BlockPos pos, BlockState state,
                     RandomSource random, Predicate<Direction> cull, MeadowConfig c) {
        long h = mix(pos.asLong() ^ SEED);
        ModelManager mm = Minecraft.getInstance().getModelManager();

        // 1) grass: bare / low / mid / tall. grassDensity scales how many blocks get any grass.
        if (c.grass && c.grassDensity > 0) {
            double any = Math.min(1.0, 0.64 * c.grassDensity);
            double r = frac(mix(h + 1));
            if (r < any) {
                double k = r / any;                       // 0..1 inside the "has grass" share
                double lush = Math.max(0.0, c.grassDensity - 1.0);
                String[] set = k < 0.375 - lush * 0.2 ? GRASS_LOW : (k < 0.75 - lush * 0.2 ? GRASS_MID : GRASS_TALL);
                put(mm, pick(set, mix(h + 2)), emitter, view, pos, state, random, cull);
            }
        }

        // 2) small details, each independent
        double d = Math.max(0.0, c.detailDensity);
        if (d <= 0) return;
        if (c.fallenLeaves && frac(mix(h + 11)) < 0.14 * d) put(mm, pick(LEAVES, mix(h + 12)), emitter, view, pos, state, random, cull);
        if (c.moss && frac(mix(h + 21)) < 0.08 * d) put(mm, pick(MOSS, mix(h + 22)), emitter, view, pos, state, random, cull);
        if (c.mushrooms && frac(mix(h + 31)) < 0.040 * d) put(mm, pick(MUSHROOMS, mix(h + 32)), emitter, view, pos, state, random, cull);
        if (c.ferns && frac(mix(h + 41)) < 0.050 * d) put(mm, pick(FERNS, mix(h + 42)), emitter, view, pos, state, random, cull);
        if (c.dandelionPuffs && frac(mix(h + 51)) < 0.040 * d) put(mm, pick(PUFFS, mix(h + 52)), emitter, view, pos, state, random, cull);
        if (c.acorns && frac(mix(h + 61)) < 0.030 * d) put(mm, pick(ACORNS, mix(h + 62)), emitter, view, pos, state, random, cull);
        if (c.ants && frac(mix(h + 71)) < 0.020 * d) put(mm, pick(ANTS, mix(h + 72)), emitter, view, pos, state, random, cull);
        if (c.critters && frac(mix(h + 81)) < 0.025 * d) put(mm, pick(CRITTERS, mix(h + 82)), emitter, view, pos, state, random, cull);
    }

    private static void put(ModelManager mm, String name, QuadEmitter emitter, BlockAndTintGetter view, BlockPos pos,
                            BlockState state, RandomSource random, Predicate<Direction> cull) {
        BlockStateModel model = mm.getModel(KEYS.get(name));
        if (model != null) model.emitQuads(emitter, view, pos, state, random, cull);
    }

    private Decor() {
    }
}
