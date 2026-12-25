package dev.mimicry.mimic.goal;

import dev.mimicry.MimicryMod;
import dev.mimicry.config.MimicryConfig;
import net.minecraft.entity.ai.brain.MemoryModuleType;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;

public class BoomVillagerGoal extends MimicGoal {
    private static final int FUSE = 30; // 1,5 s
    private static final Identifier SWELL = MimicryMod.id("boom_swell");

    private boolean lit;
    private int ticks;

    public BoomVillagerGoal(PathAwareEntity mob) {
        super(mob);
    }

    @Override
    public boolean onInteract(ServerPlayerEntity player) {
        if (!lit) {
            lit = true;
            ticks = 0;
            mob.playSound(SoundEvents.ENTITY_CREEPER_PRIMED, 1.0f, 0.5f);
        }
        return true; // nunca abre el comercio
    }

    @Override
    public boolean canStart() {
        return lit;
    }

    @Override
    public boolean shouldContinue() {
        return lit && mob.isAlive();
    }

    @Override
    public void tick() {
        ticks++;
        // El aldeano usa Brain además de goals: hay que borrar su destino.
        mob.getBrain().forget(MemoryModuleType.WALK_TARGET);
        mob.getNavigation().stop();

        // Hinchado mediante el atributo de escala (visible en clientes vanilla).
        EntityAttributeInstance scale = mob.getAttributeInstance(EntityAttributes.GENERIC_SCALE);
        if (scale != null) {
            scale.removeModifier(SWELL);
            scale.addTemporaryModifier(new EntityAttributeModifier(SWELL, 0.4 * ticks / FUSE,
                    EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
        world().spawnParticles(ParticleTypes.SMOKE, mob.getX(), mob.getBodyY(0.7), mob.getZ(),
                4, 0.3, 0.3, 0.3, 0.01);

        if (ticks >= FUSE) {
            lit = false;
            // NONE = daña y empuja, pero no rompe bloques.
            world().createExplosion(mob, mob.getX(), mob.getBodyY(0.5), mob.getZ(),
                    MimicryConfig.get().villagerExplosionPower, World.ExplosionSourceType.NONE);
            mob.discard();
        }
    }
}
