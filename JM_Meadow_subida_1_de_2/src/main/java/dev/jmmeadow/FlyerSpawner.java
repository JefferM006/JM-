package dev.jmmeadow;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;

/** Occasionally spawns a flying critter near the player, over grass, during the day. */
public final class FlyerSpawner {
    private static int timer = 0;

    public static void tick(Minecraft mc) {
        ClientLevel level = mc.level;
        if (level == null || mc.player == null || mc.isPaused()) return;

        MeadowConfig c = MeadowConfig.get();
        if (!c.enabled || !c.flyers) return;
        if (++timer < Math.max(1, c.spawnIntervalTicks)) return;
        timer = 0;

        if (FlyerParticle.count >= c.maxFlyers) return;
        if (level.isRaining()) return;
        if (c.daytimeOnly && (level.getGameTime() % 24000L) > 12500L) return;

        RandomSource r = level.getRandom();
        for (int attempt = 0; attempt < 4; attempt++) {
            double ang = r.nextDouble() * Math.PI * 2.0;
            double dist = 8.0 + r.nextDouble() * Math.max(1, c.spawnRadius - 8);
            int x = (int) Math.floor(mc.player.getX() + Math.cos(ang) * dist);
            int z = (int) Math.floor(mc.player.getZ() + Math.sin(ang) * dist);
            int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
            if (!level.getBlockState(new BlockPos(x, y - 1, z)).is(Blocks.GRASS_BLOCK)) continue;

            Flyer f = choose(r);
            if (f.sprites == null) continue; // sprites not loaded yet
            double px = x + 0.5, py = y + 0.4 + r.nextDouble() * 0.6, pz = z + 0.5;
            mc.particleEngine.add(new FlyerParticle(level, px, py, pz, f));
            return;
        }
    }

    private static Flyer choose(RandomSource r) {
        double v = r.nextDouble();
        if (v < 0.70) {
            Flyer[] b = {Flyer.BUTTERFLY_ORANGE, Flyer.BUTTERFLY_BLUE, Flyer.BUTTERFLY_YELLOW, Flyer.BUTTERFLY_PINK};
            return b[r.nextInt(b.length)];
        }
        return v < 0.92 ? Flyer.BEE : Flyer.DRAGONFLY;
    }

    private FlyerSpawner() {
    }
}
