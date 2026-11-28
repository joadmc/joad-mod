package com.joad.client;

import com.joad.client.cosmetics.*;
import com.joad.client.economy.CoinManager;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;

import java.util.List;

public class CosmeticsScreen extends Screen {
    private CosmeticCategory currentCategory = CosmeticCategory.WINGS;
    private int page = 0;
    private static final int ITEMS_PER_PAGE = 4;
    private String feedbackMessage = "";
    private int feedbackTimer = 0;

    public CosmeticsScreen() {
        super(Component.literal("§6§lJOAD §f| §eESSENTIALS WARDROBE"));
    }

    @Override
    protected void init() {
        super.init();
        this.clearWidgets();

        int stageW = Math.max(140, Math.min(170, (int) (this.width * 0.28)));
        int catalogX = stageW + 20;
        int catalogW = this.width - catalogX - 12;

        // ------------------ 1. HEADER BUTTONS ------------------
        // Boton 1: Toggle Monedas Infinitas
        boolean isInfinite = CoinManager.isInfinite();
        String infLabel = isInfinite ? "§d⚡ Infinito: §aACTIVADO" : "§7⚡ Infinito: §cOFF";
        Button toggleInfBtn = Button.builder(Component.literal(infLabel), btn -> {
            CoinManager.toggleInfinite();
            this.feedbackMessage = CoinManager.isInfinite()
                ? "§d§l⚡ ¡Modo Monedas Infinitas ACTIVADO! Todo es gratis."
                : "§eModo Monedas Infinitas desactivado.";
            this.feedbackTimer = 60;
            this.init();
        }).bounds(this.width - 390, 5, 125, 20).build();
        this.addRenderableWidget(toggleInfBtn);

        // Boton 2: Añadir +50,000 Monedas Gratis
        Button addCoinsBtn = Button.builder(Component.literal("§e🪙 +50k"), btn -> {
            CoinManager.addCoins(50000, "cheat");
            this.feedbackMessage = "§a¡+50,000 Monedas añadidas a tu saldo!";
            this.feedbackTimer = 50;
            this.init();
        }).bounds(this.width - 260, 5, 75, 20).build();
        this.addRenderableWidget(addCoinsBtn);

        // Boton 3: Reclamar Diario (+500)
        boolean canClaim = CoinManager.canClaimDailyReward();
        String claimText = canClaim ? "§6🎁 +500 Diario" : "§7⏳ " + CoinManager.getDailyCooldownFormatted();
        Button claimBtn = Button.builder(Component.literal(claimText), btn -> {
            if (CoinManager.claimDailyReward()) {
                this.feedbackMessage = "§a¡+500 Monedas gratis reclamadas!";
                this.feedbackTimer = 60;
                this.init();
            }
        }).bounds(this.width - 180, 5, 110, 20).build();
        claimBtn.active = canClaim;
        this.addRenderableWidget(claimBtn);

        // Boton 4: Cerrar (X pequeña en la esquina superior)
        this.addRenderableWidget(Button.builder(Component.literal("§c✕"), btn -> this.onClose())
            .bounds(this.width - 32, 5, 22, 20).build());

        // ------------------ 2. STAGE BUTTON (DESACTIVAR TODO) ------------------
        int stageX = 10;
        int stageY = 34;
        int stageH = this.height - stageY - 14;

        this.addRenderableWidget(Button.builder(Component.literal("§c❌ Desactivar Todo"), btn -> {
            CosmeticsConfig.getInstance().unequipAll();
            AuraManager.setActiveAura(AuraType.NONE);
            AuraManager.setActiveTrail(TrailType.NONE);
            this.feedbackMessage = "§cTodos los cosméticos han sido desactivados.";
            this.feedbackTimer = 50;
            this.init();
        }).bounds(stageX + 8, stageY + stageH - 26, stageW - 16, 20).build());

        // ------------------ 3. CATEGORY TABS (CATALOG) ------------------
        CosmeticCategory[] categories = CosmeticCategory.values();
        int tabCount = categories.length;
        int tabGap = 3;
        int tabW = (catalogW - (tabGap * (tabCount - 1))) / tabCount;
        int tabY = 34;

        for (int i = 0; i < tabCount; i++) {
            CosmeticCategory cat = categories[i];
            int tabX = catalogX + (i * (tabW + tabGap));
            boolean isSelected = (cat == currentCategory);
            String label = (isSelected ? "§6§l" : "§7") + cat.getDisplayName();

            this.addRenderableWidget(Button.builder(Component.literal(label), btn -> {
                this.currentCategory = cat;
                this.page = 0;
                this.init();
            }).bounds(tabX, tabY, tabW, 20).build());
        }

        // ------------------ 4. ITEMS CARDS GRID ------------------
        List<CosmeticItem> items = CosmeticsRegistry.getCategoryItems(currentCategory);
        int totalItems = items.size();
        int startIndex = page * ITEMS_PER_PAGE;
        int endIndex = Math.min(startIndex + ITEMS_PER_PAGE, totalItems);

        int gridStartY = tabY + 26;
        int cardH = 36;
        int cardGap = 40;
        int cardW = catalogW;

        CosmeticsConfig config = CosmeticsConfig.getInstance();

        for (int i = startIndex; i < endIndex; i++) {
            CosmeticItem item = items.get(i);
            int cardIndex = i - startIndex;
            int cardY = gridStartY + (cardIndex * cardGap);

            boolean isEquipped = config.isEquipped(item.getId());
            boolean isUnlocked = config.isUnlocked(item.getId());

            int btnActionW = 105;
            int btnActionH = 20;
            int btnActionX = catalogX + cardW - btnActionW - 8;
            int btnActionY = cardY + 8;

            if (isEquipped) {
                // Desequipar
                this.addRenderableWidget(Button.builder(Component.literal("§c✕ Quitar"), btn -> {
                    config.unequip(item.getCategory());
                    this.feedbackMessage = "§e" + item.getName() + " §7desequipado.";
                    this.feedbackTimer = 50;
                    this.init();
                }).bounds(btnActionX, btnActionY, btnActionW, btnActionH).build());
            } else if (isUnlocked) {
                // Equipar
                this.addRenderableWidget(Button.builder(Component.literal("§a✔ Equipar"), btn -> {
                    config.setEquipped(item.getCategory(), item.getId());
                    this.feedbackMessage = "§a" + item.getName() + " §fequipado.";
                    this.feedbackTimer = 50;
                    this.init();
                }).bounds(btnActionX, btnActionY, btnActionW, btnActionH).build());
            } else {
                // Comprar / Desbloquear
                String buyLabel = isInfinite ? "§d⚡ Gratis" : "§6🪙 " + item.getCoinPrice();
                this.addRenderableWidget(Button.builder(Component.literal(buyLabel), btn -> {
                    if (isInfinite || CoinManager.spendCoins(item.getCoinPrice())) {
                        config.unlock(item.getId());
                        config.setEquipped(item.getCategory(), item.getId());
                        this.feedbackMessage = "§6¡" + item.getName() + " §adesbloqueado y equipado!";
                        this.feedbackTimer = 60;
                        this.init();
                    } else {
                        this.feedbackMessage = "§c¡Monedas insuficientes! Activa el Modo Infinito o juega más.";
                        this.feedbackTimer = 60;
                    }
                }).bounds(btnActionX, btnActionY, btnActionW, btnActionH).build());
            }
        }

        // ------------------ 5. PAGINATION CONTROLS ------------------
        int maxPages = (int) Math.ceil((double) totalItems / ITEMS_PER_PAGE);
        int pageY = gridStartY + (ITEMS_PER_PAGE * cardGap) + 4;

        Button prevBtn = Button.builder(Component.literal("◀ Ant"), btn -> {
            if (page > 0) {
                page--;
                this.init();
            }
        }).bounds(catalogX + (catalogW / 2) - 85, pageY, 55, 20).build();
        prevBtn.active = (page > 0);
        this.addRenderableWidget(prevBtn);

        Button nextBtn = Button.builder(Component.literal("Sig ▶"), btn -> {
            if ((page + 1) < maxPages) {
                page++;
                this.init();
            }
        }).bounds(catalogX + (catalogW / 2) + 30, pageY, 55, 20).build();
        nextBtn.active = ((page + 1) < maxPages);
        this.addRenderableWidget(nextBtn);
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderTransparentBackground(guiGraphics);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderTransparentBackground(guiGraphics);

        int stageW = Math.max(140, Math.min(170, (int) (this.width * 0.28)));
        int stageX = 10;
        int stageY = 34;
        int stageH = this.height - stageY - 14;

        int catalogX = stageW + 20;
        int catalogW = this.width - catalogX - 12;

        // 1. BARRA SUPERIOR (HEADER ESTILO ESSENTIALS MOD)
        guiGraphics.fill(0, 0, this.width, 30, 0xF20F172A);
        guiGraphics.fill(0, 30, this.width, 31, 0xFF334155);

        // Titulo de la marca
        guiGraphics.drawString(this.font, Component.literal("§6§lJOAD §f| §eESSENTIALS WARDROBE"), 12, 11, 0xFFFFFF);

        // Contador de Monedas (Destacado y Claro)
        String coinDisplay = CoinManager.getFormattedCoins();
        guiGraphics.drawString(this.font, Component.literal(coinDisplay), (this.width / 2) - 95, 11, 0xFFD700);

        // 2. PANEL IZQUIERDO: WARDROBE STAGE (PREVIEW 3D DEL JUGADOR)
        guiGraphics.fill(stageX, stageY, stageX + stageW, stageY + stageH, 0xEE111827);
        guiGraphics.renderOutline(stageX, stageY, stageW, stageH, 0xFF374151);

        // Titulo del pedestal
        guiGraphics.drawCenteredString(this.font, Component.literal("§6§lTU PERSONAJE §7(3D)"), stageX + (stageW / 2), stageY + 8, 0xFFFFFF);

        // Pedestal de base
        int pedY = stageY + stageH - 52;
        guiGraphics.fill(stageX + 12, pedY, stageX + stageW - 12, pedY + 2, 0x88F59E0B);

        // Renderizado del Jugador en 3D interactivo
        if (this.minecraft != null && this.minecraft.player != null) {
            int pX1 = stageX + 12;
            int pY1 = stageY + 22;
            int pX2 = stageX + stageW - 12;
            int pY2 = pedY;
            int pScale = Math.max(38, Math.min(56, (pY2 - pY1) / 3));

            try {
                InventoryScreen.renderEntityInInventoryFollowsMouse(
                    guiGraphics,
                    pX1, pY1, pX2, pY2,
                    pScale, 0.06f,
                    (float) mouseX, (float) mouseY,
                    this.minecraft.player
                );
            } catch (Throwable ignored) {
            }

            // Nombre del jugador y rango
            String pName = this.minecraft.player.getName().getString();
            guiGraphics.drawCenteredString(this.font, Component.literal("§e★ §f" + pName), stageX + (stageW / 2), pedY + 6, 0xFFFFFF);
            guiGraphics.drawCenteredString(this.font, Component.literal("§a● Joad VIP"), stageX + (stageW / 2), pedY + 16, 0x22C55E);
        }

        // 3. CATALOGO DE COSMETICOS (PANEL DERECHO)
        List<CosmeticItem> items = CosmeticsRegistry.getCategoryItems(currentCategory);
        int totalItems = items.size();
        int startIndex = page * ITEMS_PER_PAGE;
        int endIndex = Math.min(startIndex + ITEMS_PER_PAGE, totalItems);

        int gridStartY = 34 + 26;
        int cardH = 36;
        int cardGap = 40;
        int cardW = catalogW;

        for (int i = startIndex; i < endIndex; i++) {
            CosmeticItem item = items.get(i);
            int cardIndex = i - startIndex;
            int cardY = gridStartY + (cardIndex * cardGap);

            // Fondo translúcido con efecto hover
            boolean isHovered = (mouseX >= catalogX && mouseX <= catalogX + cardW && mouseY >= cardY && mouseY <= cardY + cardH);
            int bgCol = isHovered ? 0xF01E293B : 0xDD0F172A;
            guiGraphics.fill(catalogX, cardY, catalogX + cardW, cardY + cardH, bgCol);

            // Borde lateral por rareza
            int rarityColor = item.getRarity().getColor() | 0xFF000000;
            guiGraphics.fill(catalogX, cardY, catalogX + 4, cardY + cardH, rarityColor);

            // Titulo + Rarity Badge + Emoji
            String title = item.getIconEmoji() + " " + item.getRarity().getLabel() + " §f§l" + item.getName();
            guiGraphics.drawString(this.font, Component.literal(title), catalogX + 10, cardY + 6, 0xFFFFFF);

            // Descripcion
            guiGraphics.drawString(this.font, Component.literal("§7" + item.getDescription()), catalogX + 10, cardY + 20, 0x94A3B8);
        }

        // 4. PAGINACION LABEL
        int maxPages = Math.max(1, (int) Math.ceil((double) totalItems / ITEMS_PER_PAGE));
        int pageY = gridStartY + (ITEMS_PER_PAGE * cardGap) + 9;
        String pageStr = "§f" + (page + 1) + " / " + maxPages;
        guiGraphics.drawCenteredString(this.font, Component.literal(pageStr), catalogX + (catalogW / 2), pageY, 0xFFFFFF);

        // 5. TOAST NOTIFICACION / STATUS FOOTER
        if (feedbackTimer > 0 && !feedbackMessage.isEmpty()) {
            feedbackTimer--;
            guiGraphics.drawCenteredString(this.font, Component.literal(feedbackMessage), catalogX + (catalogW / 2), this.height - 18, 0xFFF59E0B);
        } else {
            CosmeticsConfig config = CosmeticsConfig.getInstance();
            String activeWings = getItemName(config.getEquipped(CosmeticCategory.WINGS));
            String activeAcc = getItemName(config.getEquipped(CosmeticCategory.ACCESSORIES));
            String activeSpell = getItemName(config.getEquipped(CosmeticCategory.SPELLS));
            String status = "§e🪽 " + activeWings + " §8| §b🎩 " + activeAcc + " §8| §d🔮 " + activeSpell;
            guiGraphics.drawCenteredString(this.font, Component.literal(status), catalogX + (catalogW / 2), this.height - 18, 0x64748B);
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
