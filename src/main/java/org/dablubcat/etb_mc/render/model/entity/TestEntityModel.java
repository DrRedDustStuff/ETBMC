package org.dablubcat.etb_mc.render.model.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.util.math.MatrixStack;
import org.dablubcat.etb_mc.entity.TestEntity;

@Environment(EnvType.CLIENT)
public class TestEntityModel extends EntityModel<TestEntity> {
    private final ModelPart root;

    public TestEntityModel(ModelPart root) {
        super();
        this.root = root.getChild("root");
    }

    @Override
    public void setAngles(TestEntity entity, float limbAngle, float limbDistance, float animationProgress, float headYaw, float headPitch) {

    }

    public ModelPart getPart() { return this.root; }

    @Override
    public void render(MatrixStack matrices, VertexConsumer vertices, int light, int overlay, int color) {
        this.getPart().render(matrices, vertices, light, overlay);
    }
}
