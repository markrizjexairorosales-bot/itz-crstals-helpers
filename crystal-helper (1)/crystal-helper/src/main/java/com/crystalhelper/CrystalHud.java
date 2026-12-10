package com.crystalhelper;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.EntityHitResult;

/**
 * Information-only HUD. Nothing here attacks, places or aims for you.
 */
public final class CrystalHud {
    private static final int GREEN = 0xFF55FF55;
    private static final int ORANGE = 0xFFFFAA00;
    private static final int CYAN = 0xFF55FFFF;
    private static final int WHITE = 0xFFFFFFFF;
    private static final int RED = 0xFFFF5555;

    private static long lastHitMs = 0L;

    private CrystalHud() {
    }

    public static void register() {
        HudElementRegistry.attachElementAfter(
                VanillaHudElements.CROSSHAIR,
                Identifier.of(CrystalHelperClient.MOD_ID, "crystal_hud"),
                CrystalHud::render
        );
    }

    /** Called from the interaction mixin when the player attacks an end crystal. */
    public static void onCrystalHit() {
        lastHitMs = System.currentTimeMillis();
        MinecraftClient.getInstance().getSoundManager().play(
                PositionedSoundInstance.master(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 1.6f, 0.7f)
        );
    }

    private static void render(DrawContext ctx, RenderTickCounter tickCounter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        ClientPlayerEntity player = mc.player;
        if (player == null || mc.options.hudHidden) {
            return;
        }

        CrystalConfig cfg = CrystalConfig.get();
        int cx = ctx.getScaledWindowWidth() / 2;
        int cy = ctx.getScaledWindowHeight() / 2;

        // Hit marker: four short green ticks around the crosshair for ~180 ms.
        if (cfg.hitFeedback && System.currentTimeMillis() - lastHitMs < 180L) {
            ctx.fill(cx - 9, cy - 1, cx - 5, cy + 1, GREEN);
            ctx.fill(cx + 5, cy - 1, cx + 9, cy + 1, GREEN);
            ctx.fill(cx - 1, cy - 9, cx + 1, cy - 5, GREEN);
            ctx.fill(cx - 1, cy + 5, cx + 1, cy + 9, GREEN);
        }

        if (!cfg.hud) {
            return;
        }

        // Attack cooldown bar under the crosshair.
        float cooldown = Math.min(1.0f, player.getAttackCooldownProgress(0.0f));
        boolean ready = cooldown >= 1.0f;
        int barW = 30;
        int barX = cx - barW / 2;
        int barY = cy + 12;
        ctx.fill(barX - 1, barY - 1, barX + barW + 1, barY + 3, 0xAA000000);
        ctx.fill(barX, barY, barX + Math.round(barW * cooldown), barY + 2, ready ? GREEN : ORANGE);

        // Crystals left (hotbar + inventory + offhand).
        int crystals = countCrystals(player);
        ctx.drawCenteredTextWithShadow(
                mc.textRenderer,
                Text.literal(crystals + " crystals"),
                cx,
                barY + 6,
                crystals == 0 ? RED : WHITE
        );

        // Label when your crosshair is on an end crystal.
        boolean onCrystal = mc.crosshairTarget instanceof EntityHitResult hit
                && hit.getEntity() instanceof EndCrystalEntity;
        if (onCrystal) {
            ctx.drawCenteredTextWithShadow(mc.textRenderer, Text.literal("CRYSTAL"), cx, cy - 22, CYAN);
        }
    }

    private static int countCrystals(ClientPlayerEntity player) {
        PlayerInventory inv = player.getInventory();
        int total = 0;
        for (int i = 0; i < inv.size(); i++) {
            ItemStack stack = inv.getStack(i);
            if (stack.isOf(Items.END_CRYSTAL)) {
                total += stack.getCount();
            }
        }
        return total;
    }
}
