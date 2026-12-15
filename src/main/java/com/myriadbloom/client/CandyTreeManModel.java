package com.myriadbloom.client;

import com.myriadbloom.world.entity.CandyTreeMan;
import java.util.Random;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;

/**
 * 糖果树人（Blender v10 定稿模型的 Java 实体版）。
 *
 * <p>结构：树根双腿 + 奶白树干 + 树皮脸 + 五层泡泡糖树冠（粉环、青、黄、薄荷、紫 + 奶油/粉尖）。
 * 使用 512x256 的图集贴图，每个材质占一个 128x64 单元。动画：Idle / Walk / Attack / Fall（倒下）。</p>
 */
public class CandyTreeManModel extends EntityModel<CandyTreeMan> {
    // 图集单元索引（4 列，行高 64，单元宽 128）
    private static final int BARK = 0;
    private static final int PINK = 1;
    private static final int CYAN = 2;
    private static final int YELLOW = 3;
    private static final int MINT = 4;
    private static final int PURPLE = 5;
    private static final int CREAM = 6;
    private static final int DARK = 7;
    private static final int AMBER = 8;
    private static final int BROW = 9;

    private final ModelPart root;
    private final ModelPart disguiseBase;
    private final ModelPart spine;
    private final ModelPart head;
    private final ModelPart crown;
    private final ModelPart armLeftUpper;
    private final ModelPart armLeftLower;
    private final ModelPart armLeftHand;
    private final ModelPart armRightUpper;
    private final ModelPart armRightLower;
    private final ModelPart armRightHand;
    private final ModelPart legLeftUpper;
    private final ModelPart legLeftLower;
    private final ModelPart legLeftFoot;
    private final ModelPart legRightUpper;
    private final ModelPart legRightLower;
    private final ModelPart legRightFoot;

    public CandyTreeManModel(ModelPart root) {
        this.root = root.getChild("root");
        this.disguiseBase = this.root.getChild("disguise_base");
        this.spine = this.root.getChild("spine");
        this.head = this.spine.getChild("head");
        this.crown = this.head.getChild("crown");
        this.armLeftUpper = this.spine.getChild("arm_l_upper");
        this.armLeftLower = this.armLeftUpper.getChild("arm_l_lower");
        this.armLeftHand = this.armLeftLower.getChild("arm_l_hand");
        this.armRightUpper = this.spine.getChild("arm_r_upper");
        this.armRightLower = this.armRightUpper.getChild("arm_r_lower");
        this.armRightHand = this.armRightLower.getChild("arm_r_hand");
        this.legLeftUpper = this.root.getChild("leg_l_upper");
        this.legLeftLower = this.legLeftUpper.getChild("leg_l_lower");
        this.legLeftFoot = this.legLeftLower.getChild("leg_l_foot");
        this.legRightUpper = this.root.getChild("leg_r_upper");
        this.legRightLower = this.legRightUpper.getChild("leg_r_lower");
        this.legRightFoot = this.legRightLower.getChild("leg_r_foot");
    }

    // ------------------------------------------------------------ geometry helpers
    private static int cellU(int cell) {
        return (cell % 4) * 128;
    }

    private static int cellV(int cell) {
        return (cell / 4) * 64;
    }

    /** 在部件局部坐标系里添加盒子：cx/cy/cz 为 Blender 方块单位（相对部件关节），y 轴向下、z 轴向前。 */
    private static CubeListBuilder box(CubeListBuilder b, int cell, float cx, float cy, float cz,
                                       float sx, float sy, float sz) {
        float w = sx * 16.0F;
        float h = sz * 16.0F;
        float d = sy * 16.0F;
        float x = cx * 16.0F - w / 2.0F;
        float y = -cz * 16.0F - h / 2.0F;
        float z = cy * 16.0F - d / 2.0F;
        return b.texOffs(cellU(cell), cellV(cell)).addBox(x, y, z, w, h, d);
    }

