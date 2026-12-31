package com.example.trapindicator;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;

public class TrapIndicatorClient implements ClientModInitializer {
    public static final String MOD_ID = "trapindicator";
    private static final Identifier LAYER_ID = Identifier.of(MOD_ID, "trap_hud");
    public static boolean holdingTrap = false;
    public static boolean playerInRange = false;

    @Override
    public void onInitializeClient() {
        HudLayerRegistrationCallback.EVENT.register(layeredDrawer ->
            layeredDrawer.attachLayerBefore(
                VanillaHudElements.CHAT,
                LAYER_ID,
                TrapIndicatorHud::render
            )
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null) {
                holdingTrap = false;
                playerInRange = false;
                return;
            }

            holdingTrap = isExplosiveTrap(client.player.getMainHandStack())
                || isExplosiveTrap(client.player.getOffHandStack());

            if (!holdingTrap) {
                playerInRange = false;
                return;
            }

            double radius = 3.0;
            playerInRange = false;

            for (PlayerEntity other : client.world.getPlayers()) {
                if (other == client.player) continue;
                if (other.isSpectator()) continue;
                if (other.distanceTo(client.player) <= radius) {
                    playerInRange = true;
                    break;
                }
            }
        });
    }

    private static boolean isExplosiveTrap(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;

        String name = stack.getName().getString().toLowerCase();
        if (name.contains("трапк") || name.contains("trap")) {
            return true;
        }

        String id = net.minecraft.registry.Registries.ITEM.getId(stack.getItem()).getPath();
        if (id.contains("trap") || id.contains("tnt")) {
            return true;
        }

        return stack.isOf(net.minecraft.item.Items.TNT);
    }
}
