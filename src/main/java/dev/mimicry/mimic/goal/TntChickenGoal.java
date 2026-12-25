package dev.mimicry.mimic.goal;

import dev.mimicry.config.MimicryConfig;
import net.minecraft.entity.TntEntity;
import net.minecraft.entity.ai.FuzzyTargeting;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;

public class TntChickenGoal extends MimicGoal {
    private static final int FLEE_TICKS = 200;

    private ServerPlayerEntity attacker;
    private int fleeTicks;
    private long nextTntAt;

    public TntChickenGoal(PathAwareEntity mob) {
        super(mob);
    }

    @Override
    public void onDamaged(ServerPlayerEntity player) {
        attacker = player;
        fleeTicks = FLEE_TICKS;
        // Speed III = amplificador 2
        mob.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, FLEE_TICKS, 2));

        if (now() < nextTntAt) return; // evita una TNT por cada golpe
        nextTntAt = now() + FLEE_TICKS;

        TntEntity tnt = new TntEntity(world(), mob.getX(), mob.getY(), mob.getZ(), mob);
        tnt.setFuse(MimicryConfig.get().chickenTntFuseTicks);
        world().spawnEntity(tnt);
        mob.playSound(SoundEvents.ENTITY_TNT_PRIMED, 1.0f, 1.0f);
    }

    @Override
    public boolean canStart() {
        return fleeTicks > 0 && mob.isAlive();
    }

    @Override
    public boolean shouldContinue() {
        return canStart();
    }

    @Override
    public void tick() {
        fleeTicks--;
        if (attacker == null || !mob.getNavigation().isIdle()) return;

        Vec3d away = FuzzyTargeting.findFrom(mob, 16, 7, attacker.getPos());
        if (away != null) {
            mob.getNavigation().startMovingTo(away.x, away.y, away.z, 1.4);
        }
    }

    @Override
    public void stop() {
        attacker = null;
        mob.getNavigation().stop();
    }
}
