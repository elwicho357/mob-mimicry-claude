package dev.mimicry.mixin;

import dev.mimicry.mimic.MimicHolder;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    /** Solo reacciona a daño realmente aplicado (incluye flechas del jugador). */
    @Inject(method = "damage", at = @At("RETURN"))
    private void mimicry$onDamage(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ()
                && (Object) this instanceof MimicHolder holder
                && holder.mimicry$getGoal() != null
                && source.getAttacker() instanceof ServerPlayerEntity player) {
            holder.mimicry$getGoal().onDamaged(player);
        }
    }
}
