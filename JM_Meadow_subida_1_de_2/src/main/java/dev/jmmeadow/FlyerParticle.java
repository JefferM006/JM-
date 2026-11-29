package dev.jmmeadow;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * A flying critter drawn as a camera-facing sprite. It is only a particle: it has no AI,
 * cannot be hit, does not collide and does not exist for the server.
 */
public class FlyerParticle extends SingleQuadParticle {
    /** how many are alive right now */
    public static int count = 0;

    private final Flyer flyer;
    private final float phase;
    private final double hover;
    private double heading;
    private boolean counted = true;

    public FlyerParticle(ClientLevel level, double x, double y, double z, Flyer flyer) {
        super(level, x, y, z, flyer.sprites.first());
        this.flyer = flyer;
        this.quadSize = flyer.quad;
        this.lifetime = 1200 + this.random.nextInt(1200);
        this.hasPhysics = false;
        this.gravity = 0.0F;
        this.phase = this.random.nextFloat() * 6.2831855F;
        this.hover = flyer.hoverMin + this.random.nextDouble() * (flyer.hoverMax - flyer.hoverMin);
        this.heading = this.random.nextDouble() * Math.PI * 2.0;
        count++;
    }

    @Override
    protected SingleQuadParticle.Layer getLayer() {
        return SingleQuadParticle.Layer.TRANSLUCENT;
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;

        if (this.age++ >= this.lifetime || tooFar()) {
            this.remove();
            return;
        }

        // wander: small random turns every few ticks, speed that breathes
        if (this.age % 6 == 0) {
            this.heading += (this.random.nextDouble() - 0.5) * flyer.turn;
        }
        double speed = flyer.speed * (0.6 + 0.4 * Math.sin(this.age * 0.07 + this.phase));
        double nx = this.x + Math.cos(this.heading) * speed;
        double nz = this.z + Math.sin(this.heading) * speed;

        // stay a little above the ground, bobbing gently
        int ground = this.level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(this.x), Mth.floor(this.z));
        double target = ground + this.hover + Math.sin(this.age * 0.15 + this.phase) * 0.12;
        double ny = this.y + Mth.clamp((target - this.y) * 0.08, -0.04, 0.04);
        this.setPos(nx, ny, nz);

        // wing flap
        int step = (this.age / flyer.flapTicks) % flyer.seq.length;
        this.setSprite(flyer.sprites.get(flyer.seq[step], flyer.frames - 1));

        // fade out during the last second
        int left = this.lifetime - this.age;
        if (left < 20) this.setAlpha(left / 20.0F);
    }

    private boolean tooFar() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return true;
        double max = MeadowConfig.get().despawnDistance;
        return mc.player.distanceToSqr(this.x, this.y, this.z) > max * max;
    }

    @Override
    public void remove() {
        if (counted) {
            counted = false;
            count--;
        }
        super.remove();
    }
}
