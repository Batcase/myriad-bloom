package com.myriadbloom.client;

import com.myriadbloom.world.entity.CandyTreeMan;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * 糖果树人：参考虚无世界（DivineRPG）的树人——粗壮树干身躯、树枝手臂、树根双腿、头顶树冠，
 * 树干正面有一张脸。配色换成糖果世界的奶白树皮 + 彩色泡泡糖树叶。
 */
public class CandyTreeManModel extends EntityModel<CandyTreeMan> {
    private final ModelPart root;
    private final ModelPart branchLeft;
    private final ModelPart branchRight;
    private final ModelPart rootLeft;
    private final ModelPart rootRight;
    private final ModelPart canopy;
    private final ModelPart trunk;

    public CandyTreeManModel(ModelPart root) {
        this.root = root;
        this.trunk = root.getChild("trunk");
        this.canopy = root.getChild("canopy");
        this.branchLeft = root.getChild("branch_left");
        this.branchRight = root.getChild("branch_right");
        this.rootLeft = root.getChild("root_left");
        this.rootRight = root.getChild("root_right");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();

        // 树干身躯（略呈上窄下宽）
        root.addOrReplaceChild("trunk", CubeListBuilder.create()
                        .texOffs(0, 0).addBox(-7.0F, -34.0F, -6.0F, 14, 34, 12),
                PartPose.offset(0.0F, 24.0F, 0.0F));

        // 头顶树冠（三层，越上越小）
        root.addOrReplaceChild("canopy", CubeListBuilder.create()
                        .texOffs(64, 0).addBox(-12.0F, -5.0F, -11.0F, 24, 5, 22)
                        .texOffs(64, 34).addBox(-9.0F, -10.0F, -8.0F, 18, 5, 16)
                        .texOffs(64, 66).addBox(-5.0F, -14.0F, -5.0F, 10, 4, 10),
                PartPose.offset(0.0F, -10.0F, 0.0F));

        // 树枝手臂（上粗下细，带分叉）
        root.addOrReplaceChild("branch_left", CubeListBuilder.create()
                        .texOffs(0, 52).addBox(0.0F, -2.0F, -3.0F, 5, 18, 6)
                        .texOffs(0, 78).addBox(2.0F, 14.0F, -2.0F, 3, 8, 4),
                PartPose.offset(7.0F, -6.0F, 0.0F));
        root.addOrReplaceChild("branch_right", CubeListBuilder.create()
                        .texOffs(0, 52).addBox(-5.0F, -2.0F, -3.0F, 5, 18, 6)
                        .texOffs(0, 78).addBox(-5.0F, 14.0F, -2.0F, 3, 8, 4),
                PartPose.offset(-7.0F, -6.0F, 0.0F));

        // 树根腿
        root.addOrReplaceChild("root_left", CubeListBuilder.create()
                        .texOffs(0, 92).addBox(-4.0F, 0.0F, -4.0F, 7, 14, 8),
                PartPose.offset(4.0F, 24.0F, 0.0F));
        root.addOrReplaceChild("root_right", CubeListBuilder.create()
                        .texOffs(0, 92).addBox(-3.0F, 0.0F, -4.0F, 7, 14, 8),
                PartPose.offset(-4.0F, 24.0F, 0.0F));

        return LayerDefinition.create(mesh, 160, 128);
    }

    @Override
    public void setupAnim(CandyTreeMan entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        float wake = entity.disguised() ? 0.0F
                : Mth.clamp(entity.wakeProgress() / (float) CandyTreeMan.WAKE_TICKS, 0.0F, 1.0F);

        // 四肢从树干里伸出来
        this.branchLeft.visible = wake > 0.05F;
        this.branchRight.visible = wake > 0.05F;
        this.rootLeft.visible = wake > 0.25F;
        this.rootRight.visible = wake > 0.25F;

        this.branchLeft.xRot = -1.5F + wake * 1.5F;
        this.branchRight.xRot = -1.5F + wake * 1.5F;
        this.branchLeft.zRot = -0.7F + wake * 0.65F;
        this.branchRight.zRot = 0.7F - wake * 0.65F;

        float swing = wake * limbSwingAmount;
        this.rootLeft.xRot = Mth.cos(limbSwing * 0.7F) * 0.9F * swing;
        this.rootRight.xRot = Mth.cos(limbSwing * 0.7F + Mth.PI) * 0.9F * swing;

        // 树冠随呼吸轻摆
        this.canopy.zRot = Mth.sin(ageInTicks * 0.03F) * 0.05F * (1.0F - wake * 0.5F);
        this.canopy.y = -10.0F - wake * 2.0F;
    }

    @Override
    public void renderToBuffer(com.mojang.blaze3d.vertex.PoseStack pose,
                               com.mojang.blaze3d.vertex.VertexConsumer consumer, int light, int overlay,
                               int colour) {
        this.root.render(pose, consumer, light, overlay, colour);
    }
}
