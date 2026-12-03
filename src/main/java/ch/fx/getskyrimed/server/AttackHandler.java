package ch.fx.getskyrimed.server;

import ch.fx.getskyrimed.combat.CombatUtil;
import ch.fx.getskyrimed.data.ModAttachments;
import ch.fx.getskyrimed.network.HandActionPayload;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class AttackHandler {

    public static void handAttack(HandActionPayload payload, IPayloadContext context){

        Player player = context.player();

        InteractionHand interactionHand;
        if (payload.rightHand()) {
            interactionHand = InteractionHand.MAIN_HAND;
        } else if (payload.leftHand()) {
            interactionHand = InteractionHand.OFF_HAND;
        } else {
            return;
        }

        ItemStack attackItem = player.getItemInHand(interactionHand);
        Entity entityHit = player.level().getEntity(payload.hitId());
        long currentTick = player.level().getGameTime();

        final long attackCooldown = CombatUtil.getAttackCooldown(player, attackItem);

        player.swing(interactionHand, true);

        double chargeRatio;
        if (payload.rightHand()) {
            chargeRatio = CombatUtil.getChargeRatio(currentTick, player.getData(ModAttachments.RIGHT_HAND_LAST_ATTACK), attackCooldown);
            player.setData(ModAttachments.RIGHT_HAND_LAST_ATTACK, currentTick);
        } else {
            chargeRatio = CombatUtil.getChargeRatio(currentTick, player.getData(ModAttachments.LEFT_HAND_LAST_ATTACK), attackCooldown);
            player.setData(ModAttachments.LEFT_HAND_LAST_ATTACK, currentTick);
        }

        if (entityHit != null && entityHit != player && entityHit.isAlive() && player.canInteractWithEntity(entityHit, 1)) {
            damageEntity(entityHit, player, attackItem, chargeRatio);
        }
    }

    public static void damageEntity(Entity entityHit, Player player, ItemStack item, double chargeRatio){
        if (!(entityHit instanceof LivingEntity living)) {
            return;
        }

        double damage = CombatUtil.getDamage(player, item, chargeRatio);

        living.hurt(player.damageSources().playerAttack(player), (float) damage);
    }
}
