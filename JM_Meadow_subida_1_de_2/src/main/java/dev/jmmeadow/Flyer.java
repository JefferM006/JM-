package dev.jmmeadow;

import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;

/** The kinds of flying critters. Sprites are 32x32 particle textures (see assets/jm_meadow/particles). */
public enum Flyer {
    //            id                  frames  flap sequence     quad   speed  turn  hoverMin hoverMax flapTicks
    BUTTERFLY_ORANGE("butterfly_orange", 3, new int[]{0, 1, 2, 1}, 0.115f, 0.020f, 0.9, 0.35, 1.10, 2),
    BUTTERFLY_BLUE("butterfly_blue",     3, new int[]{0, 1, 2, 1}, 0.115f, 0.020f, 0.9, 0.35, 1.10, 2),
    BUTTERFLY_YELLOW("butterfly_yellow", 3, new int[]{0, 1, 2, 1}, 0.115f, 0.020f, 0.9, 0.35, 1.10, 2),
    BUTTERFLY_PINK("butterfly_pink",     3, new int[]{0, 1, 2, 1}, 0.115f, 0.020f, 0.9, 0.35, 1.10, 2),
    BEE("bee",                           2, new int[]{0, 1},       0.070f, 0.040f, 0.6, 0.30, 0.80, 1),
    DRAGONFLY("dragonfly",               2, new int[]{0, 1},       0.120f, 0.060f, 0.3, 0.60, 1.30, 1);

    public final String id;
    public final int frames;
    public final int[] seq;
    public final float quad;
    public final float speed;
    public final double turn;
    public final double hoverMin;
    public final double hoverMax;
    public final int flapTicks;

    /** Filled in when the particle type is registered / its sprites are loaded. */
    public SimpleParticleType type;
    public SpriteSet sprites;

    Flyer(String id, int frames, int[] seq, float quad, float speed, double turn,
          double hoverMin, double hoverMax, int flapTicks) {
        this.id = id;
        this.frames = frames;
        this.seq = seq;
        this.quad = quad;
        this.speed = speed;
        this.turn = turn;
        this.hoverMin = hoverMin;
        this.hoverMax = hoverMax;
        this.flapTicks = flapTicks;
    }
}
