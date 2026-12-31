package com.example.trapindicator;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.text.Text;

public class TrapIndicatorHud {
    public static void render(DrawContext context, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || !TrapIndicatorClient.holdingTrap) return;

        int centerX = context.getScaledWindowWidth() / 2;
        int y = context.getScaledWindowHeight() - 70;

        boolean inRange = TrapIndicatorClient.playerInRange;

        int borderColor = inRange ? 0xFF00FF00 : 0xFFFF0000;
        int bgColor = inRange ? 0x8000AA00 : 0x80AA0000;
        String label = inRange ? "В РАДИУСЕ (3b)" : "НИКОГО (3b)";

        context.fill(centerX - 45, y, centerX + 45, y + 22, bgColor);
        context.drawBorder(centerX - 45, y, 90, 22, borderColor);

        context.drawCenteredTextWithShadow(
            client.textRenderer,
            Text.literal(label),
            centerX,
            y + 7,
            borderColor
        );
    }
}