    private static PartDefinition rotatedBox(PartDefinition parent, String name, int cell,
                                             float cx, float cy, float cz,
                                             float sx, float sy, float sz,
                                             float rx, float ry, float rz) {
        float w = sx * 16.0F;
        float h = sz * 16.0F;
        float d = sy * 16.0F;
        return parent.addOrReplaceChild(name,
                CubeListBuilder.create().texOffs(cellU(cell), cellV(cell))
                        .addBox(-w / 2.0F, -h / 2.0F, -d / 2.0F, w, h, d),
                PartPose.offsetAndRotation(cx * 16.0F, -cz * 16.0F, cy * 16.0F, rx, ry, rz));
    }

    // ------------------------------------------------------------ layer definition
    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition meshRoot = mesh.getRoot();
        PartDefinition root = meshRoot.addOrReplaceChild("root",
                CubeListBuilder.create(), PartPose.offset(0.0F, 24.0F, 0.0F));

        // 伪装成糖树时填补腿部空档的树干延伸段（从地面到髋部）
        CubeListBuilder baseB = CubeListBuilder.create();
        box(baseB, BARK, 0.0F, 0.0F, -0.59F, 0.86F, 0.54F, 1.18F);
        root.addOrReplaceChild("disguise_base", baseB, PartPose.offset(0.0F, -18.88F, 0.0F));

        // trunk / spine
        CubeListBuilder spineB = CubeListBuilder.create();
        box(spineB, BARK, 0.0F, 0.0F, 0.91F, 0.90F, 0.56F, 1.82F);
        PartDefinition spine = root.addOrReplaceChild("spine", spineB, PartPose.offset(0.0F, -18.88F, 0.0F));

        // head
        CubeListBuilder headB = CubeListBuilder.create();
        box(headB, BARK, 0.0F, 0.0F, 0.28F, 0.80F, 0.54F, 0.56F);
        box(headB, DARK, 0.06F, -0.292F, 0.22F, 0.045F, 0.04F, 0.05F);
        box(headB, DARK, -0.06F, -0.292F, 0.22F, 0.045F, 0.04F, 0.05F);
        box(headB, DARK, 0.0F, -0.285F, 0.11F, 0.46F, 0.06F, 0.17F);
        PartDefinition head = spine.addOrReplaceChild("head", headB, PartPose.offset(0.0F, -29.12F, 0.0F));

        // 眼睛（倾斜的黑色眼窝 + 琥珀色瞳孔）和眉毛
        for (int s = 1; s >= -1; s -= 2) {
            String side = s == 1 ? "l" : "r";
            CubeListBuilder eyeB = CubeListBuilder.create();
            box(eyeB, DARK, 0.0F, 0.0F, 0.0F, 0.22F, 0.07F, 0.18F);
            box(eyeB, AMBER, 0.0F, -0.05F, 0.0F, 0.085F, 0.05F, 0.085F);
            head.addOrReplaceChild("eye_" + side, eyeB,
                    PartPose.offsetAndRotation(0.19F * s * 16.0F, -0.31F * 16.0F,
                            (-0.285F + 0.03F) * 16.0F, 0.0F, 0.0F, -0.26F * s));
            rotatedBox(head, "brow_" + side, BROW, 0.19F * s, -0.335F, 0.46F,
                    0.38F, 0.12F, 0.11F, 0.0F, 0.0F, -0.48F * s);
        }

        // crown: pink ring brim + tiers + puffs
        CubeListBuilder crownB = CubeListBuilder.create();
        // solid pink base slab: closes the connection between head/trunk and the crown
        box(crownB, PINK, 0.0F, 0.0F, 0.12F, 1.96F, 1.96F, 0.24F);
        box(crownB, CYAN, 0.0F, 0.0F, 0.38F, 1.72F, 1.72F, 0.28F);
        box(crownB, YELLOW, 0.0F, 0.0F, 0.65F, 1.38F, 1.38F, 0.26F);
        box(crownB, MINT, 0.0F, 0.0F, 0.90F, 1.06F, 1.06F, 0.24F);
        box(crownB, PURPLE, 0.0F, 0.0F, 1.12F, 0.76F, 0.76F, 0.20F);
        box(crownB, CREAM, 0.0F, 0.0F, 1.29F, 0.38F, 0.38F, 0.14F);
        box(crownB, PINK, 0.0F, 0.0F, 1.42F, 0.22F, 0.22F, 0.12F);

