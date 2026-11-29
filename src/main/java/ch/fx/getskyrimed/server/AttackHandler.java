package ch.fx.getskyrimed.server;

import ch.fx.getskyrimed.combat.CombatUtil;
import ch.fx.getskyrimed.data.ModAttachments;
import ch.fx.getskyrimed.network.HandActionPayload;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public class AttackHandler {


    public static void leftHandAttack(HandActionPayload payload, IPayloadContext context) {

        Player player = context.player();

        ItemStack offHandItem = player.getItemInHand(InteractionHand.OFF_HAND);
        Entity entityHit = player.level().getEntity(payload.hitId());
        long currentTick = player.level().getGameTime();

        final long attackCooldown = CombatUtil.getAttackCooldown(player, offHandItem);

        player.swing(InteractionHand.OFF_HAND, true);

        double chargeRatio = CombatUtil.getChargeRatio(currentTick, player.getData(ModAttachments.LEFT_HAND_LAST_ATTACK), attackCooldown);

        player.setData(ModAttachments.LEFT_HAND_LAST_ATTACK, currentTick);


        if (entityHit == null) {
            player.sendSystemMessage(Component.literal("Miss"));

        } else if (entityHit == player || !entityHit.isAlive()) {
            return;

        } else if (player.canInteractWithEntity(entityHit, 1)) {
            player.sendSystemMessage(Component.literal("An Entity was hit : " + entityHit.getName().getString()));
            damageEntity(entityHit, player, offHandItem, chargeRatio);

        } else {
            player.sendSystemMessage(Component.literal("How the heck"));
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
