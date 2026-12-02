package ch.fx.getskyrimed.client;

import ch.fx.getskyrimed.combat.CombatUtil;
import ch.fx.getskyrimed.data.ModAttachments;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

import static ch.fx.getskyrimed.GetSkyrimed.MOD_ID;

@EventBusSubscriber(modid = MOD_ID, value = Dist.CLIENT)
public class CooldownHud {

    private static final ResourceLocation CROSSHAIR_ATTACK_INDICATOR_BACKGROUND_SPRITE = ResourceLocation.withDefaultNamespace("hud/crosshair_attack_indicator_background");
    private static final ResourceLocation CROSSHAIR_ATTACK_INDICATOR_PROGRESS_SPRITE = ResourceLocation.withDefaultNamespace("hud/crosshair_attack_indicator_progress");

    public static final int WIDTH = 16;
    public static final int HEIGHT = 4;
    public static final int HORIZONTAL_OFFSET = 10;
    public static final int VERTICAL_OFFSET = 11;

    @SubscribeEvent
    public static void registerGuiLayers(RegisterGuiLayersEvent event){
        event.registerAbove(VanillaGuiLayers.CROSSHAIR, ResourceLocation.fromNamespaceAndPath(MOD_ID, "left_hand_cooldown"), CooldownHud::drawLeftHandAttackHud);
    }

    public static void drawLeftHandAttackHud(GuiGraphics graphics, DeltaTracker tracker) {
        Minecraft instance = Minecraft.getInstance();
        LocalPlayer player = instance.player;

        if (player == null){
            return;
        }

        long attackCooldown = CombatUtil.getAttackCooldown(player, player.getOffhandItem());

        Long lastAttack = player.getData(ModAttachments.LEFT_HAND_LAST_ATTACK);

        double chargeRatio = CombatUtil.getChargeRatio(player.level().getGameTime(), lastAttack, attackCooldown);

        if (chargeRatio >= 1){
            return;
        }

        final int centreX = graphics.guiWidth() / 2;
        final int centreY = graphics.guiHeight() / 2;


        PoseStack pose = graphics.pose();

        pose.pushPose();

        pose.translate(centreX - HORIZONTAL_OFFSET, centreY + VERTICAL_OFFSET, 0);
        pose.mulPose(Axis.ZP.rotationDegrees(225F));


        graphics.blitSprite(CROSSHAIR_ATTACK_INDICATOR_BACKGROUND_SPRITE, -WIDTH / 2, -HEIGHT / 2, WIDTH, HEIGHT);
        graphics.blitSprite(CROSSHAIR_ATTACK_INDICATOR_PROGRESS_SPRITE, WIDTH, HEIGHT, 0, 0, -WIDTH / 2, -HEIGHT / 2, (int)(chargeRatio * 17), HEIGHT);

        pose.popPose();
    }
}
