package com.myriadbloom.client;

import com.myriadbloom.world.entity.SealedMaiden;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * 被封印的少女：冰山下沉睡的少女。苍白的肤色、冰蓝色的长发、白蓝长裙，
 * 悬浮在空中，双臂轻垂，头发和裙摆随寒气飘动。
 */
public class SealedMaidenModel extends EntityModel<SealedMaiden> {
    private final ModelPart head;
    private final ModelPart hairBack;
    private final ModelPart hairLeft;
    private final ModelPart hairRight;
    private final ModelPart bangs;
    private final ModelPart body;
    private final ModelPart skirt;
    private final ModelPart armLeft;
    private final ModelPart armRight;
    private final ModelPart legLeft;
    private final ModelPart legRight;

    public SealedMaidenModel(ModelPart root) {
        this.head = root.getChild("head");
        this.hairBack = root.getChild("hair_back");
        this.hairLeft = root.getChild("hair_left");
        this.hairRight = root.getChild("hair_right");
        this.bangs = root.getChild("bangs");
        this.body = root.getChild("body");
        this.skirt = root.getChild("skirt");
        this.armLeft = root.getChild("arm_left");
        this.armRight = root.getChild("arm_right");
        this.legLeft = root.getChild("leg_left");
        this.legRight = root.getChild("leg_right");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        root.addOrReplaceChild("head", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("hair_back", CubeListBuilder.create()
                        .texOffs(32, 0).addBox(-5.0F, -9.0F, 3.0F, 10, 12, 2),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("bangs", CubeListBuilder.create()
                        .texOffs(0, 16).addBox(-4.0F, -8.0F, -5.0F, 8, 4, 1),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("hair_left", CubeListBuilder.create()
                        .texOffs(0, 22).addBox(-5.0F, -8.0F, -4.0F, 1, 9, 8),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("hair_right", CubeListBuilder.create()
                        .texOffs(20, 22).addBox(4.0F, -8.0F, -4.0F, 1, 9, 8),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        root.addOrReplaceChild("body", CubeListBuilder.create()
                        .texOffs(0, 32).addBox(-4.0F, 0.0F, -2.0F, 8, 12, 4),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("skirt", CubeListBuilder.create()
                        .texOffs(24, 32).addBox(-5.0F, 8.0F, -3.0F, 10, 10, 6),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        root.addOrReplaceChild("arm_left", CubeListBuilder.create()
                        .texOffs(0, 48).addBox(0.0F, 0.0F, -2.0F, 3, 11, 4),
                PartPose.offset(5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("arm_right", CubeListBuilder.create()
                        .texOffs(0, 48).addBox(-3.0F, 0.0F, -2.0F, 3, 11, 4),
                PartPose.offset(-5.0F, 2.0F, 0.0F));
        root.addOrReplaceChild("leg_left", CubeListBuilder.create()
                        .texOffs(16, 48).addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4),
                PartPose.offset(2.0F, 18.0F, 0.0F));
        root.addOrReplaceChild("leg_right", CubeListBuilder.create()
                        .texOffs(16, 48).addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4),
                PartPose.offset(-2.0F, 18.0F, 0.0F));

        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(SealedMaiden entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        float bob = Mth.sin(ageInTicks * 0.05F) * 1.2F;

        this.head.yRot = netHeadYaw * ((float) Math.PI / 180.0F) * 0.4F
                + Mth.sin(ageInTicks * 0.02F) * 0.06F;
        this.head.xRot = headPitch * ((float) Math.PI / 180.0F) * 0.3F;
        this.head.y = bob * 0.4F;
        this.hairBack.yRot = this.head.yRot * 0.5F;
        this.hairBack.xRot = Mth.sin(ageInTicks * 0.04F) * 0.04F;
        this.hairLeft.zRot = Mth.sin(ageInTicks * 0.05F) * 0.05F - 0.06F;
        this.hairRight.zRot = -Mth.sin(ageInTicks * 0.05F) * 0.05F + 0.06F;
        this.bangs.yRot = this.head.yRot;

        this.body.y = bob * 0.3F;
        this.skirt.y = bob * 0.3F;
        this.skirt.xRot = Mth.sin(ageInTicks * 0.04F) * 0.03F;
        this.armLeft.xRot = Mth.sin(ageInTicks * 0.03F) * 0.06F;
        this.armRight.xRot = -Mth.sin(ageInTicks * 0.03F) * 0.06F;
        this.armLeft.zRot = -0.12F;
        this.armRight.zRot = 0.12F;
        this.legLeft.xRot = Mth.sin(ageInTicks * 0.03F) * 0.05F;
        this.legRight.xRot = -Mth.sin(ageInTicks * 0.03F) * 0.05F;
    }

    @Override
    public void renderToBuffer(com.mojang.blaze3d.vertex.PoseStack pose,
                               com.mojang.blaze3d.vertex.VertexConsumer consumer, int light, int overlay,
                               int colour) {
        this.head.render(pose, consumer, light, overlay, colour);
        this.hairBack.render(pose, consumer, light, overlay, colour);
        this.hairLeft.render(pose, consumer, light, overlay, colour);
        this.hairRight.render(pose, consumer, light, overlay, colour);
        this.bangs.render(pose, consumer, light, overlay, colour);
        this.body.render(pose, consumer, light, overlay, colour);
        this.skirt.render(pose, consumer, light, overlay, colour);
        this.armLeft.render(pose, consumer, light, overlay, colour);
        this.armRight.render(pose, consumer, light, overlay, colour);
        this.legLeft.render(pose, consumer, light, overlay, colour);
        this.legRight.render(pose, consumer, light, overlay, colour);
    }
}
