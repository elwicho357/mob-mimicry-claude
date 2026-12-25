package dev.mimicry.client;

import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.RotationAxis;

/** Dibuja el arco delante del hocico y la armadura robada sobre el lomo. */
public class EquippedItemsFeature<T extends LivingEntity, M extends EntityModel<T>> extends FeatureRenderer<T, M> {
    private static final EquipmentSlot[] ARMOR = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    private final ItemRenderer itemRenderer;

    public EquippedItemsFeature(FeatureRendererContext<T, M> context, ItemRenderer itemRenderer) {
        super(context);
        this.itemRenderer = itemRenderer;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, T entity,
                       float limbAngle, float limbDistance, float tickDelta, float animationProgress,
                       float headYaw, float headPitch) {
        if (entity.isInvisible()) return;

        // Coordenadas de modelo: Y positiva hacia ABAJO, -Z hacia delante. 1 = 1 bloque.
        ItemStack held = entity.getMainHandStack();
        if (!held.isEmpty()) {
            draw(matrices, vertexConsumers, light, entity, held, 0.0f, 0.4f, -0.95f, 0.7f);
        }
        for (int i = 0; i < ARMOR.length; i++) {
            ItemStack armor = entity.getEquippedStack(ARMOR[i]);
            if (!armor.isEmpty()) {
                draw(matrices, vertexConsumers, light, entity, armor, 0.0f, 0.42f, -0.3f + i * 0.22f, 0.45f);
            }
        }
    }

    private void draw(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, T entity,
                      ItemStack stack, float x, float y, float z, float scale) {
        matrices.push();
        matrices.translate(x, y, z);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(180)); // ponerlo derecho
        matrices.scale(scale, scale, scale);
        itemRenderer.renderItem(stack, ModelTransformationMode.FIXED, light, OverlayTexture.DEFAULT_UV,
                matrices, vertexConsumers, entity.getWorld(), entity.getId());
        matrices.pop();
    }
}
