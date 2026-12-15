package com.myriadbloom.client;

import com.myriadbloom.MyriadBloom;
import com.myriadbloom.api.MyriadBloomApi;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

/** Mod-bus client hooks: HUD layer registration. */
@EventBusSubscriber(modid = MyriadBloom.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class FrostClientModEvents {

    /** Custom cube model of 极冰聚合物. */
    public static final net.minecraft.client.model.geom.ModelLayerLocation GLACIAL_CONGLOMERATION =
            new net.minecraft.client.model.geom.ModelLayerLocation(
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                            com.myriadbloom.MyriadBloom.MODID, "glacial_conglomeration"), "main");

    @SubscribeEvent
    public static void registerGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAbove(VanillaGuiLayers.FOOD_LEVEL, MyriadBloomApi.id("warmth"), new WarmthOverlay());
        event.registerAbove(VanillaGuiLayers.HOTBAR, MyriadBloomApi.id("frost_compass"),
                FrostCompassOverlay::render);
        event.registerAbove(VanillaGuiLayers.FOOD_LEVEL, MyriadBloomApi.id("thirst"), new ThirstOverlay());
        event.registerAbove(MyriadBloomApi.id("warmth"), MyriadBloomApi.id("heat"), new HeatOverlay());
        event.registerAbove(VanillaGuiLayers.HOTBAR, MyriadBloomApi.id("congealed_frost"), new CongealedOverlay());
        event.registerAbove(VanillaGuiLayers.HOTBAR, MyriadBloomApi.id("ice_ocean_dread"), new IceOceanOverlay());
    }

    /** Model layer of the lollipops on a candy cow's back. */
    public static final ModelLayerLocation CANDY_COW_LOLLIPOPS = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(MyriadBloom.MODID, "candy_cow_lollipops"), "main");

    /** Model layer of the ten block tall origin ape. */
    /** Model layer of 糖果树人. */
    public static final ModelLayerLocation CANDY_TREE_MAN = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(MyriadBloom.MODID, "candy_tree_man"), "main");

    /** Model layer of 时间维护者. */
    public static final ModelLayerLocation TIME_KEEPER = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(MyriadBloom.MODID, "time_keeper"), "main");

    public static final ModelLayerLocation SEALED_MAIDEN = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(MyriadBloom.MODID, "sealed_maiden"), "main");

    public static final ModelLayerLocation ORIGIN_APE = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(MyriadBloom.MODID, "origin_ape"), "main");

    @SubscribeEvent
    public static void registerDimensionEffects(
            net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent event) {
        event.register(com.myriadbloom.api.MyriadBloomApi.id("burned"), new BurnedSkyEffects());
        event.register(com.myriadbloom.api.MyriadBloomApi.id("time_void"), new TimeVoidSkyEffects());
    }

    @SubscribeEvent
    public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(CANDY_COW_LOLLIPOPS, CandyCowLollipopLayer::createLayer);
        event.registerLayerDefinition(OriginApeTrophyLayer.LAYER, OriginApeTrophyLayer::createBodyLayer);
        event.registerLayerDefinition(SEALED_MAIDEN, SealedMaidenModel::createBodyLayer);
        event.registerLayerDefinition(TIME_KEEPER, TimeKeeperModel::createBodyLayer);
        event.registerLayerDefinition(CANDY_TREE_MAN, CandyTreeManModel::createBodyLayer);
        event.registerLayerDefinition(GlacialTrophyLayer.LAYER, GlacialTrophyLayer::createBodyLayer);
        event.registerLayerDefinition(GLACIAL_CONGLOMERATION, GlacialConglomerationModel::createBodyLayer);
        event.registerLayerDefinition(ORIGIN_APE, OriginApeModel::createBodyLayer);
    }

    private FrostClientModEvents() {
    }

    /** 罗盘指针：与原版指南针一样按角度切换 32 张模型。 */
    @net.neoforged.bus.api.SubscribeEvent
    public static void registerItemProperties(
            net.neoforged.fml.event.lifecycle.FMLClientSetupEvent event) {
        net.minecraft.client.renderer.item.ItemProperties.register(
                com.myriadbloom.BossContent.FROST_COMPASS.get(),
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                        com.myriadbloom.MyriadBloom.MODID, "compass_angle"),
                (stack, level, entity, seed) -> {
                    if (!(entity instanceof net.minecraft.world.entity.player.Player player)) {
                        return 0.0F;
                    }
                    // 出了霜境罗盘失效，指针回到默认角度
                    if (!com.myriadbloom.api.MyriadBloomApi.isMyriadBloom(player.level())) {
                        return 0.0F;
                    }
                    var data = stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
                    if (data == null) {
                        return 0.0F;
                    }
                    var tag = data.copyTag();
                    if (!tag.contains("myriadbloom_compass_pos")) {
                        return 0.0F;
                    }
                    var site = net.minecraft.core.BlockPos.of(tag.getLong("myriadbloom_compass_pos"));
                    double dx = site.getX() + 0.5D - player.getX();
                    double dz = site.getZ() + 0.5D - player.getZ();
                    double angle = Math.atan2(dz, dx);
                    float value = (float) (angle / (Math.PI * 2.0D)) + 0.5F;
                    return net.minecraft.util.Mth.positiveModulo(value, 1.0F);
                });
    }
}
