package com.example.triggerbot;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import org.lwjgl.glfw.GLFW;

public class TriggerbotClient implements ClientModInitializer {
    private static final String CATEGORY = "key.categories.triggerbot";

    // Keybind logic: pressing middle mouse toggles the triggerbot on/off.
    private static final KeyBinding TOGGLE_KEY = KeyBindingHelper.registerKeyBinding(
        new KeyBinding(
            "key.triggerbot.toggle",
            InputUtil.Type.MOUSE,
            GLFW.GLFW_MOUSE_BUTTON_MIDDLE,
            CATEGORY
        )
    );

    private static boolean enabled = false;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (TOGGLE_KEY.wasPressed()) {
                enabled = !enabled;
            }

            if (!enabled) {
                return;
            }

            attemptAttack(client);
        });
    }

    private static void attemptAttack(MinecraftClient client) {
        if (client.player == null || client.interactionManager == null) {
            return;
        }

        HitResult crosshairTarget = client.crosshairTarget;
        if (!(crosshairTarget instanceof EntityHitResult entityHitResult)) {
            return;
        }

        Entity target = entityHitResult.getEntity();
        if (!(target instanceof PlayerEntity targetPlayer)) {
            return;
        }

        PlayerEntity player = client.player;
        if (targetPlayer == player || !targetPlayer.isAlive()) {
            return;
        }

        // Cooldown check: only attack when the vanilla attack cooldown is fully charged.
        if (!CooldownHelper.canAttack(player)) {
            return;
        }

        // Critical-hit detection: only attack when the player is in a valid crit state.
        if (!CriticalHitHelper.canCritical(player)) {
            return;
        }

        client.interactionManager.attackEntity(player, targetPlayer);
        player.swingHand(Hand.MAIN_HAND);
    }
}
