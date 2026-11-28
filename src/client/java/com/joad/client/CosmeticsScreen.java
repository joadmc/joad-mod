package com.joad.client;

import com.joad.client.cosmetics.*;
import com.joad.client.economy.CoinManager;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public class CosmeticsScreen extends Screen {
    private CosmeticCategory currentCategory = CosmeticCategory.WINGS;
    private int page = 0;
    private static final int ITEMS_PER_PAGE = 4;
    private String feedbackMessage = "";
    private int feedbackTimer = 0;

    public CosmeticsScreen() {
        super(Component.literal("§6§lJoad Cosmetics §7- Essentials Edition"));
    }

    @Override
    protected void init() {
        super.init();
        this.clearWidgets();

        int centerX = this.width / 2;
        int topY = 24;

        // 1. Boton Reclamar Monedas Gratis Diario (Top Right)
        int claimBtnW = 150;
        int claimBtnH = 20;
        int claimBtnX = this.width - claimBtnW - 12;
        boolean canClaim = CoinManager.canClaimDailyReward();
        String claimText = canClaim ? "§6🎁 Reclamar +500 Diario" : "§7⏳ Diario: " + CoinManager.getDailyCooldownFormatted();

        Button claimBtn = Button.builder(Component.literal(claimText), btn -> {
            if (CoinManager.claimDailyReward()) {
                this.feedbackMessage = "§a¡+500 Monedas gratis reclamadas con éxito!";
                this.feedbackTimer = 60;
                this.init(); // refrescar botones
            }
        }).bounds(claimBtnX, 6, claimBtnW, claimBtnH).build();
        claimBtn.active = canClaim;
        this.addRenderableWidget(claimBtn);

        // 2. Navigation Tabs (Categorias)
        CosmeticCategory[] categories = CosmeticCategory.values();
        int tabCount = categories.length;
        int tabW = Math.min(108, (this.width - 24) / tabCount);
        int tabH = 20;
        int totalTabsW = tabCount * tabW;
        int startTabX = (this.width - totalTabsW) / 2;

        for (int i = 0; i < tabCount; i++) {
            CosmeticCategory cat = categories[i];
            int tabX = startTabX + (i * tabW);
            boolean isSelected = (cat == currentCategory);
            String label = (isSelected ? "§e§l" : "§7") + cat.getDisplayName();

            this.addRenderableWidget(Button.builder(Component.literal(label), btn -> {
                this.currentCategory = cat;
                this.page = 0;
                this.init();
            }).bounds(tabX, topY, tabW - 2, tabH).build());
        }

        // 3. Grid de items de la categoria activa
        List<CosmeticItem> items = CosmeticsRegistry.getCategoryItems(currentCategory);
        int totalItems = items.size();
        int startIndex = page * ITEMS_PER_PAGE;
        int endIndex = Math.min(startIndex + ITEMS_PER_PAGE, totalItems);

        int gridStartY = topY + 28;
        int cardW = Math.min(380, this.width - 32);
        int cardH = 34;
        int cardGap = 38;
        int cardX = centerX - (cardW / 2);

        CosmeticsConfig config = CosmeticsConfig.getInstance();

        for (int i = startIndex; i < endIndex; i++) {
            CosmeticItem item = items.get(i);
            int cardIndex = i - startIndex;
            int cardY = gridStartY + (cardIndex * cardGap);

            boolean isEquipped = config.isEquipped(item.getId());
            boolean isUnlocked = config.isUnlocked(item.getId());

            int btnActionW = 105;
            int btnActionH = 20;
            int btnActionX = cardX + cardW - btnActionW - 6;
            int btnActionY = cardY + 7;

            if (isEquipped) {
                // Boton Desequipar
                this.addRenderableWidget(Button.builder(Component.literal("§c✕ Quitar"), btn -> {
                    config.unequip(item.getCategory());
                    this.feedbackMessage = "§e" + item.getName() + " §7desequipado.";
                    this.feedbackTimer = 50;
                    this.init();
                }).bounds(btnActionX, btnActionY, btnActionW, btnActionH).build());
            } else if (isUnlocked) {
                // Boton Equipar
                this.addRenderableWidget(Button.builder(Component.literal("§a✔ Equipar"), btn -> {
                    config.setEquipped(item.getCategory(), item.getId());
                    this.feedbackMessage = "§a" + item.getName() + " §fequipado.";
                    this.feedbackTimer = 50;
                    this.init();
                }).bounds(btnActionX, btnActionY, btnActionW, btnActionH).build());
            } else {
                // Boton Comprar con Monedas Gratis
                String buyLabel = "§6🪙 " + item.getCoinPrice() + " (Gratis)";
                this.addRenderableWidget(Button.builder(Component.literal(buyLabel), btn -> {
                    if (CoinManager.spendCoins(item.getCoinPrice())) {
                        config.unlock(item.getId());
                        config.setEquipped(item.getCategory(), item.getId());
                        this.feedbackMessage = "§6¡" + item.getName() + " §adesbloqueado y equipado!";
                        this.feedbackTimer = 60;
                        this.init();
                    } else {
                        this.feedbackMessage = "§c¡Monedas insuficientes! Juega para ganar más gratis.";
                        this.feedbackTimer = 60;
                    }
                }).bounds(btnActionX, btnActionY, btnActionW, btnActionH).build());
            }
        }

        // 4. Botones de Paginacion
        int pageY = gridStartY + (ITEMS_PER_PAGE * cardGap) + 4;
        if (totalItems > ITEMS_PER_PAGE) {
            Button prevBtn = Button.builder(Component.literal("◀ Anterior"), btn -> {
                if (page > 0) {
                    page--;
                    this.init();
                }
            }).bounds(centerX - 95, pageY, 90, 20).build();
            prevBtn.active = (page > 0);
            this.addRenderableWidget(prevBtn);

            Button nextBtn = Button.builder(Component.literal("Siguiente ▶"), btn -> {
                if ((page + 1) * ITEMS_PER_PAGE < totalItems) {
                    page++;
                    this.init();
                }
            }).bounds(centerX + 5, pageY, 90, 20).build();
            nextBtn.active = ((page + 1) * ITEMS_PER_PAGE < totalItems);
            this.addRenderableWidget(nextBtn);
        }

        // 5. Boton Quitar Todo y Boton Cerrar (Footer)
        int footerY = this.height - 24;
        this.addRenderableWidget(Button.builder(Component.literal("§c❌ Desactivar Todo"), btn -> {
            config.unequipAll();
            AuraManager.setActiveAura(AuraType.NONE);
            AuraManager.setActiveTrail(TrailType.NONE);
            this.feedbackMessage = "§cTodos los cosméticos han sido desactivados.";
            this.feedbackTimer = 50;
            this.init();
        }).bounds(centerX - 130, footerY, 120, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("✔ Cerrar"), btn -> {
            this.onClose();
        }).bounds(centerX + 10, footerY, 120, 20).build());
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderTransparentBackground(guiGraphics);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderTransparentBackground(guiGraphics);

        int centerX = this.width / 2;

        // Barra superior de Titulo y Monedas
        guiGraphics.fill(0, 0, this.width, 22, 0xAA000000);
        guiGraphics.drawString(this.font, Component.literal("§6§lJOAD COSMETICS §7| §eEssentials Edition"), 10, 7, 0xFFFFFF);

        // Contador de Monedas Gratis (Estilo Essentials)
        String coinStr = "§e🪙 " + CoinManager.getCoins() + " §fMonedas Gratis";
        guiGraphics.drawString(this.font, Component.literal(coinStr), centerX - 40, 7, 0xFFD700);

        // Renderizado de las Cards de Cosméticos
        List<CosmeticItem> items = CosmeticsRegistry.getCategoryItems(currentCategory);
        int startIndex = page * ITEMS_PER_PAGE;
        int endIndex = Math.min(startIndex + ITEMS_PER_PAGE, items.size());

        int gridStartY = 24 + 28;
        int cardW = Math.min(380, this.width - 32);
        int cardH = 34;
        int cardGap = 38;
        int cardX = centerX - (cardW / 2);

        for (int i = startIndex; i < endIndex; i++) {
            CosmeticItem item = items.get(i);
            int cardIndex = i - startIndex;
            int cardY = gridStartY + (cardIndex * cardGap);

            // Fondo translúcido elegante
            guiGraphics.fill(cardX, cardY, cardX + cardW, cardY + cardH, 0xCC111827);

            // Borde coloreado por rareza
            int rarityColor = item.getRarity().getColor() | 0xFF000000;
            guiGraphics.fill(cardX, cardY, cardX + 3, cardY + cardH, rarityColor);

            // Titulo e Icono
            String title = item.getIconEmoji() + " " + item.getRarity().getLabel() + " §r" + item.getName();
            guiGraphics.drawString(this.font, Component.literal(title), cardX + 8, cardY + 5, 0xFFFFFF);

            // Descripcion
            guiGraphics.drawString(this.font, Component.literal("§7" + item.getDescription()), cardX + 8, cardY + 18, 0xAAAAAA);
        }

        // Mensaje de feedback / notificacion flotante
        if (feedbackTimer > 0 && !feedbackMessage.isEmpty()) {
            feedbackTimer--;
            guiGraphics.drawCenteredString(this.font, Component.literal(feedbackMessage), centerX, this.height - 42, 0xFFFFAA);
        } else {
            // Resumen de cosméticos activos
            CosmeticsConfig config = CosmeticsConfig.getInstance();
            String activeWings = getItemName(config.getEquipped(CosmeticCategory.WINGS));
            String activeAcc = getItemName(config.getEquipped(CosmeticCategory.ACCESSORIES));
            String activeSpell = getItemName(config.getEquipped(CosmeticCategory.SPELLS));
            String activeAura = getItemName(config.getEquipped(CosmeticCategory.AURAS));

            String status = "§e🪽 " + activeWings + " §8| §b🎩 " + activeAcc + " §8| §d🔮 " + activeSpell + " §8| §a✨ " + activeAura;
            guiGraphics.drawCenteredString(this.font, Component.literal(status), centerX, this.height - 40, 0xCCCCCC);
        }

        super.render(guiGraphics, mouseX, mouseY, partialTick);
    }

    private String getItemName(String id) {
        if (id == null || id.isEmpty() || id.equals("none")) return "Ninguno";
        CosmeticItem item = CosmeticsRegistry.getItem(id);
        return item != null ? item.getName() : id;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
