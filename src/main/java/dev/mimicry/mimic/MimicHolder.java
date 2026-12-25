package dev.mimicry.mimic;

import dev.mimicry.mimic.goal.MimicGoal;
import org.jetbrains.annotations.Nullable;

/** Interfaz "pato" que MobEntityMixin añade a todos los MobEntity. */
public interface MimicHolder {
    @Nullable
    MimicGoal mimicry$getGoal();

    void mimicry$setGoal(MimicGoal goal);
}
