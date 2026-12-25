package dev.mimicry.mimic.goal;

import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;

import java.util.EnumSet;

/**
 * Base de todos los mímicos. Se instala con prioridad 0, así que mientras está
 * activo desplaza a la IA vanilla (vagar, seguir comida, pánico...).
 * Los goals solo se ejecutan en el servidor.
 */
public abstract class MimicGoal extends Goal {
    protected final PathAwareEntity mob;

    protected MimicGoal(PathAwareEntity mob) {
        this.mob = mob;
        setControls(EnumSet.of(Control.MOVE, Control.LOOK));
    }

    /** Disparador: un jugador ha dañado al mímico. */
    public void onDamaged(ServerPlayerEntity player) {}

    /** Disparador: clic derecho. Devuelve true para cancelar la acción vanilla. */
    public boolean onInteract(ServerPlayerEntity player) {
        return false;
    }

    @Override
    public boolean shouldRunEveryTick() {
        return true; // los temporizadores cuentan ticks reales
    }

    protected ServerWorld world() {
        return (ServerWorld) mob.getWorld();
    }

    protected long now() {
        return mob.getWorld().getTime();
    }
}
