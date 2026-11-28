package com.joad.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class CosmeticsScreen extends Screen {
    public CosmeticsScreen() {
        super(Component.literal("§6§lJoad Cosmetics §r- Menú de Auras y Efectos"));
    }

    @Override
    protected void init() {
        super.init();

        int centerX = this.width / 2;
        int startY = 46;
        int btnWidth = 140;
        int btnHeight = 20;
        int gap = 24;

        // Column 1: Auras
        int col1X = centerX - btnWidth - 8;

        AuraType[] auras = {
            AuraType.CELESTIAL,
            AuraType.FLAME,
            AuraType.SOUL_FLAME,
            AuraType.PORTAL,
            AuraType.HEART,
            AuraType.SPARK,
            AuraType.ANGEL_WINGS,
            AuraType.DEMON_WINGS
        };

        for (int i = 0; i < auras.length; i++) {
            AuraType aura = auras[i];
            int y = startY + (i * gap);
            this.addRenderableWidget(Button.builder(Component.literal(aura.getDisplayName()), btn -> {
                AuraManager.setActiveAura(aura);
            }).bounds(col1X, y, btnWidth, btnHeight).build());
        }

        // Column 2: Trails & Actions
        int col2X = centerX + 8;

        TrailType[] trails = {
            TrailType.CELESTIAL,
            TrailType.FLAME,
            TrailType.SOUL_FLAME,
            TrailType.PORTAL,
            TrailType.HEART,
            TrailType.CHERRY
        };

        for (int i = 0; i < trails.length; i++) {
            TrailType trail = trails[i];
            int y = startY + (i * gap);
            this.addRenderableWidget(Button.builder(Component.literal("👣 " + trail.getDisplayName()), btn -> {
                AuraManager.setActiveTrail(trail);
            }).bounds(col2X, y, btnWidth, btnHeight).build());
        }

        // Disable all
        int actionY = startY + (trails.length * gap);
        this.addRenderableWidget(Button.builder(Component.literal("§c❌ Desactivar Todo"), btn -> {
            AuraManager.setActiveAura(AuraType.NONE);
            AuraManager.setActiveTrail(TrailType.NONE);
        }).bounds(col2X, actionY, btnWidth, btnHeight).build());

        // Close button
        this.addRenderableWidget(Button.builder(Component.literal("✔ Cerrar"), btn -> {
            this.onClose();
        }).bounds(centerX - 60, this.height - 26, 120, btnHeight).build());
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderTransparentBackground(guiGraphics);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderTransparentBackground(guiGraphics);
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        int centerX = this.width / 2;

        guiGraphics.drawCenteredString(this.font, this.title, centerX, 10, 0xFFFFFF);
        guiGraphics.drawCenteredString(this.font, Component.literal("§e§l--- AURAS ---"), centerX - 78, 32, 0xFFFFAA);
        guiGraphics.drawCenteredString(this.font, Component.literal("§b§l--- ESTELAS (TRAILS) ---"), centerX + 78, 32, 0xAAFFFF);

        String statusAura = "Aura: §e" + AuraManager.getActiveAura().getDisplayName();
        String statusTrail = "Estela: §b" + AuraManager.getActiveTrail().getDisplayName();
        guiGraphics.drawCenteredString(this.font, Component.literal(statusAura + "   §8|   §r" + statusTrail), centerX, this.height - 40, 0xDDDDDD);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
