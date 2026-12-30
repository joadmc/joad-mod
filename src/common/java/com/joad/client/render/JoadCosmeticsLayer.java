package com.joad.client.render;

import com.joad.cosmetics.CosmeticCategory;
import com.joad.cosmetics.CosmeticItem;
import com.joad.client.cosmetics.CosmeticsConfig;
import com.joad.cosmetics.CosmeticsRegistry;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import com.joad.client.compat.Sink;
//? >=1.21.9
import net.minecraft.client.renderer.SubmitNodeCollector;
//? else
import net.minecraft.client.renderer.MultiBufferSource;
//? end
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
//? >=1.20.5
import net.minecraft.core.component.DataComponents;
//? end
import net.minecraft.util.Mth;

/** Dibuja alas, accesorios y auras como modelos 3D reales (sin partículas). */
//? >=1.21.2
public class JoadCosmeticsLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
//? else
public class JoadCosmeticsLayer extends RenderLayer<net.minecraft.client.player.AbstractClientPlayer, PlayerModel<net.minecraft.client.player.AbstractClientPlayer>> {
//? end
    private static final Identifier WHITE = tex("aura/white");
    private static final Identifier HALO = tex("aura/halo");
    private static final Identifier AURORA = tex("aura/aurora");
    private static final Identifier RUNE = tex("aura/rune_circle");
    private static final Identifier STAR = tex("aura/star");
    private static final Identifier HEART = tex("aura/heart");
    private static boolean renderErrorLogged;
    private static final float WING_SIZE = 18.0F; // tamaño de cada ala en píxeles del modelo

    //? >=1.21.2
    public JoadCosmeticsLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
    //? else
    public JoadCosmeticsLayer(RenderLayerParent<net.minecraft.client.player.AbstractClientPlayer, PlayerModel<net.minecraft.client.player.AbstractClientPlayer>> parent) {
    //? end
        super(parent);
    }

    private static Identifier tex(String path) {
        return Identifier.fromNamespaceAndPath("joad", "textures/cosmetics/" + path + ".png");
    }

