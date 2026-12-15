package com.myriadbloom.client;

import com.myriadbloom.item.FrostCompassItem;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;

/** 手持霜境罗盘时，在屏幕左上角显示一行提示：目标 / 方位 / 距离。 */
public final class FrostCompassOverlay {
    private static final net.minecraft.resources.ResourceLocation DIAL =
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("myriadbloom",
                    "textures/item/frost_compass_dial.png");

    private static final String[] ZH = {"北", "东北", "东", "东南", "南", "西南", "西", "西北"};
    private static final String[] EN = {"N", "NE", "E", "SE", "S", "SW", "W", "NW"};

    private FrostCompassOverlay() {
    }

    public static void render(GuiGraphics graphics, DeltaTracker delta) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null) {
            return;
        }
        var stack = player.getMainHandItem();
        if (!(stack.getItem() instanceof FrostCompassItem)) {
            return;
        }
        // 离开霜境：罗盘受伟力干扰，左上角文字变成乱码，表盘不再显示目标指针。
        if (!com.myriadbloom.api.MyriadBloomApi.isMyriadBloom(player.level())) {
            var garbled = Component.literal("锟斤拷锟斤拷  ????  ??")
                    .withStyle(net.minecraft.ChatFormatting.OBFUSCATED);
            graphics.drawString(minecraft.font, garbled, 28, 6, 0xFFC080FF, true);
            graphics.blit(DIAL, 6, 2, 0, 0, 18, 18, 18, 18);
            return;
        }
        var data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) {
            return;
        }
        var tag = data.copyTag();
        if (!tag.contains("myriadbloom_compass_pos")) {
            return;
        }
        BlockPos site = BlockPos.of(tag.getLong("myriadbloom_compass_pos"));
        double dx = site.getX() + 0.5D - player.getX();
        double dz = site.getZ() + 0.5D - player.getZ();
        int distance = (int) Math.sqrt(dx * dx + dz * dz);
        double degrees = Math.toDegrees(Math.atan2(dx, -dz));
        int index = (int) Math.round((((degrees % 360) + 360) % 360) / 45.0D) % 8;
        boolean chinese = minecraft.options.languageCode.startsWith("zh");

        String text = Component.translatable("boss.myriadbloom." + FrostCompassItem.target(stack)).getString()
                + "  " + (chinese ? ZH[index] : EN[index]) + "  " + distance
                + (chinese ? " 格" : "m");
        graphics.drawString(minecraft.font, text, 28, 6, 0xFFAEE6FF, true);

        // 小表盘
        int dialX = 6;
        int dialY = 2;
        graphics.blit(DIAL, dialX, dialY, 0, 0, 18, 18, 18, 18);

        // 指针：目标方向 - 玩家朝向
        double bearing = Math.toDegrees(Math.atan2(-dx, dz));
        float relative = (float) (bearing - player.getYRot());
        var pose = graphics.pose();
        pose.pushPose();
        pose.translate(dialX + 9.0F, dialY + 9.0F, 0.0F);
        pose.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(-relative));
        // 指针（朝上）
        graphics.fill(-1, -7, 1, 1, 0xFFFF4040);
        graphics.fill(-1, 1, 1, 6, 0xFF808A96);
        pose.popPose();
    }
}
