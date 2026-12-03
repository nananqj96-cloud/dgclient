package dev.aether.module.impl;

import dev.aether.module.Module;
import dev.aether.module.Category;
import dev.aether.settings.BooleanSetting;
import dev.aether.settings.ColorSetting;
import dev.aether.settings.ModeSetting;
import dev.aether.settings.SliderSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class HitParticlesModule extends Module {
    private static final String TYPE_CRIT = "Crit";
    private static final String TYPE_MAGIC_CRIT = "Magic Crit";
    private static final String TYPE_SPARK = "Spark";
    private static final String TYPE_FLAME = "Flame";
    private static final String TYPE_SOUL_FLAME = "Soul Flame";
    private static final String TYPE_END_ROD = "End Rod";
    private static final String TYPE_TOTEM = "Totem";
    private static final String TYPE_HEART = "Heart";
    private static final String TYPE_DUST = "Dust";
    private static final String ORIGIN_IMPACT = "Impact";
    private static final String ORIGIN_BODY = "Body";
    private static final String TARGETS_LIVING = "Living";
    private static final String TARGETS_PLAYERS = "Players";
    private static final String TARGETS_ALL = "All";
    private static final String COLOR_CUSTOM = "Custom";
    private static final String COLOR_ACCENT = "Accent";
    private static final double LIFT = 0.25;
    private static final int PEEP_DUST = 16743112;
    public final ModeSetting type = this.addSetting(new ModeSetting("Type", "Type", "Crit", "Crit", "Magic Crit", "Spark", "Flame", "Soul Flame", "End Rod", "Totem", "Heart", "Dust"));
    public final BooleanSetting rainbow = this.addSetting(new BooleanSetting("Rainbow", "Rainbow", false));
    public final SliderSetting amount = this.addSetting(new SliderSetting("Amount", "Amount", 10.0, 1.0, 40.0, 1.0F));
    public final SliderSetting size = this.addSetting(new SliderSetting("Size", "Size", 1.0, 0.5, 2.0, 0.1F));
    public final SliderSetting lifetime = this.addSetting(new SliderSetting("Lifetime", "Lifetime", 1.0, 0.5, 3.0, 0.1F));
    public final SliderSetting glow = this.addSetting(new SliderSetting("Glow", "Glow", 80.0, 0.0, 200.0, 1.0F));
    public final BooleanSetting shockwave = this.addSetting(new BooleanSetting("Shockwave", "Shockwave", false));
    public final SliderSetting spread = this.addSetting(new SliderSetting("Spread", "Spread", 1.0, 0.25, 3.0, 0.25F));
    private final ModeSetting origin = this.addSetting(new ModeSetting("Origin", "Origin", "Impact", "Impact", "Body"));
    private final BooleanSetting onlyCrits = this.addSetting(new BooleanSetting("Only Crits", "Only Crits", false));
    private final ModeSetting targets = this.addSetting(new ModeSetting("Targets", "Targets", "Living", "Living", "Players", "All"));
    private final ModeSetting dustColorMode = this.addSetting(new ModeSetting("Color", "Color", "Accent", "Custom", "Accent"));
    private final ColorSetting dustColor = this.addSetting(new ColorSetting("Custom Color", "Custom Color", -657929));
    private final SliderSetting dustSize = this.addSetting(new SliderSetting("Dust Size", "Dust Size", 1.0, 0.5, 2.0, 0.1F));
    private final RandomSource random = RandomSource.create();

    public java.util.List<Object> particles() {
        return java.util.List.of();
    }

    public void clear() {
        // stub - no particle state to clear
    }

    public void spawnAt(double x, double y, double z) {
        // stub - no particle spawn logic
    }

    public HitParticlesModule() {
        super("hit-particles", "Spawns particles where your hits land.", Category.VISUALS);
        this.dustColorMode.visibleWhen(() -> this.type.is("Dust"));
        this.dustColor.visibleWhen(() -> this.type.is("Dust") && this.dustColorMode.is("Custom"));
        this.dustSize.visibleWhen(() -> this.type.is("Dust"));
    }

    @Override
    protected void onEnable() {
    }

//     private void onAttack(PlayerAttackEntityEvent event) {
        // Minecraft mc = Minecraft.getInstance();
        // if (mc.isSameThread()) {
            // LocalPlayer player = mc.player;
            // ClientLevel level = mc.level;
            // Entity target = event.target;
            // if (player != null && level != null && target != null && target != player) {
                // if (target.isAttackable() && this.accepts(target)) {
                    // if (!this.onlyCrits.get() || isCritical(player, target)) {
                        // this.spawnBurst(mc, level, player, target);
                    // }
                // }
            // }
        // }
    // }

    private boolean accepts(Entity target) {
        return switch (this.targets.get()) {
            case "Players" -> target instanceof Player;
            case "All" -> true;
            default -> target instanceof LivingEntity;
        };
    }

    private static boolean isCritical(LocalPlayer player, Entity target) {
        return player.getAttackStrengthScale(0.5F) > 0.9F
            && player.fallDistance > 0.0
            && !player.onGround()
            && !player.onClimbable()
            && !player.isInWater()
            && !player.isMobilityRestricted()
            && !player.isPassenger()
            && !player.isSprinting()
            && target instanceof LivingEntity;
    }

    private void spawnBurst(Minecraft mc, ClientLevel level, LocalPlayer player, Entity target) {
        HitParticlesModule.Burst burst = this.burst();
        AABB box = target.getBoundingBox();
        Vec3 center = box.getCenter();
        boolean body = this.origin.is("Body");
        Vec3 impact = body ? null : impactPoint(mc, player, target, box);
        Vec3 fallbackOut = player.getLookAngle().reverse();
        double spreadScale = this.spread.get();
        double jitter = burst.jitter() * spreadScale;
        int count = this.amount.getInt();
        float pink = 0.0F;
        ParticleOptions pinkDust = pink > 0.0F ? new DustParticleOptions(16743112, 0.9F) : null;

        for (int i = 0; i < count; i++) {
            Vec3 from = body ? this.randomPointIn(box) : impact;
            Vec3 out = from.subtract(center);
            out = out.lengthSqr() < 1.0E-6 ? fallbackOut : out.normalize();
            Vec3 dir = out.scale(0.8).add(this.randomUnit()).add(0.0, 0.25, 0.0).normalize();
            double speed = burst.speed() * spreadScale * (0.6 + 0.4 * this.random.nextDouble());
            ParticleOptions particle = pinkDust != null && this.random.nextFloat() < pink ? pinkDust : burst.particle();
            level.addParticle(
                particle,
                true,
                false,
                from.x + this.random.nextGaussian() * jitter,
                from.y + this.random.nextGaussian() * jitter,
                from.z + this.random.nextGaussian() * jitter,
                dir.x * speed,
                dir.y * speed,
                dir.z * speed
            );
        }
    }

    private HitParticlesModule.Burst burst() {
        return switch (this.type.get()) {
            case "Magic Crit" -> new HitParticlesModule.Burst(ParticleTypes.ENCHANTED_HIT, 0.8, 0.1);
            case "Spark" -> new HitParticlesModule.Burst(ParticleTypes.ELECTRIC_SPARK, 0.16, 0.1);
            case "Flame" -> new HitParticlesModule.Burst(ParticleTypes.FLAME, 0.035, 0.12);
            case "Soul Flame" -> new HitParticlesModule.Burst(ParticleTypes.SOUL_FIRE_FLAME, 0.035, 0.12);
            case "End Rod" -> new HitParticlesModule.Burst(ParticleTypes.END_ROD, 0.09, 0.1);
            case "Totem" -> new HitParticlesModule.Burst(ParticleTypes.TOTEM_OF_UNDYING, 0.45, 0.1);
            case "Heart" -> new HitParticlesModule.Burst(ParticleTypes.HEART, 0.0, 0.35);
            case "Dust" -> new HitParticlesModule.Burst(new DustParticleOptions(this.dustRgb(), this.dustSize.getFloat()), 1.0, 0.3);
            default -> new HitParticlesModule.Burst(ParticleTypes.CRIT, 0.8, 0.1);
        };
    }

    private int dustRgb() {
        int argb = this.dustColor.get();
        return argb & 16777215;
    }

    private static Vec3 impactPoint(Minecraft mc, LocalPlayer player, Entity target, AABB box) {
        if (mc.hitResult instanceof EntityHitResult hit && hit.getEntity() == target) {
            return hit.getLocation();
        } else {
            Vec3 eye = player.getEyePosition();
            return new Vec3(Mth.clamp(eye.x, box.minX, box.maxX), Mth.clamp(eye.y, box.minY, box.maxY), Mth.clamp(eye.z, box.minZ, box.maxZ));
        }
    }

    private Vec3 randomPointIn(AABB box) {
        return new Vec3(
            box.minX + box.getXsize() * (0.1 + 0.8 * this.random.nextDouble()),
            box.minY + box.getYsize() * (0.1 + 0.8 * this.random.nextDouble()),
            box.minZ + box.getZsize() * (0.1 + 0.8 * this.random.nextDouble())
        );
    }

    private Vec3 randomUnit() {
        Vec3 v = new Vec3(this.random.nextGaussian(), this.random.nextGaussian(), this.random.nextGaussian());
        return v.lengthSqr() < 1.0E-9 ? new Vec3(0.0, 1.0, 0.0) : v.normalize();
    }

        private record Burst(ParticleOptions particle, double speed, double jitter) {
    }
}