        float[][] puffTiers = {
                {3.56F, 1.00F, PINK, 10},
                {3.80F, 0.88F, CYAN, 8},
                {4.08F, 0.71F, YELLOW, 8},
                {4.34F, 0.55F, MINT, 6},
                {4.58F, 0.40F, PURPLE, 4},
        };
        Random rnd = new Random(7);
        for (int pi = 0; pi < puffTiers.length; pi++) {
            float pz = puffTiers[pi][0];
            float pr = puffTiers[pi][1];
            int cell = (int) puffTiers[pi][2];
            int count = (int) puffTiers[pi][3];
            for (int k = 0; k < count; k++) {
                double angle = Math.PI * 2.0 * k / count + (pi % 2 == 1 ? 0.35 : 0.0);
                double ux = Math.cos(angle);
                double uy = Math.sin(angle);
                double m = Math.max(Math.abs(ux), Math.abs(uy));
                float px = (float) (ux / m * pr * (0.92F + rnd.nextFloat() * 0.12F));
                float py = (float) (uy / m * pr * (0.92F + rnd.nextFloat() * 0.12F));
                float sz = 0.18F + rnd.nextFloat() * 0.08F;
                float cz = pz + sz * 0.5F + 0.005F - 3.56F;
                box(crownB, cell, px, py, cz, sz, sz, sz);
            }
        }
        PartDefinition crown = head.addOrReplaceChild("crown", crownB, PartPose.offset(0.0F, -8.96F, 0.0F));

        // arms: burl blocks + candy puffs + shoulder cap + forks + upper/lower/hand
        for (int s = 1; s >= -1; s -= 2) {
            String side = s == 1 ? "l" : "r";
            int c1 = s == 1 ? PINK : PURPLE;
            int c2 = s == 1 ? CYAN : YELLOW;
            int c3 = s == 1 ? YELLOW : CYAN;
            int c4 = s == 1 ? PURPLE : PINK;

            CubeListBuilder upperB = CubeListBuilder.create();
            // shoulder burls 2x2
            float[] burlX = {0.44F, 0.66F};
            float[] burlY = {-0.11F, 0.11F};
            for (float bx : burlX) {
                for (float by : burlY) {
                    box(upperB, BARK, (bx - 0.48F) * s, by, 2.91F - 2.68F, 0.22F, 0.22F, 0.20F);
                }
            }
            // shoulder candy puffs
            box(upperB, c1, (0.50F - 0.48F) * s, -0.02F, 2.88F - 2.68F, 0.22F, 0.22F, 0.20F);
            box(upperB, c2, (0.66F - 0.48F) * s, 0.05F, 2.84F - 2.68F, 0.18F, 0.18F, 0.18F);
            box(upperB, c3, (0.56F - 0.48F) * s, -0.14F, 2.86F - 2.68F, 0.16F, 0.16F, 0.16F);
            box(upperB, c4, (0.40F - 0.48F) * s, 0.10F, 2.90F - 2.68F, 0.14F, 0.14F, 0.14F);
            // shoulder cap + upper arm
            box(upperB, BARK, (0.54F - 0.48F) * s, 0.0F, 2.72F - 2.68F, 0.36F, 0.44F, 0.30F);
            box(upperB, BARK, (0.70F - 0.48F) * s, 0.0F, 2.30F - 2.68F, 0.34F, 0.40F, 0.84F);
            PartDefinition upper = spine.addOrReplaceChild("arm_" + side + "_upper", upperB,
                    PartPose.offset(0.48F * s * 16.0F, -24.0F, 0.0F));
            rotatedBox(upper, "fork1", BARK, (0.56F - 0.48F) * s, -0.02F, 2.52F - 2.68F,
                    0.14F, 0.26F, 0.34F, 0.0F, 0.0F, -0.55F * s);
            rotatedBox(upper, "fork2", BARK, (0.50F - 0.48F) * s, 0.06F, 2.42F - 2.68F,
                    0.12F, 0.20F, 0.26F, 0.0F, 0.0F, -0.75F * s);
            rotatedBox(upper, "twig", BARK, (0.80F - 0.48F) * s, 0.08F, 2.45F - 2.68F,
                    0.10F, 0.16F, 0.28F, 0.0F, 0.0F, -0.50F * s);

            CubeListBuilder lowerB = CubeListBuilder.create();
            box(lowerB, BARK, 0.0F, 0.0F, 1.53F - 1.90F, 0.32F, 0.38F, 0.72F);
            PartDefinition lower = upper.addOrReplaceChild("arm_" + side + "_lower", lowerB,
                    PartPose.offset(3.52F * s, 12.48F, 0.0F));
            rotatedBox(lower, "elbow_knot", BARK, 0.0F, -0.10F, 1.88F - 1.90F,
                    0.28F, 0.28F, 0.24F, 0.6F, 0.0F, 0.0F);

            CubeListBuilder handB = CubeListBuilder.create();
            box(handB, BARK, 0.0F, 0.0F, 1.07F - 1.18F, 0.30F, 0.36F, 0.24F);
            for (float dx : new float[]{-0.11F, -0.037F, 0.037F, 0.11F}) {
                box(handB, BARK, dx * s, -0.02F, 0.78F - 1.18F, 0.08F, 0.14F, 0.40F);
            }
            box(handB, BARK, -0.20F * s, -0.06F, 0.98F - 1.18F, 0.12F, 0.14F, 0.24F);
            lower.addOrReplaceChild("arm_" + side + "_hand", handB, PartPose.offset(0.0F, 11.52F, 0.0F));
        }

