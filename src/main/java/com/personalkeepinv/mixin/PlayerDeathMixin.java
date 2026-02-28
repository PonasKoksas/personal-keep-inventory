package com.personalkeepinv.mixin;

import com.personalkeepinv.data.KeepInventoryData;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.world.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayerEntity.class)
public class PlayerDeathMixin {

    /**
     * Injected into copyFrom(), which is called on the new player instance
     * right after respawn, receiving the old (dead) player entity.
     *
     * Vanilla already copies inventory when keepInventory gamerule is true.
     * We only act when the gamerule is OFF but the individual player has
     * personal keep inventory enabled.
     */
    @Inject(method = "copyFrom", at = @At("HEAD"))
    private void personalKeepInv_copyFrom(ServerPlayerEntity oldPlayer, boolean alive, CallbackInfo ci) {
        ServerPlayerEntity self = (ServerPlayerEntity) (Object) this;

        // If server-wide keepInventory is already on, vanilla handles it — skip
        boolean serverKI = self.getServerWorld().getGameRules().getBoolean(GameRules.KEEP_INVENTORY);
        if (serverKI) return;

        // Only act if this player opted in
        if (!KeepInventoryData.hasKeepInventory(oldPlayer.getUuid())) return;

        // Restore full inventory from the old (dead) player
        self.getInventory().clone(oldPlayer.getInventory());
        // Restore XP as well — consistent with vanilla keepInventory behaviour
        self.experienceLevel = oldPlayer.experienceLevel;
        self.totalExperience = oldPlayer.totalExperience;
        self.experienceProgress = oldPlayer.experienceProgress;
    }
}
