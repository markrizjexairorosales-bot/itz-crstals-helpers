package com.crystalhelper.mixin;

import com.crystalhelper.CrystalConfig;
import com.crystalhelper.CrystalHud;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Triggers hit feedback when YOU attack an end crystal. It never attacks for you. */
@Mixin(ClientPlayerInteractionManager.class)
public class ClientPlayerInteractionManagerMixin {
    @Inject(method = "attackEntity", at = @At("HEAD"))
    private void crystalhelper$onAttackEntity(PlayerEntity player, Entity target, CallbackInfo ci) {
        if (target instanceof EndCrystalEntity && CrystalConfig.get().hitFeedback) {
            CrystalHud.onCrystalHit();
        }
    }
}
