package dev.mimicry.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;

/**
 * Parte opcional y solo visual. No necesita paquetes de red: el equipamiento
 * de las entidades ya lo sincroniza vanilla.
 */
public class MimicryClient implements ClientModInitializer {
    @Override
    @SuppressWarnings("unchecked")
    public void onInitializeClient() {
        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            if (type == EntityType.PIG || type == EntityType.COW || type == EntityType.SHEEP) {
                helper.register(new EquippedItemsFeature<>(
                        (FeatureRendererContext<LivingEntity, EntityModel<LivingEntity>>) (Object) renderer,
                        context.getItemRenderer()));
            }
        });
    }
}
