package com.example.triggerbot;

import net.minecraft.entity.player.PlayerEntity;

public final class CooldownHelper {
    private CooldownHelper() {
    }

    public static boolean canAttack(PlayerEntity player) {
        // Cooldown checking: 1.0 means the weapon has fully cooled down for a valid hit.
        return player.getAttackCooldownProgress(0.0f) >= 1.0f;
    }
}
