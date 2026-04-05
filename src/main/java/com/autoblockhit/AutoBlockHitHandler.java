package com.autoblockhit;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.util.MathHelper;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Mouse;

public class AutoBlockHitHandler {

    private static final Minecraft mc = Minecraft.getMinecraft();

    public static final AutoBlockHitHandler INSTANCE = new AutoBlockHitHandler();

    private static boolean shouldAnimate = false;
    private static long animationStartTime = 0;

    private static long lastRightClickTime = 0;
    private static boolean wasRightDown = false;

    private AutoBlockHitHandler() {}

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        if (mc.theWorld == null || mc.thePlayer == null) return;
        if (!isEnabled()) return;

        EntityPlayerSP player = mc.thePlayer;

        if (player.getHeldItem() == null || !(player.getHeldItem().getItem() instanceof ItemSword)) {
            return;
        }

        boolean rightDown = Mouse.isButtonDown(1);
        long currentTime = System.currentTimeMillis();

        if (rightDown && !wasRightDown) {
            lastRightClickTime = currentTime;
        }
        wasRightDown = rightDown;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onRenderHand(RenderHandEvent event) {
        if (!isEnabled()) return;
        if (mc.theWorld == null || mc.thePlayer == null) return;

        EntityPlayerSP player = mc.thePlayer;
        ItemStack heldItem = player.getHeldItem();

        if (heldItem == null || !(heldItem.getItem() instanceof ItemSword)) {
            shouldAnimate = false;
            return;
        }

        boolean leftDown = Mouse.isButtonDown(0);
        boolean rightDown = Mouse.isButtonDown(1);
        boolean bothHeld = leftDown && rightDown;

        long currentTime = System.currentTimeMillis();
        long persistTime = getAnimationPersistTime();
        boolean recentRightClick = (currentTime - lastRightClickTime) < persistTime;

        if (!(bothHeld || recentRightClick)) {
            shouldAnimate = false;
            return;
        }

        if (!shouldAnimate) {
            shouldAnimate = true;
            animationStartTime = System.currentTimeMillis();
        }

        event.setCanceled(true);

        long swingCycle = getSwingCycleMs();
        long elapsed = currentTime - animationStartTime;
        float cyclePos = (elapsed % swingCycle) / (float) swingCycle;

        float swingProgress = (float)(Math.sin(cyclePos * Math.PI * 2 - Math.PI / 2) * 0.5 + 0.5);

        GlStateManager.pushMatrix();

        float equipProgress = 0.0f;
        GlStateManager.translate(0.56F, -0.52F, -0.71999997F);
        GlStateManager.translate(0.0F, equipProgress * -0.6F, 0.0F);
        GlStateManager.rotate(45.0F, 0.0F, 1.0F, 0.0F);

        float f = MathHelper.sin(swingProgress * swingProgress * (float)Math.PI);
        float f1 = MathHelper.sin(MathHelper.sqrt_float(swingProgress) * (float)Math.PI);
        GlStateManager.rotate(f * -20.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(f1 * -20.0F, 0.0F, 0.0F, 1.0F);
        GlStateManager.rotate(f1 * -80.0F, 1.0F, 0.0F, 0.0F);

        GlStateManager.scale(0.4F, 0.4F, 0.4F);

        GlStateManager.translate(-0.5F, 0.2F, 0.0F);
        GlStateManager.rotate(30.0F, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(-80.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotate(60.0F, 0.0F, 1.0F, 0.0F);

        RenderHelper.enableStandardItemLighting();
        mc.getItemRenderer().renderItem(player, heldItem, ItemCameraTransforms.TransformType.FIRST_PERSON);
        RenderHelper.disableStandardItemLighting();

        GlStateManager.popMatrix();
    }

    public static void onPreRenderItem(float partialTicks) {
    }

    private static boolean isEnabled() {
        try {
            return AutoBlockHitMod.instance != null &&
                   AutoBlockHitMod.instance.getConfig() != null &&
                   AutoBlockHitMod.instance.getConfig().isEnabled() &&
                   AutoBlockHitMod.instance.getConfig().isAutoBlockAnimation();
        } catch (Exception e) {
            return false;
        }
    }

    private static long getSwingCycleMs() {
        try {
            return AutoBlockHitMod.instance.getConfig().getSwingCycleMs();
        } catch (Exception e) {
            return 450;
        }
    }

    private static long getAnimationPersistTime() {
        try {
            return AutoBlockHitMod.instance.getConfig().getAnimationPersistTime();
        } catch (Exception e) {
            return 400;
        }
    }

    public boolean isAnimating() {
        return shouldAnimate;
    }
}