        // legs + root feet
        for (int s = 1; s >= -1; s -= 2) {
            String side = s == 1 ? "l" : "r";
            CubeListBuilder upperB = CubeListBuilder.create();
            box(upperB, BARK, 0.0F, 0.0F, 0.90F - 1.18F, 0.42F, 0.46F, 0.58F);
            PartDefinition upper = root.addOrReplaceChild("leg_" + side + "_upper", upperB,
                    PartPose.offset(0.29F * s * 16.0F, -18.88F, 0.0F));

            CubeListBuilder lowerB = CubeListBuilder.create();
            box(lowerB, BARK, 0.0F, 0.0F, 0.39F - 0.64F, 0.40F, 0.44F, 0.50F);
            PartDefinition lower = upper.addOrReplaceChild("leg_" + side + "_lower", lowerB,
                    PartPose.offset(0.0F, 8.64F, 0.0F));
            rotatedBox(lower, "knee_knot", BARK, 0.0F, -0.09F, 0.63F - 0.64F,
                    0.30F, 0.30F, 0.26F, 0.6F, 0.0F, 0.0F);

            CubeListBuilder footB = CubeListBuilder.create();
            box(footB, BARK, 0.0F, -0.04F, 0.12F - 0.16F, 0.46F, 0.56F, 0.22F);
            box(footB, BARK, 0.0F, -0.02F, 0.18F - 0.16F, 0.46F, 0.48F, 0.16F);
            box(footB, BARK, 0.0F, -0.52F, 0.10F - 0.16F, 0.24F, 0.50F, 0.18F);
            box(footB, BARK, -0.27F * s, -0.05F, 0.09F - 0.16F, 0.34F, 0.22F, 0.16F);
            box(footB, BARK, 0.28F * s, -0.05F, 0.09F - 0.16F, 0.34F, 0.22F, 0.16F);
            box(footB, BARK, 0.0F, 0.38F, 0.10F - 0.16F, 0.24F, 0.36F, 0.17F);
            lower.addOrReplaceChild("leg_" + side + "_foot", footB, PartPose.offset(0.0F, 7.68F, 0.0F));
        }

