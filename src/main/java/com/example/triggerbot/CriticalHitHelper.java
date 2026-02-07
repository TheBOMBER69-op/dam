package com.example.triggerbot;

import net.minecraft.entity.player.PlayerEntity;

public final class CriticalHitHelper {
    private CriticalHitHelper() {
    }

    public static boolean canCritical(PlayerEntity player) {
        // Critical-hit conditions: falling, not grounded, not swimming/lava, not riding, not sprinting.
        boolean isFalling = player.getVelocity().y < 0.0;
        return isFalling
            && !player.isOnGround()
            && !player.isTouchingWater()
            && !player.isInLava()
            && !player.hasVehicle()
            && !player.isSprinting();
    }
}
