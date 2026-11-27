package com.myriadbloom.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;

/**
 * 寒霜之矛 / 未完成的寒霜之矛。
 *
 * <p>矛比剑长：额外增加 1.5 格攻击距离。完成的寒霜之矛命中时有 10% 概率把目标冻住 4 秒。</p>
 */
public class FrostSpearItem extends SwordItem {
    private static final ResourceLocation DAMAGE_ID =
            ResourceLocation.fromNamespaceAndPath("myriadbloom", "spear_damage");
    private static final ResourceLocation SPEED_ID =
            ResourceLocation.fromNamespaceAndPath("myriadbloom", "spear_speed");
    private static final ResourceLocation REACH_ID =
            ResourceLocation.fromNamespaceAndPath("myriadbloom", "spear_reach");
    /** 冻结概率。 */
    private static final float FREEZE_CHANCE = 0.10F;
    private static final int FREEZE_TICKS = 80;

    private final boolean completed;

    public FrostSpearItem(Tier tier, int attackDamage, float attackSpeed, boolean completed,
                          Properties properties) {
        super(tier, properties);
        this.completed = completed;
    }

    public boolean completed() {
        return this.completed;
    }

    /** 矛的属性：伤害、攻速，以及额外的攻击距离。 */
    public static ItemAttributeModifiers spearAttributes(int attackDamage, float attackSpeed) {
        return ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE,
                        new AttributeModifier(DAMAGE_ID, attackDamage, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED,
                        new AttributeModifier(SPEED_ID, attackSpeed, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ENTITY_INTERACTION_RANGE,
                        new AttributeModifier(REACH_ID, 1.5D, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .build();
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable(this.completed
                        ? "item.myriadbloom.frost_spear"
                        : "item.myriadbloom.frost_spear_unfinished")
                .withStyle(this.completed ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.AQUA);
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return this.completed;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip,
                                TooltipFlag flag) {
        tooltip.add(Component.translatable(this.completed
                        ? "item.myriadbloom.frost_spear.desc"
                        : "item.myriadbloom.frost_spear_unfinished.desc")
                .withStyle(ChatFormatting.GRAY));
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (this.completed && attacker.getRandom().nextFloat() < FREEZE_CHANCE) {
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, FREEZE_TICKS, 6,
                    false, true, true));
            target.addEffect(new MobEffectInstance(MobEffects.JUMP, FREEZE_TICKS, 128,
                    false, false, false));
            target.setDeltaMovement(0.0D, 0.0D, 0.0D);
            target.hurtMarked = true;
        }
        return super.hurtEnemy(stack, target, attacker);
    }

    /** 修复材料：霜锭。 */
    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repair) {
        var frostIngot = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(
                ResourceLocation.fromNamespaceAndPath("myriadbloom", "frost_ingot"));
        return repair.is(frostIngot) || super.isValidRepairItem(stack, repair);
    }
}
