package dev.mimicry.mixin;

import dev.mimicry.mimic.MimicHolder;
import dev.mimicry.mimic.MimicManager;
import dev.mimicry.mimic.goal.MimicGoal;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.ai.goal.GoalSelector;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.ServerWorldAccess;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MobEntity.class)
public abstract class MobEntityMixin implements MimicHolder {
    @Shadow @Final protected GoalSelector goalSelector;

    @Unique private MimicGoal mimicry$goal;

    @Override
    public MimicGoal mimicry$getGoal() {
        return mimicry$goal;
    }

    @Override
    public void mimicry$setGoal(MimicGoal goal) {
        mimicry$goal = goal;
        goalSelector.add(0, goal);
    }

    /** Spawn natural, huevos, /summon sin NBT, generación de aldeas, etc. */
    @Inject(method = "initialize", at = @At("RETURN"))
    private void mimicry$onInitialize(ServerWorldAccess world, LocalDifficulty difficulty,
                                      SpawnReason reason, EntityData data,
                                      CallbackInfoReturnable<EntityData> cir) {
        if ((Object) this instanceof PathAwareEntity mob) {
            MimicManager.rollSpawn(mob);
        }
    }

    /** Clic derecho. En el cliente mimicry$goal siempre es null. */
    @Inject(method = "interact", at = @At("HEAD"), cancellable = true)
    private void mimicry$onInteract(PlayerEntity player, Hand hand,
                                    CallbackInfoReturnable<ActionResult> cir) {
        if (mimicry$goal != null && player instanceof ServerPlayerEntity serverPlayer
                && !serverPlayer.isSpectator() && ((MobEntity) (Object) this).isAlive()
                && mimicry$goal.onInteract(serverPlayer)) {
            cir.setReturnValue(ActionResult.SUCCESS);
        }
    }
}
