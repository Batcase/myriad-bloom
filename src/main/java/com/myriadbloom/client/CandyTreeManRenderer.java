package com.myriadbloom.client;

import com.myriadbloom.MyriadBloom;
import com.myriadbloom.world.entity.CandyTreeMan;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/** 糖果树人的渲染器。 */
public class CandyTreeManRenderer extends MobRenderer<CandyTreeMan, CandyTreeManModel> {
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            MyriadBloom.MODID, "textures/entity/candy_tree_man.png");

    public CandyTreeManRenderer(EntityRendererProvider.Context context) {
        super(context, new CandyTreeManModel(context.bakeLayer(FrostClientModEvents.CANDY_TREE_MAN)), 0.6F);
    }

    @Override
    public ResourceLocation getTextureLocation(CandyTreeMan entity) {
        return TEXTURE;
    }
}