    //? >=1.21.9
    @Override
    public void submit(PoseStack ps, SubmitNodeCollector out, int light, AvatarRenderState s, float yRot, float xRot) {
    //? elif >=1.21.2
    @Override
    public void render(PoseStack ps, MultiBufferSource out, int light, AvatarRenderState s, float yRot, float xRot) {
    //? else
    @Override
    public void render(PoseStack ps, MultiBufferSource out, int light, net.minecraft.client.player.AbstractClientPlayer joadPlayer,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        AvatarRenderState s = AvatarRenderState.of(joadPlayer, ageInTicks, limbSwingAmount);
    //? end
        Sink c = new Sink(out);
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || s.isInvisible || s.isSpectator) return;
        final java.util.function.Function<CosmeticCategory, String> lookAll = com.joad.client.net.RemoteCosmetics.lookup(s.id);
        if (lookAll == null) return;
        try {
            final Inertia.State in = Inertia.update(s.id, s.bodyRot, s.y);
            Models.Ctx ctx = new Models.Ctx(s.ageInTicks, Mth.clamp(s.walkAnimationSpeed, 0.0F, 1.0F), s.isFallFlying,
                s.isFallFlying ? 0.0F : EquipPulse.jump(in.vy), 0.0F);

            // v3.6: reglas de ranuras (la armadura de verdad tapa el cosmético de esa ranura)
            final CosmeticsConfig cfg = CosmeticsConfig.getInstance();
            final boolean armorRule = cfg.isArmorHidesCosmetics();
            final boolean aHead = !s.headEquipment.isEmpty(), aChest = !s.chestEquipment.isEmpty() && !isGlider(s);
            final boolean aLegs = !s.legsEquipment.isEmpty(), aFeet = !s.feetEquipment.isEmpty();
            final java.util.function.Function<CosmeticCategory, String> look =
                cat -> SlotRules.visible(cat, armorRule, aHead, aChest, aLegs, aFeet) ? lookAll.apply(cat) : null;
            // v3.6: variantes de color (solo en tu personaje; los demás ven el color original)
            final boolean self = s.id == mc.player.getId();
            // v3.6: estados del jugador que cambian las animaciones
            final boolean crouch = s.isCrouching;
            final float crouchK = smooth(s.id, crouch ? 1.0F : 0.0F);
            final boolean airborne = !s.isFallFlying && Math.abs(in.vy) > 1.5F;

            c.variant = 0;
            renderArmor(ps, c, light, ctx, look, self, cfg);

            CosmeticItem pet = CosmeticsRegistry.getItem(look.apply(CosmeticCategory.PETS));
            if (pet != null) {
                c.variant = self ? cfg.getVariant(pet.getId()) : 0;
                final Models.Ctx petCtx = withEquip(ctx, s.id, "pet", pet.getId());
                float t = ctx.t();
                ps.pushPose();
                try {
                    ps.scale(1.0F / 16.0F, 1.0F / 16.0F, 1.0F / 16.0F);
                    // inercia: se queda atrás al girar y flota hacia arriba al caer (y hacia abajo al saltar)
                    ps.mulPose(Axis.YP.rotationDegrees(in.turnLag * 0.9F));
                    float lift = Mth.clamp(in.vy * 0.45F, -4.0F, 4.0F);
                    ps.translate(-15.0F, -3.0F + Mth.sin(t * 0.08F) * 1.2F + lift, 1.0F);
                    ps.mulPose(Axis.XP.rotationDegrees(Mth.clamp(in.vy * 2.5F, -15.0F, 15.0F)));
                    ps.mulPose(Axis.YP.rotationDegrees(Mth.sin(t * 0.03F) * 20.0F));
                    if (DivineModels.has(pet.getId())) {
                        // mascotas divinas y exclusivas de Blockbench (DivineModels ya escala a 1/16)
                        ps.scale(16.0F, 16.0F, 16.0F);
                        DivineModels.submit(pet.getId(), ps, c, light, petCtx, null);
                    } else {
                        Models.Part petPart = CosmeticModels.pet(pet.getId());
                        if (petPart != null) submitBoth(ps, c, light, petCtx, petPart);
                    }
                } finally {
                    ps.popPose();
                }
            }

            CosmeticItem cape = CosmeticsRegistry.getItem(look.apply(CosmeticCategory.CAPES));
            //? >=1.21.2
            boolean glider = s.chestEquipment.has(DataComponents.GLIDER);
            //? else
            boolean glider = s.chestEquipment.is(net.minecraft.world.item.Items.ELYTRA);
            //? end
            if (cape != null) {
                c.variant = self ? cfg.getVariant(cape.getId()) : 0;
                ps.pushPose();
                try {
                    getParentModel().body.translateAndRotate(ps);
                    ps.scale(1.0F / 16.0F, 1.0F / 16.0F, 1.0F / 16.0F);
                    ps.translate(0.0F, 0.0F, 3.8F);
                    if (!s.isFallFlying) {
                        // v3.6: al correr la capa se levanta más con el viento
                        float run = Mth.clamp((ctx.move() - 0.6F) / 0.4F, 0.0F, 1.0F);
                        if (run > 0.0F) ps.mulPose(Axis.XP.rotationDegrees(run * (14.0F + Mth.sin(ctx.t() * 0.5F) * 3.0F)));
                        // inercia: al caer la capa se levanta, al saltar cae pegada; al girar se balancea hacia el lado contrario
                        ps.mulPose(Axis.XP.rotationDegrees(Mth.clamp(-in.vy * 3.5F, -6.0F, 35.0F)));
                        ps.mulPose(Axis.ZP.rotationDegrees(Mth.clamp(in.turnLag * 0.35F, -9.0F, 9.0F)));
                    }
                    final String capeId = cape.getId();
                    final Models.Ctx capeCtx = withEquip(ctx, s.id, "cape", capeId);
                    if (DivineCapes.has(capeId)) DivineCapes.submit(capeId, ps, c, light, capeCtx); // capas divinas/exclusivas de Blockbench
                    else submitBoth(ps, c, light, capeCtx, (m, vc, glow, l, x) -> Models.cape(capeId, m, vc, glow, l, x));
                } finally {
                    ps.popPose();
                }
            }

            CosmeticItem wings = CosmeticsRegistry.getItem(look.apply(CosmeticCategory.WINGS));
            boolean chestArmor = CosmeticsRegistry.getItem(look.apply(CosmeticCategory.CHESTPLATES)) != null;
            final float wingZ = BackRenderPolicy.wingDepth(cape != null, chestArmor);
            if (wings != null && BackRenderPolicy.drawCosmeticWings(cape != null, glider)) {
                c.variant = self ? cfg.getVariant(wings.getId()) : 0;
                // v3.6: al saltar o caer las alas se abren y aletean como en vuelo; agachado se pliegan
                final Models.Ctx wctx0 = airborne ? new Models.Ctx(ctx.t(), ctx.move(), true, ctx.jump(), ctx.equip()) : ctx;
                final Models.Ctx wctx = crouchK > 0.01F ? new Models.Ctx(wctx0.t(), wctx0.move() * (1.0F - crouchK), wctx0.air(), wctx0.jump(), wctx0.equip()) : wctx0;
                final float fold = 1.0F - 0.18F * crouchK;
                CosmeticModels.Back back = CosmeticModels.wings(wings.getId());
                if (DivineWings.has(wings.getId())) {
                    // alas divinas y exclusivas hechas en Blockbench (.bbmodel con huesos animados y brillo)
                    ps.pushPose();
                    try {
                        getParentModel().body.translateAndRotate(ps);
                        ps.scale(1.0F / 16.0F, 1.0F / 16.0F, 1.0F / 16.0F);
                        ps.translate(0.0F, 3.0F, wingZ);
                        if (fold != 1.0F) ps.scale(fold, fold, 1.0F);
                        DivineWings.submit(wings.getId(), ps, c, light, withEquip(wctx, s.id, "wings", wings.getId()));
                    } finally {
                        ps.popPose();
                    }
                } else if (back != null) {
                    ps.pushPose();
                    try {
                        getParentModel().body.translateAndRotate(ps);
                        ps.scale(1.0F / 16.0F, 1.0F / 16.0F, 1.0F / 16.0F);
                        ps.translate(0.0F, back.y(), wingZ);
                        if (back.scale() != 1.0F) ps.scale(back.scale(), back.scale(), back.scale());
                        if (fold != 1.0F) ps.scale(fold, fold, 1.0F);
                        submitBoth(ps, c, light, withEquip(wctx, s.id, "wings", wings.getId()), back.part());
                    } finally {
                        ps.popPose();
                    }
                } else {
                    renderWings(ps, c, light, s, wings.getIcon(), wingZ + 0.2F, airborne, crouchK);
                }
            }

            CosmeticItem hat = CosmeticsRegistry.getItem(look.apply(CosmeticCategory.HATS));
            if (hat != null) c.variant = self ? cfg.getVariant(hat.getId()) : 0;
            if (hat != null) renderHeadPiece(ps, c, light, withEquip(ctx, s.id, "hat", hat.getId()), hat.getId());

            CosmeticItem acc = CosmeticsRegistry.getItem(look.apply(CosmeticCategory.ACCESSORIES));
            if (acc != null) c.variant = self ? cfg.getVariant(acc.getId()) : 0;
            if (acc != null) renderHeadPiece(ps, c, light, withEquip(ctx, s.id, "acc", acc.getId()), acc.getId());

            CosmeticItem spell = CosmeticsRegistry.getItem(look.apply(CosmeticCategory.SPELLS));
            if (spell != null) c.variant = self ? cfg.getVariant(spell.getId()) : 0;
            if (spell != null) renderSpell(ps, c, light, withEquip(ctx, s.id, "spell", spell.getId()), spell.getId());

            CosmeticItem aura = CosmeticsRegistry.getItem(look.apply(CosmeticCategory.AURAS));
            // v3.6: agachado el aura se encoge y se pega al suelo, más tranquila
            final float auraK = 1.0F - 0.3F * crouchK;
            if (aura != null) {
                c.variant = self ? cfg.getVariant(aura.getId()) : 0;
                ps.pushPose();
                if (auraK != 1.0F) {
                    ps.translate(0.0F, 1.5F, 0.0F);
                    ps.scale(auraK, auraK, auraK);
                    ps.translate(0.0F, -1.5F, 0.0F);
                }
            }
            if (aura != null && DivineModels.has(aura.getId())) {
                DivineModels.submit(aura.getId(), ps, c, light, withEquip(ctx, s.id, "aura", aura.getId()), null);
            } else if (aura != null) {
                Models.Part auraPart = CosmeticModels.aura(aura.getId());
                if (auraPart != null) {
                    ps.pushPose();
                    try {
                        ps.scale(1.0F / 16.0F, 1.0F / 16.0F, 1.0F / 16.0F);
                        submitBoth(ps, c, light, withEquip(ctx, s.id, "aura", aura.getId()), auraPart);
                    } finally {
                        ps.popPose();
                    }
                } else renderAura(ps, c, s, aura.getId());
            }
            if (aura != null) ps.popPose();
            c.variant = 0;
        } catch (Throwable t) {
            c.variant = 0;
            if (!renderErrorLogged) { // una sola vez, para no llenar el log cada fotograma
                renderErrorLogged = true;
                com.joad.JoadMod.LOGGER.error("Joad: error al dibujar cosméticos", t);
            }
        }
    }

    //? >=1.21.2
    private static boolean isGlider(AvatarRenderState s) { return s.chestEquipment.has(DataComponents.GLIDER); }
    //? else
    private static boolean isGlider(AvatarRenderState s) { return s.chestEquipment.is(net.minecraft.world.item.Items.ELYTRA); }
    //? end

    /** v3.6: valor suavizado por jugador (0..1) para que agacharse no dé saltos bruscos. */
    private static final java.util.Map<Integer, float[]> SMOOTH = new java.util.HashMap<>();

    private static float smooth(int id, float target) {
        if (SMOOTH.size() > 256) SMOOTH.clear();
        float[] v = SMOOTH.computeIfAbsent(id, k -> new float[]{target});
        v[0] += (target - v[0]) * 0.2F;
        if (Math.abs(v[0] - target) < 0.005F) v[0] = target;
        return v[0];
    }

    private void renderHeadPiece(PoseStack ps, Sink c, int light, Models.Ctx ctx, String id) {
        if (DivineModels.has(id)) {
            DivineModels.submit(id, ps, c, light, ctx, this::part);
            return;
        }
        {
            CosmeticItem acc = CosmeticsRegistry.getItem(id);
            if (acc != null && TexturedHats.has(acc.getId())) {
                ps.pushPose();
                try {
                    getParentModel().head.translateAndRotate(ps);
                    TexturedHats.submit(acc.getId(), ps, c, light);
                } finally {
                    ps.popPose();
                }
            } else if (acc != null) {
                Models.Part headPart = CosmeticModels.head(acc.getId());
                if (headPart != null) {
                    ps.pushPose();
                    try {
                        getParentModel().head.translateAndRotate(ps);
                        ps.scale(1.0F / 16.0F, 1.0F / 16.0F, 1.0F / 16.0F);
                        submitBoth(ps, c, light, ctx, headPart);
                    } finally {
                        ps.popPose();
                    }
                } else {
                    renderAccessory(ps, c, light, acc.getId());
                }
            }

        }
    }

    // ========================================================= modelos 3D nuevos
    /** Copia del contexto con el impulso de "recién equipado" de esa ranura. */
    private static Models.Ctx withEquip(Models.Ctx base, int entityId, String slot, String id) {
        return new Models.Ctx(base.t(), base.move(), base.air(), base.jump(), EquipPulse.get(entityId, slot, id));
    }

    private static void submitBoth(PoseStack ps, Sink c, int light, Models.Ctx ctx, Models.Part part) {
        c.submitCustomGeometry(ps, RenderTypes.entityCutoutNoCull(WHITE),
            (p, vc) -> part.draw(Models.local(p), vc, false, light, ctx));
        c.submitCustomGeometry(ps, RenderTypes.entityTranslucentEmissive(WHITE),
            (p, vc) -> part.draw(Models.local(p), vc, true, Geo.FULL_BRIGHT, ctx));
    }

    private void renderArmor(PoseStack ps, Sink c, int light, Models.Ctx ctx, java.util.function.Function<CosmeticCategory, String> look,
                             boolean self, CosmeticsConfig cfg) {
        PlayerModel model = getParentModel();
        CosmeticCategory[] cats = {CosmeticCategory.HELMETS, CosmeticCategory.CHESTPLATES, CosmeticCategory.ARM_ARMOR, CosmeticCategory.LEG_ARMOR};
        ModelPart[][] parts = {{model.head}, {model.body}, {model.rightArm, model.leftArm}, {model.rightLeg, model.leftLeg}};
        for (int i = 0; i < cats.length; i++) {
            CosmeticItem it = CosmeticsRegistry.getItem(look.apply(cats[i]));
            if (it == null) continue;
            c.variant = self ? cfg.getVariant(it.getId()) : 0;
            if (DivineModels.has(it.getId())) {
                DivineModels.submit(it.getId(), ps, c, light, ctx, this::part);
                continue;
            }
            final ArmorData.E[] es = ArmorData.get(it.getId());
            if (es == null) continue;
            for (int k = 0; k < parts[i].length; k++) {
                final boolean mirror = k == 1;
                ps.pushPose();
                try {
                    parts[i][k].translateAndRotate(ps);
                    ps.scale(1.0F / 16.0F, 1.0F / 16.0F, 1.0F / 16.0F);
                    if (mirror) ps.scale(-1.0F, 1.0F, 1.0F);
                    submitBoth(ps, c, light, ctx, (m, vc, glow, l, x) -> ArmorData.draw(es, m, vc, glow, l, x.t()));
                } finally {
                    ps.popPose();
                }
            }
        }
    }

    private void renderSpell(PoseStack ps, Sink c, int light, Models.Ctx ctx, String id) {
        if (Models.isHandSpell(id)) {
            PlayerModel model = getParentModel();
            ModelPart[] arms = {model.rightArm, model.leftArm};
            for (int i = 0; i < 2; i++) {
                final int side = i == 0 ? -1 : 1;
                ps.pushPose();
                try {
                    arms[i].translateAndRotate(ps);
                    ps.scale(1.0F / 16.0F, 1.0F / 16.0F, 1.0F / 16.0F);
                    submitBoth(ps, c, light, ctx, (m, vc, glow, l, x) -> Models.handSpell(id, m, vc, glow, l, x, side));
                } finally {
                    ps.popPose();
                }
            }
        }
        if (DivineModels.has(id)) {
            DivineModels.submit(id, ps, c, light, ctx, null);
            return;
        }
        ps.pushPose();
        try {
            ps.scale(1.0F / 16.0F, 1.0F / 16.0F, 1.0F / 16.0F);
            submitBoth(ps, c, light, ctx, (m, vc, glow, l, x) -> Models.spell(id, m, vc, glow, l, x));
        } finally {
            ps.popPose();
        }
    }

    /** Parte del jugador para cada grupo raíz pegado al cuerpo de un modelo divino. */
    private ModelPart part(String anchor) {
        PlayerModel m = getParentModel();
        return switch (anchor) {
            case "head" -> m.head;
            case "body" -> m.body;
            case "right_arm" -> m.rightArm;
            case "left_arm" -> m.leftArm;
            case "right_leg" -> m.rightLeg;
            case "left_leg" -> m.leftLeg;
            default -> null;
        };
    }

    // ===================================================================== ALAS
    private void renderWings(PoseStack ps, Sink c, int light, AvatarRenderState s, Identifier texture, float depth,
                             boolean airborne, float crouchK) {
        boolean[][] mask = WingMask.get(texture);
        float t = s.ageInTicks;
        float move = Mth.clamp(s.walkAnimationSpeed, 0.0F, 1.0F) * (1.0F - crouchK);
        boolean air = s.isFallFlying || airborne;
        float speed = air ? 0.55F : 0.12F + move * 0.25F;
        float amp = air ? 30.0F : 10.0F + move * 14.0F;
        float open = air ? 10.0F : 20.0F + move * 12.0F;
        float angle = open + Mth.sin(t * speed) * amp;

        ps.pushPose();
        try {
            getParentModel().body.translateAndRotate(ps);
            ps.scale(1.0F / 16.0F, 1.0F / 16.0F, 1.0F / 16.0F);
            ps.translate(0.0F, 3.0F, depth);
            for (int side = -1; side <= 1; side += 2) {
                final int sd = side;
                ps.pushPose();
                try {
                    ps.translate(sd * 0.5F, 0.0F, 0.0F);
                    ps.mulPose(Axis.YP.rotationDegrees(-sd * angle));
                    ps.mulPose(Axis.ZP.rotationDegrees(-sd * 8.0F));
                    c.submitCustomGeometry(ps, RenderTypes.entityCutoutNoCull(texture),
                        (pose, vc) -> drawWing(vc, pose, light, sd, mask));
                } finally {
                    ps.popPose();
                }
            }
        } finally {
            ps.popPose();
        }
    }

    private static void drawWing(VertexConsumer vc, PoseStack.Pose p, int light, int side, boolean[][] mask) {
        final int n = WingMask.SIZE;
        final float px = WING_SIZE / n;
        final float th = 0.45F;           // medio grosor
        final float yOff = -15.0F * px;   // punto de anclaje en la espalda
        float x0 = 0.0F, x1 = side * WING_SIZE;
        float y0 = yOff, y1 = yOff + WING_SIZE;
        int col = -1;
        // Caras planas delantera y trasera
        Geo.quad(vc, p, x0, y0, -th, x0, y1, -th, x1, y1, -th, x1, y0, -th, 0, 0, 1, 1, col, light, 0, 0, -1);
        Geo.quad(vc, p, x0, y0, th, x0, y1, th, x1, y1, th, x1, y0, th, 0, 0, 1, 1, col, light, 0, 0, 1);
        if (mask == null) return;
        // Bordes extruidos por píxel (look voxel)
        for (int j = 0; j < n; j++) {
            for (int i = 0; i < n; i++) {
                if (!mask[j][i]) continue;
                float u = (i + 0.5F) / n, v = (j + 0.5F) / n;
                float xa = side * i * px, xb = side * (i + 1) * px;
                float ya = yOff + j * px, yb = yOff + (j + 1) * px;
                if (i == 0 || !mask[j][i - 1])
                    Geo.quad(vc, p, xa, ya, -th, xa, yb, -th, xa, yb, th, xa, ya, th, u, v, u, v, col, light, -side, 0, 0);
                if (i == n - 1 || !mask[j][i + 1])
                    Geo.quad(vc, p, xb, ya, -th, xb, yb, -th, xb, yb, th, xb, ya, th, u, v, u, v, col, light, side, 0, 0);
                if (j == 0 || !mask[j - 1][i])
                    Geo.quad(vc, p, xa, ya, -th, xb, ya, -th, xb, ya, th, xa, ya, th, u, v, u, v, col, light, 0, -1, 0);
                if (j == n - 1 || !mask[j + 1][i])
                    Geo.quad(vc, p, xa, yb, -th, xb, yb, -th, xb, yb, th, xa, yb, th, u, v, u, v, col, light, 0, 1, 0);
            }
        }
    }

    // ================================================================ ACCESORIOS
    private void renderAccessory(PoseStack ps, Sink c, int light, String id) {
        ps.pushPose();
        try {
            getParentModel().head.translateAndRotate(ps);
            ps.scale(1.0F / 16.0F, 1.0F / 16.0F, 1.0F / 16.0F);
            c.submitCustomGeometry(ps, RenderTypes.entityCutoutNoCull(WHITE), (p, vc) -> drawAccessory(vc, p, light, id));
        } finally {
            ps.popPose();
        }
    }

    private static void drawAccessory(VertexConsumer vc, PoseStack.Pose p, int l, String id) {
        switch (id) {
            case "acc_cat_headset" -> {
                int white = 0xFFF4F4FA, pink = 0xFFFF8CC8, dark = 0xFF2A2A2E, gray = 0xFF9A9AA6;
                Geo.box(vc, p, -4.6F, -8.9F, -0.8F, 4.6F, -8.0F, 0.8F, white, l);
                Geo.boxMirror(vc, p, 4.0F, -8.9F, -0.8F, 4.8F, -4.0F, 0.8F, white, l);
                Geo.boxMirror(vc, p, 4.0F, -5.0F, -2.2F, 5.6F, -1.0F, 2.2F, pink, l);
                Geo.boxMirror(vc, p, 5.6F, -4.2F, -1.4F, 5.9F, -1.8F, 1.4F, white, l);
                // orejas de gato
                Geo.boxMirror(vc, p, 1.6F, -10.2F, -0.6F, 4.4F, -8.9F, 0.6F, pink, l);
                Geo.boxMirror(vc, p, 2.1F, -11.3F, -0.6F, 4.0F, -10.2F, 0.6F, pink, l);
                Geo.boxMirror(vc, p, 2.7F, -12.2F, -0.6F, 3.6F, -11.3F, 0.6F, pink, l);
                Geo.boxMirror(vc, p, 2.3F, -10.6F, -0.75F, 3.7F, -9.0F, -0.6F, white, l);
                // micrófono
                Geo.box(vc, p, -5.3F, -2.0F, -5.8F, -4.7F, -1.4F, -1.8F, gray, l);
                Geo.box(vc, p, -5.5F, -2.3F, -6.8F, -4.5F, -1.1F, -5.8F, dark, l);
            }
            case "acc_crown" -> {
                int gold = 0xFFFFC832, deep = 0xFFD9A11A;
                Geo.box(vc, p, -4.6F, -10.0F, -4.6F, 4.6F, -8.0F, -4.1F, gold, l);
                Geo.box(vc, p, -4.6F, -10.0F, 4.1F, 4.6F, -8.0F, 4.6F, gold, l);
                Geo.boxMirror(vc, p, 4.1F, -10.0F, -4.6F, 4.6F, -8.0F, 4.6F, gold, l);
                for (float k = -3.5F; k <= 3.6F; k += 3.5F) {
                    Geo.box(vc, p, k - 0.6F, -11.6F, -4.6F, k + 0.6F, -10.0F, -4.1F, deep, l);
                    Geo.box(vc, p, k - 0.6F, -11.6F, 4.1F, k + 0.6F, -10.0F, 4.6F, deep, l);
                    Geo.boxMirror(vc, p, 4.1F, -11.6F, k - 0.6F, 4.6F, -10.0F, k + 0.6F, deep, l);
                }
                Geo.box(vc, p, -0.6F, -9.6F, -4.8F, 0.6F, -8.4F, -4.5F, 0xFF3070FF, l);
                Geo.box(vc, p, -3.1F, -9.6F, -4.8F, -1.9F, -8.4F, -4.5F, 0xFFE0203C, l);
                Geo.box(vc, p, 1.9F, -9.6F, -4.8F, 3.1F, -8.4F, -4.5F, 0xFF20C060, l);
            }
            case "acc_top_hat" -> {
                int black = 0xFF1E1E24, red = 0xFFC81E32;
                Geo.box(vc, p, -6.0F, -8.6F, -6.0F, 6.0F, -8.0F, 6.0F, black, l);
                Geo.box(vc, p, -3.6F, -15.0F, -3.6F, 3.6F, -8.6F, 3.6F, black, l);
                Geo.box(vc, p, -3.7F, -10.2F, -3.7F, 3.7F, -9.0F, 3.7F, red, l);
            }
            case "acc_demon_horns" -> {
                int a = 0xFF961419, b = 0xFF6E0E12, tip = 0xFF2A0405;
                Geo.boxMirror(vc, p, 2.0F, -9.6F, -1.0F, 4.0F, -8.0F, 1.0F, a, l);
                Geo.boxMirror(vc, p, 3.0F, -11.0F, -0.8F, 4.7F, -9.6F, 0.8F, a, l);
                Geo.boxMirror(vc, p, 4.0F, -12.4F, -0.6F, 5.3F, -11.0F, 0.6F, b, l);
                Geo.boxMirror(vc, p, 4.9F, -13.6F, -0.4F, 5.8F, -12.4F, 0.4F, tip, l);
            }
            case "acc_fox_ears" -> {
                int o = 0xFFEB7828, w = 0xFFFFEBDC;
                Geo.boxMirror(vc, p, 1.4F, -10.0F, -0.6F, 4.6F, -8.0F, 0.6F, o, l);
                Geo.boxMirror(vc, p, 2.0F, -11.6F, -0.6F, 4.0F, -10.0F, 0.6F, o, l);
                Geo.boxMirror(vc, p, 2.6F, -12.8F, -0.6F, 3.4F, -11.6F, 0.6F, o, l);
                Geo.boxMirror(vc, p, 2.2F, -10.8F, -0.75F, 3.8F, -8.2F, -0.6F, w, l);
            }
            case "acc_wizard_hat" -> {
                int pu = 0xFF4628A0, pd = 0xFF371E82, st = 0xFFFFE678;
                Geo.box(vc, p, -6.2F, -8.6F, -6.2F, 6.2F, -8.0F, 6.2F, pd, l);
                Geo.box(vc, p, -4.2F, -11.0F, -4.2F, 4.2F, -8.6F, 4.2F, pu, l);
                Geo.box(vc, p, -3.2F, -13.4F, -2.8F, 3.2F, -11.0F, 3.6F, pu, l);
                Geo.box(vc, p, -2.2F, -15.4F, -1.2F, 2.2F, -13.4F, 3.2F, pu, l);
                Geo.box(vc, p, -1.2F, -17.0F, 0.6F, 1.2F, -15.4F, 3.0F, pu, l);
                Geo.box(vc, p, -0.6F, -18.0F, 2.0F, 0.6F, -17.0F, 3.2F, st, l);
                Geo.box(vc, p, 1.5F, -10.4F, -4.4F, 2.5F, -9.4F, -4.1F, st, l);
                Geo.box(vc, p, -2.8F, -12.6F, -3.0F, -1.8F, -11.6F, -2.7F, st, l);
            }
            default -> { }
        }
    }

    // ===================================================================== AURAS
    private void renderAura(PoseStack ps, Sink c, AvatarRenderState s, String id) {
        float t = s.ageInTicks;
        final int L = Geo.FULL_BRIGHT;
        ps.pushPose();
        try {
            ps.scale(1.0F / 16.0F, 1.0F / 16.0F, 1.0F / 16.0F);
            switch (id) {
                case "aura_halo" -> {
                    ps.pushPose();
                    try {
                        ps.scale(16.0F, 16.0F, 16.0F);
                        getParentModel().head.translateAndRotate(ps);
                        ps.scale(1.0F / 16.0F, 1.0F / 16.0F, 1.0F / 16.0F);
                        ps.translate(0.0F, -11.0F + Mth.sin(t * 0.1F) * 0.6F, 0.0F);
                        ps.mulPose(Axis.YP.rotationDegrees(t * 2.0F));
                        c.submitCustomGeometry(ps, RenderTypes.entityTranslucentEmissive(HALO), (p, vc) ->
                            Geo.quad(vc, p, -5, 0, -5, -5, 0, 5, 5, 0, 5, 5, 0, -5, 0, 0, 1, 1, 0xFFFFFFFF, L, 0, -1, 0));
                    } finally {
                        ps.popPose();
                    }
                }
                case "aura_aurora" -> c.submitCustomGeometry(ps, RenderTypes.entityTranslucentEmissive(AURORA), (p, vc) -> {
                    int seg = 36;
                    for (int k = 0; k < seg; k++) {
                        float a0 = (float) (k * Math.PI * 2 / seg), a1 = (float) ((k + 1) * Math.PI * 2 / seg);
                        float r0 = 15.0F + Mth.sin(a0 * 3 + t * 0.06F) * 2.5F, r1 = 15.0F + Mth.sin(a1 * 3 + t * 0.06F) * 2.5F;
                        float top0 = -8.0F + Mth.sin(a0 * 4 + t * 0.09F) * 3.5F, top1 = -8.0F + Mth.sin(a1 * 4 + t * 0.09F) * 3.5F;
                        float bot = 20.0F;
                        float u0 = k / (float) seg * 3 + t * 0.004F, u1 = (k + 1) / (float) seg * 3 + t * 0.004F;
                        float x0 = Mth.cos(a0) * r0, z0 = Mth.sin(a0) * r0, x1 = Mth.cos(a1) * r1, z1 = Mth.sin(a1) * r1;
                        Geo.v(vc, p, x0, top0, z0, u0, 0, 0xFFFFFFFF, L, 0, 1, 0);
                        Geo.v(vc, p, x0, bot, z0, u0, 1, 0xFFFFFFFF, L, 0, 1, 0);
                        Geo.v(vc, p, x1, bot, z1, u1, 1, 0xFFFFFFFF, L, 0, 1, 0);
                        Geo.v(vc, p, x1, top1, z1, u1, 0, 0xFFFFFFFF, L, 0, 1, 0);
                    }
                });
                case "aura_rune_circle" -> {
                    ps.translate(0.0F, 23.7F, 0.0F);
                    ps.mulPose(Axis.YP.rotationDegrees(t * 1.5F));
                    c.submitCustomGeometry(ps, RenderTypes.entityTranslucentEmissive(RUNE), (p, vc) ->
                        Geo.quad(vc, p, -20, 0, -20, -20, 0, 20, 20, 0, 20, 20, 0, -20, 0, 0, 1, 1, 0xFFFFFFFF, L, 0, -1, 0));
                }
                case "aura_crystals" -> {
                    for (int i = 0; i < 3; i++) {
                        ps.pushPose();
                        try {
                            float a = t * 3.0F + i * 120.0F;
                            ps.mulPose(Axis.YP.rotationDegrees(a));
                            ps.translate(15.0F, 6.0F + Mth.sin(t * 0.1F + i * 2.1F) * 3.0F, 0.0F);
                            ps.mulPose(Axis.YP.rotationDegrees(t * 6.0F));
                            int color = i == 0 ? 0xE65AE6FF : (i == 1 ? 0xE6B482FF : 0xE6FF82D2);
                            c.submitCustomGeometry(ps, RenderTypes.entityTranslucentEmissive(WHITE), (p, vc) -> crystal(vc, p, color, L));
                        } finally {
                            ps.popPose();
                        }
                    }
                }
                case "aura_stars" -> {
                    ps.pushPose();
                    try {
                        ps.scale(16.0F, 16.0F, 16.0F);
                        getParentModel().head.translateAndRotate(ps);
                        ps.scale(1.0F / 16.0F, 1.0F / 16.0F, 1.0F / 16.0F);
                        orbitSprites(ps, c, STAR, 5, 7.5F, -11.0F, t * 3.0F, 3.0F, t, L);
                    } finally {
                        ps.popPose();
                    }
                }
                case "aura_hearts" -> orbitSprites(ps, c, HEART, 4, 14.0F, 2.0F, t * 2.5F, 4.0F, t, L);
                case "aura_rings" -> {
                    ps.translate(0.0F, 6.0F, 0.0F);
                    ps.pushPose();
                    try {
                        ps.mulPose(Axis.ZP.rotationDegrees(18.0F));
                        ps.mulPose(Axis.YP.rotationDegrees(t * 2.0F));
                        c.submitCustomGeometry(ps, RenderTypes.entityTranslucentEmissive(WHITE), (p, vc) -> ring(vc, p, 14.5F, 17.0F, 0xC8FFC850, L));
                    } finally {
                        ps.popPose();
                    }
                    ps.pushPose();
                    try {
                        ps.mulPose(Axis.XP.rotationDegrees(-14.0F));
                        ps.mulPose(Axis.YP.rotationDegrees(-t * 1.5F));
                        c.submitCustomGeometry(ps, RenderTypes.entityTranslucentEmissive(WHITE), (p, vc) -> ring(vc, p, 18.5F, 20.0F, 0xB4BE78FF, L));
                    } finally {
                        ps.popPose();
                    }
                }
                case "aura_frost" -> {
                    for (int i = 0; i < 8; i++) {
                        ps.pushPose();
                        try {
                            ps.mulPose(Axis.YP.rotationDegrees(t * 2.2F + i * 45.0F));
                            ps.translate(13.0F + Mth.sin(t * 0.07F + i) * 2.0F, -2.0F + ((i * 7) % 20) + Mth.sin(t * 0.1F + i * 1.3F) * 2.0F, 0.0F);
                            ps.mulPose(Axis.YP.rotationDegrees(t * 5.0F + i * 20.0F));
                            final int col = i % 2 == 0 ? 0xDDE8FBFF : 0xCC8FD8FF;
                            c.submitCustomGeometry(ps, RenderTypes.entityTranslucentEmissive(WHITE), (p, vc) -> {
                                crystal(vc, p, col, L);
                                Geo.box(vc, p, -2.4F, -0.15F, -0.15F, 2.4F, 0.15F, 0.15F, 0xAAFFFFFF, L);
                                Geo.box(vc, p, -0.15F, -0.15F, -2.4F, 0.15F, 0.15F, 2.4F, 0xAAFFFFFF, L);
                            });
                        } finally {
                            ps.popPose();
                        }
                    }
                    ps.pushPose();
                    try {
                        ps.translate(0.0F, 23.8F, 0.0F);
                        c.submitCustomGeometry(ps, RenderTypes.entityTranslucentEmissive(WHITE), (p, vc) -> ring(vc, p, 9.0F, 14.0F, 0x5590D8FF, L));
                    } finally {
                        ps.popPose();
                    }
                }
                case "aura_inferno" -> {
                    ps.pushPose();
                    try {
                        ps.translate(0.0F, 24.0F, 0.0F);
                        ps.mulPose(Axis.YP.rotationDegrees(t * 1.2F));
                        c.submitCustomGeometry(ps, RenderTypes.entityTranslucentEmissive(WHITE), (p, vc) -> {
                            ring(vc, p, 12.0F, 14.5F, 0x99FF4A10, L);
                            int n = 24;
                            for (int k = 0; k < n; k++) {
                                float ang = (float) (k * Math.PI * 2 / n);
                                float r = 13.2F;
                                float x = Mth.cos(ang) * r, z = Mth.sin(ang) * r;
                                float h = 3.0F + 4.0F * Mth.abs(Mth.sin(t * 0.25F + k * 1.7F));
                                Geo.box(vc, p, x - 0.9F, -h, z - 0.9F, x + 0.9F, 0.0F, z + 0.9F, 0xB4FF5A10, L);
                                Geo.box(vc, p, x - 0.5F, -h * 0.65F, z - 0.5F, x + 0.5F, 0.0F, z + 0.5F, 0xE6FFD050, L);
                                float u = (t * 0.04F + k * 0.37F) % 1.0F;
                                float e = 0.35F * (1 - u);
                                Geo.box(vc, p, x - e, -h - u * 10.0F - e, z - e, x + e, -h - u * 10.0F + e, z + e,
                                    ((int) ((1 - u) * 255) << 24) | 0xFF8A20, L);
                            }
                        });
                    } finally {
                        ps.popPose();
                    }
                }
                case "aura_divine" -> {
                    ps.translate(0.0F, 6.0F, 0.0F);
                    final int c1 = 0xC8000000 | com.joad.cosmetics.CosmeticRarity.hsv(t * 0.008F, 0.6F, 1.0F);
                    final int c2 = 0xB4000000 | com.joad.cosmetics.CosmeticRarity.hsv(t * 0.008F + 0.5F, 0.6F, 1.0F);
                    ps.pushPose();
                    try {
                        ps.mulPose(Axis.ZP.rotationDegrees(22.0F));
                        ps.mulPose(Axis.YP.rotationDegrees(t * 2.5F));
                        c.submitCustomGeometry(ps, RenderTypes.entityTranslucentEmissive(WHITE), (p, vc) -> ring(vc, p, 15.5F, 17.0F, c1, L));
                    } finally {
                        ps.popPose();
                    }
                    ps.pushPose();
                    try {
                        ps.mulPose(Axis.XP.rotationDegrees(-22.0F));
                        ps.mulPose(Axis.YP.rotationDegrees(-t * 2.0F));
                        c.submitCustomGeometry(ps, RenderTypes.entityTranslucentEmissive(WHITE), (p, vc) -> ring(vc, p, 18.0F, 19.2F, c2, L));
                    } finally {
                        ps.popPose();
                    }
                    for (int i = 0; i < 6; i++) {
                        ps.pushPose();
                        try {
                            ps.mulPose(Axis.YP.rotationDegrees(t * 3.0F + i * 60.0F));
                            ps.translate(12.0F, Mth.sin(t * 0.1F + i * 1.1F) * 6.0F, 0.0F);
                            ps.mulPose(Axis.YP.rotationDegrees(t * 6.0F));
                            final int cc = 0xE6000000 | com.joad.cosmetics.CosmeticRarity.hsv(t * 0.008F + i / 6.0F, 0.5F, 1.0F);
                            c.submitCustomGeometry(ps, RenderTypes.entityTranslucentEmissive(WHITE), (p, vc) -> crystal(vc, p, cc, L));
                        } finally {
                            ps.popPose();
                        }
                    }
                    ps.pushPose();
                    try {
                        ps.translate(0.0F, 17.8F, 0.0F);
                        ps.mulPose(Axis.YP.rotationDegrees(t * 1.5F));
                        c.submitCustomGeometry(ps, RenderTypes.entityTranslucentEmissive(RUNE), (p, vc) ->
                            Geo.quad(vc, p, -20, 0, -20, -20, 0, 20, 20, 0, 20, 20, 0, -20, 0, 0, 1, 1, 0xFFFFFFFF, L, 0, -1, 0));
                    } finally {
                        ps.popPose();
                    }
                }
                default -> { }
            }
        } finally {
            ps.popPose();
        }
    }

    private static void orbitSprites(PoseStack ps, Sink c, Identifier tex, int count, float radius,
                                     float y, float rot, float size, float t, int light) {
        for (int i = 0; i < count; i++) {
            ps.pushPose();
            try {
                ps.mulPose(Axis.YP.rotationDegrees(rot + i * (360.0F / count)));
                ps.translate(radius, y + Mth.sin(t * 0.12F + i * 1.7F) * 1.2F, 0.0F);
                ps.mulPose(Axis.YP.rotationDegrees(90.0F));
                float h = size / 2;
                c.submitCustomGeometry(ps, RenderTypes.entityTranslucentEmissive(tex), (p, vc) ->
                    Geo.quad(vc, p, -h, -h, 0, -h, h, 0, h, h, 0, h, -h, 0, 0, 0, 1, 1, 0xFFFFFFFF, light, 0, 0, -1));
            } finally {
                ps.popPose();
            }
        }
    }

    private static void crystal(VertexConsumer vc, PoseStack.Pose p, int color, int l) {
        float r = 1.6F, h = 3.0F;
        float[][] eq = {{r, 0}, {0, r}, {-r, 0}, {0, -r}};
        for (int k = 0; k < 4; k++) {
            float[] a = eq[k], b = eq[(k + 1) % 4];
            for (int sgn = -1; sgn <= 1; sgn += 2) {
                float tipY = sgn * h;
                Geo.v(vc, p, a[0], 0, a[1], 0, 0, color, l, 0, sgn, 0);
                Geo.v(vc, p, b[0], 0, b[1], 1, 0, color, l, 0, sgn, 0);
                Geo.v(vc, p, 0, tipY, 0, 1, 1, color, l, 0, sgn, 0);
                Geo.v(vc, p, 0, tipY, 0, 0, 1, color, l, 0, sgn, 0);
            }
        }
    }

    private static void ring(VertexConsumer vc, PoseStack.Pose p, float rIn, float rOut, int color, int l) {
        int seg = 48;
        for (int k = 0; k < seg; k++) {
            float a0 = (float) (k * Math.PI * 2 / seg), a1 = (float) ((k + 1) * Math.PI * 2 / seg);
            float c0 = Mth.cos(a0), s0 = Mth.sin(a0), c1 = Mth.cos(a1), s1 = Mth.sin(a1);
            Geo.v(vc, p, c0 * rIn, 0, s0 * rIn, 0, 0, color, l, 0, -1, 0);
            Geo.v(vc, p, c0 * rOut, 0, s0 * rOut, 0, 1, color, l, 0, -1, 0);
            Geo.v(vc, p, c1 * rOut, 0, s1 * rOut, 1, 1, color, l, 0, -1, 0);
            Geo.v(vc, p, c1 * rIn, 0, s1 * rIn, 1, 0, color, l, 0, -1, 0);
        }
    }
}
