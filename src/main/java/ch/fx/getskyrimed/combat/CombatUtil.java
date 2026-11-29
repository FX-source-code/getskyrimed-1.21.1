package ch.fx.getskyrimed.combat;

import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;


public class CombatUtil {

    public static final int TICKS_PER_SECOND = 20;
    public static final double MINIMUM_ATTACK_SPEED = 0.05;

    public static final double MIN_DAMAGE_MULTIPLIER = 0.2;
    public static final double DAMAGE_RANGE = 0.8;

    public static double getAttributeValueWithItem(Player player, ItemStack item, Holder<Attribute> wantedAttribute) {

        double total = player.getAttributeBaseValue(wantedAttribute);

        for (ItemAttributeModifiers.Entry entry :item.getAttributeModifiers().modifiers()) {
            if (entry.attribute().equals(wantedAttribute) && entry.modifier().operation().equals(AttributeModifier.Operation.ADD_VALUE)){
                total += entry.modifier().amount();
            }
        }

        return total;
    }

    public static long getAttackCooldown(Player player, ItemStack item) {
        return Math.max(1, Math.round(TICKS_PER_SECOND / Math.max(MINIMUM_ATTACK_SPEED,getAttributeValueWithItem(player, item, Attributes.ATTACK_SPEED))));
    }

    public static double getDamage(Player player, ItemStack item, double chargeRatio) {
        return getAttributeValueWithItem(player, item, Attributes.ATTACK_DAMAGE) * (MIN_DAMAGE_MULTIPLIER + chargeRatio * chargeRatio * DAMAGE_RANGE);
    }

    public static double getChargeRatio(long currentTick, long lastAttackTick, long attackCooldown) {
        return Math.min(Math.max(0, (double) (currentTick - lastAttackTick) / attackCooldown), 1);
    }
}
