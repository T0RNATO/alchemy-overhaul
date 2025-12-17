package tornato.alchemy_overhaul.client;

import net.fabricmc.fabric.api.transfer.v1.client.fluid.FluidVariantRendering;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.client.render.*;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactory;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.fluid.Fluids;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import tornato.alchemy_overhaul.blocks.PotBlockEntity;

public class PotBlockEntityRenderer implements BlockEntityRenderer<PotBlockEntity> {
    private final BlockEntityRendererFactory.Context ctx;

    public PotBlockEntityRenderer(BlockEntityRendererFactory.Context ctx) {
        this.ctx = ctx;
    }

    static final float SCALE = 0.5f;
    static final float DIST_FROM_ORIGIN = 0.15f;
    static final float TILT_ANGLE = 60;
    static final Quaternionf TILT = new Quaternionf().rotateX(rad(TILT_ANGLE));
    static final Quaternionf ROTATION = new Quaternionf().rotateAxis(rad(72), new Vector3f(0, 1, 0).rotateX(rad(180 - TILT_ANGLE)));

    static final float WATER_START = 4f / 16f;
    static final float WATER_END = 12f / 16f;

    static final FluidVariant fluidVariant = FluidVariant.of(Fluids.WATER);

    @Override
    public void render(PotBlockEntity entity, float tickDelta, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light, int overlay) {
        var items = entity.items();

        var renderer = ctx.getItemRenderer();
        var potion = entity.getPotion();
        float water_level = entity.getLevel() * 0.5f / 3;

        // Render items in pot
        matrices.push();
        matrices.translate(0.5, water_level / 2 + 0.1, 0.5);
        matrices.multiply(TILT);
        matrices.translate(-DIST_FROM_ORIGIN, 0, 0);
        matrices.scale(SCALE, SCALE, SCALE);

        items.forEach(item -> {
            if (!item.isEmpty()) {
                renderer.renderItem(item, ModelTransformationMode.GROUND, light, overlay, matrices, vertexConsumers, entity.getWorld(), 0);
                matrices.multiply(ROTATION, DIST_FROM_ORIGIN / SCALE, 0f, 0f);
            }
        });
        matrices.pop();

        if (potion != null) {
            int color = PotionContentsComponent.getColor(potion);
            var sprite = FluidVariantRendering.getSprites(fluidVariant)[0];
            var renderLayer = RenderLayer.getEntityTranslucentCull(sprite.getAtlasId());
            var vertexConsumer = vertexConsumers.getBuffer(renderLayer);

            float minU = sprite.getFrameU(WATER_START);
            float maxU = sprite.getFrameU(WATER_END);
            float minV = sprite.getFrameV(WATER_START);
            float maxV = sprite.getFrameV(WATER_END);

            // Render liquid in pot
            var entry = matrices.peek();
            vert(light, overlay, color, vertexConsumer, minU, minV, maxV, water_level, entry, WATER_START, WATER_END);
            vert(light, overlay, color, vertexConsumer, maxU, maxV, minV, water_level, entry, WATER_END, WATER_START);
        }
    }

    private void vert(int light, int overlay, int color, VertexConsumer vertexConsumer, float minU, float minV, float maxV, float water_level, MatrixStack.Entry entry, float waterStart, float waterEnd) {
        vertexConsumer.vertex(entry, waterStart, water_level, waterStart).color(color).texture(minU, maxV).light(light).overlay(overlay).normal(0.0F, 1.0F, 0.0F);
        vertexConsumer.vertex(entry, waterStart, water_level, waterEnd)  .color(color).texture(minU, minV).light(light).overlay(overlay).normal(0.0F, 1.0F, 0.0F);
    }

    private static float rad(double deg) {
        return (float) Math.toRadians(deg);
    }
}