        return LayerDefinition.create(mesh, 512, 256);
    }

    // ------------------------------------------------------------ animation keyframes
    private static final float[] ATTACK_F = {1.0F, 8.0F, 12.0F, 16.0F, 22.0F, 31.0F};
    private static final float[] ATTACK_ROOT = {0.0F, 0.05F, -0.08F, -0.04F, 0.0F, 0.0F};
    private static final float[] ATTACK_SPINE = {0.0F, -0.15F, 0.32F, 0.26F, 0.10F, 0.0F};
    private static final float[] ATTACK_HEAD = {0.0F, -0.10F, 0.10F, 0.08F, 0.02F, 0.0F};
    private static final float[] ATTACK_CROWN = {0.0F, 0.18F, -0.28F, -0.18F, 0.05F, 0.0F};
    private static final float[] ATTACK_ARM = {0.0F, -2.55F, -0.35F, -0.18F, -0.10F, 0.0F};
    private static final float[] ATTACK_ARM_LZ = {0.0F, -0.25F, -0.10F, -0.10F, 0.0F, 0.0F};
    private static final float[] ATTACK_ARM_RZ = {0.0F, 0.25F, 0.10F, 0.10F, 0.0F, 0.0F};
    private static final float[] ATTACK_ARM_LOWER = {0.0F, -0.25F, 0.05F, 0.02F, -0.10F, 0.0F};

    private static final float[] FALL_F = {1.0F, 5.0F, 12.0F, 22.0F, 26.0F, 33.0F};
    private static final float[] FALL_ROOT = {0.0F, -0.12F, -0.85F, -1.50F, -1.42F, -1.53F};
    private static final float[] FALL_SPINE = {0.0F, -0.12F, 0.12F, 0.05F, 0.02F, 0.0F};
    private static final float[] FALL_HEAD = {0.0F, -0.18F, -0.05F, 0.05F, 0.0F, 0.08F};
    private static final float[] FALL_CROWN = {0.0F, -0.15F, -0.15F, -0.10F, -0.25F, 0.15F};
    private static final float[] FALL_CROWN_Z = {0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.10F};
    private static final float[] FALL_ARM_L = {0.0F, 0.35F, -1.0F, -0.45F, -0.15F, -0.20F};
    private static final float[] FALL_ARM_R = {0.0F, 0.50F, -1.0F, -0.45F, -0.15F, -0.20F};
    private static final float[] FALL_ARM_LOWER = {0.0F, -0.40F, -0.50F, -0.10F, 0.0F, -0.05F};
    private static final float[] FALL_LEG_UPPER = {0.0F, 0.0F, -0.25F, 0.15F, 0.08F, 0.05F};
    private static final float[] FALL_LEG_LOWER = {0.0F, 0.0F, 0.35F, 0.25F, 0.15F, 0.10F};
    private static final float[] FALL_ARM_LZ = {0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.10F};
    private static final float[] FALL_ARM_RZ = {0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.10F};

    private static float kf(float frame, float[] frames, float[] values) {
        if (frame <= frames[0]) {
            return values[0];
        }
        for (int i = 1; i < frames.length; i++) {
            if (frame <= frames[i]) {
                float t = (frame - frames[i - 1]) / (frames[i] - frames[i - 1]);
                return Mth.lerp(t, values[i - 1], values[i]);
            }
        }
        return values[values.length - 1];
    }

    // ------------------------------------------------------------ animation
    @Override
    public void setupAnim(CandyTreeMan entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        // reset animated values
        this.root.y = 24.0F;
        this.root.xRot = 0.0F;
        this.root.yRot = 0.0F;
        this.root.zRot = 0.0F;
        this.spine.y = -18.88F;
        this.spine.xRot = 0.0F;
        this.spine.yRot = 0.0F;
        this.spine.zRot = 0.0F;
        this.head.xRot = 0.0F;
        this.head.yRot = 0.0F;
        this.head.zRot = 0.0F;
        this.crown.xRot = 0.0F;
        this.crown.yRot = 0.0F;
        this.crown.zRot = 0.0F;
        this.armLeftUpper.xRot = 0.0F;
        this.armLeftUpper.yRot = 0.0F;
        this.armLeftUpper.zRot = 0.0F;
        this.armLeftUpper.xScale = 1.0F;
        this.armLeftUpper.yScale = 1.0F;
        this.armLeftUpper.zScale = 1.0F;
        this.armRightUpper.xRot = 0.0F;
        this.armRightUpper.yRot = 0.0F;
        this.armRightUpper.zRot = 0.0F;
        this.armRightUpper.xScale = 1.0F;
        this.armRightUpper.yScale = 1.0F;
        this.armRightUpper.zScale = 1.0F;
        this.armLeftLower.xRot = 0.0F;
        this.armRightLower.xRot = 0.0F;
        this.armLeftHand.xRot = 0.0F;
        this.armRightHand.xRot = 0.0F;
        this.legLeftUpper.xRot = 0.0F;
        this.legLeftUpper.yRot = 0.0F;
        this.legLeftUpper.zRot = 0.0F;
        this.legLeftUpper.xScale = 1.0F;
        this.legLeftUpper.yScale = 1.0F;
        this.legLeftUpper.zScale = 1.0F;
        this.legRightUpper.xRot = 0.0F;
        this.legRightUpper.yRot = 0.0F;
        this.legRightUpper.zRot = 0.0F;
        this.legRightUpper.xScale = 1.0F;
        this.legRightUpper.yScale = 1.0F;
        this.legRightUpper.zScale = 1.0F;
        this.legLeftLower.xRot = 0.0F;
        this.legRightLower.xRot = 0.0F;
        this.legLeftFoot.xRot = 0.0F;
        this.legRightFoot.xRot = 0.0F;
        this.disguiseBase.visible = false;
        this.disguiseBase.yScale = 1.0F;

        boolean dying = entity.deathTicks() > 0 || entity.isDeadOrDying();
        float wake;
        if (dying) {
            wake = 1.0F;
        } else if (entity.disguised()) {
            wake = 0.0F;
        } else {
            wake = Mth.clamp(entity.wakeProgress() / (float) CandyTreeMan.WAKE_TICKS, 0.0F, 1.0F);
        }
        float sw = wake * wake * (3.0F - 2.0F * wake);
        float grow = 1.0F - sw;

        // ---- wake / disguise limb growth
        float legGrow = Mth.clamp((wake - 0.12F) / 0.88F, 0.0F, 1.0F);
        this.disguiseBase.visible = !dying && legGrow < 0.95F;
        this.armLeftUpper.visible = wake > 0.03F;
        this.armRightUpper.visible = wake > 0.03F;
        this.legLeftUpper.visible = wake > 0.10F;
        this.legRightUpper.visible = wake > 0.10F;
        float armScale = 0.35F + 0.65F * sw;
        this.armLeftUpper.yScale = armScale;
        this.armRightUpper.yScale = armScale;
        this.armLeftUpper.xRot += -1.30F * grow;
        this.armRightUpper.xRot += -1.30F * grow;
        this.armLeftUpper.zRot += 0.55F * grow;
        this.armRightUpper.zRot += -0.55F * grow;
        float legScale = Math.max(0.05F, legGrow);
        this.legLeftUpper.yScale = legScale;
        this.legRightUpper.yScale = legScale;

        // ---- idle / walk
        float walk = limbSwingAmount * sw;
        float cos = Mth.cos(limbSwing * 0.9F);
        this.legLeftUpper.xRot = -0.55F * cos * walk;
        this.legRightUpper.xRot = 0.50F * cos * walk;
        this.legLeftLower.xRot = (0.08F + 0.47F * Math.max(0.0F, -cos)) * Math.min(1.0F, walk * 2.0F);
        this.legRightLower.xRot = (0.08F + 0.47F * Math.max(0.0F, cos)) * Math.min(1.0F, walk * 2.0F);
        this.legLeftFoot.xRot = 0.18F * cos * walk;
        this.legRightFoot.xRot = -0.15F * cos * walk;
        this.armLeftUpper.xRot += 0.55F * cos * walk;
        this.armRightUpper.xRot += -0.55F * cos * walk;
        this.armLeftLower.xRot = -0.25F + 0.05F * cos * walk;
        this.armRightLower.xRot = -0.25F - 0.05F * cos * walk;
        this.spine.xRot = 0.12F * walk + Mth.sin(ageInTicks * 0.05F) * 0.02F;
        this.spine.yRot = 0.05F * Mth.sin(limbSwing * 0.9F) * walk;
        this.spine.y = -18.88F + Mth.sin(limbSwing * 1.8F) * 0.5F * walk;
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180.0F) * 0.4F;
        this.head.xRot += headPitch * ((float) Math.PI / 180.0F) * 0.25F;
        this.crown.xRot = -0.06F * cos * walk;
        this.crown.zRot = Mth.sin(ageInTicks * 0.06F) * 0.03F;

        // ---- attack overrides
        if (!dying && entity.attackTicks() > 0) {
            float progress = 1.0F - entity.attackTicks() / (float) CandyTreeMan.ATTACK_TICKS;
            float frame = 1.0F + progress * 30.0F;
            this.root.y = 24.0F - kf(frame, ATTACK_F, ATTACK_ROOT) * 16.0F;
            this.spine.xRot = kf(frame, ATTACK_F, ATTACK_SPINE);
            this.head.xRot = kf(frame, ATTACK_F, ATTACK_HEAD);
            this.crown.xRot = kf(frame, ATTACK_F, ATTACK_CROWN);
            float armX = kf(frame, ATTACK_F, ATTACK_ARM);
            this.armLeftUpper.xRot = armX;
            this.armRightUpper.xRot = armX;
            this.armLeftUpper.zRot = kf(frame, ATTACK_F, ATTACK_ARM_LZ);
            this.armRightUpper.zRot = kf(frame, ATTACK_F, ATTACK_ARM_RZ);
            float armLower = kf(frame, ATTACK_F, ATTACK_ARM_LOWER);
            this.armLeftLower.xRot = armLower;
            this.armRightLower.xRot = armLower;
            this.legLeftUpper.xRot = 0.0F;
            this.legRightUpper.xRot = 0.0F;
            this.legLeftLower.xRot = 0.0F;
            this.legRightLower.xRot = 0.0F;
            this.legLeftFoot.xRot = 0.0F;
            this.legRightFoot.xRot = 0.0F;
            this.armLeftUpper.yScale = 1.0F;
            this.armRightUpper.yScale = 1.0F;
            this.legLeftUpper.yScale = 1.0F;
            this.legRightUpper.yScale = 1.0F;
            this.armLeftUpper.visible = true;
            this.armRightUpper.visible = true;
            this.legLeftUpper.visible = true;
            this.legRightUpper.visible = true;
            this.disguiseBase.visible = false;
        }

        // ---- death / fall overrides
        if (dying) {
            float p = Mth.clamp(entity.deathTicks() / 20.0F, 0.0F, 1.0F);
            float frame = 1.0F + p * 32.0F;
            this.root.xRot = kf(frame, FALL_F, FALL_ROOT);
            this.spine.xRot = kf(frame, FALL_F, FALL_SPINE);
            this.head.xRot = kf(frame, FALL_F, FALL_HEAD);
            this.crown.xRot = kf(frame, FALL_F, FALL_CROWN);
            this.crown.zRot = kf(frame, FALL_F, FALL_CROWN_Z);
            this.armLeftUpper.xRot = kf(frame, FALL_F, FALL_ARM_L);
            this.armRightUpper.xRot = kf(frame, FALL_F, FALL_ARM_R);
            this.armLeftUpper.zRot = kf(frame, FALL_F, FALL_ARM_LZ);
            this.armRightUpper.zRot = kf(frame, FALL_F, FALL_ARM_RZ);
            this.armLeftLower.xRot = kf(frame, FALL_F, FALL_ARM_LOWER);
            this.armRightLower.xRot = kf(frame, FALL_F, FALL_ARM_LOWER);
            this.legLeftUpper.xRot = kf(frame, FALL_F, FALL_LEG_UPPER);
            this.legRightUpper.xRot = kf(frame, FALL_F, FALL_LEG_UPPER);
            this.legLeftLower.xRot = kf(frame, FALL_F, FALL_LEG_LOWER);
            this.legRightLower.xRot = kf(frame, FALL_F, FALL_LEG_LOWER);
            this.armLeftUpper.yScale = 1.0F;
            this.armRightUpper.yScale = 1.0F;
            this.legLeftUpper.yScale = 1.0F;
            this.legRightUpper.yScale = 1.0F;
            this.armLeftUpper.visible = true;
            this.armRightUpper.visible = true;
            this.legLeftUpper.visible = true;
            this.legRightUpper.visible = true;
            this.disguiseBase.visible = false;
        }
    }

    @Override
    public void renderToBuffer(com.mojang.blaze3d.vertex.PoseStack pose,
                               com.mojang.blaze3d.vertex.VertexConsumer consumer, int light, int overlay,
                               int colour) {
        this.root.render(pose, consumer, light, overlay, colour);
    }
}
