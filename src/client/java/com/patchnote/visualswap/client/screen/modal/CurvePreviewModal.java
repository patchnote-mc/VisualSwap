package com.patchnote.visualswap.client.screen.modal;

import com.patchnote.visualswap.client.render.DamageWindowRenderData;
import com.patchnote.visualswap.client.config.models.FadeCurve;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.core.ClientAsset;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwingAnimationType;
import net.minecraft.world.item.component.SwingAnimation;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.jspecify.annotations.NonNull;

import java.util.Locale;

/// Side-by-side fade-curve preview: six synchronized cards, each with a Steve mannequin target, an attacker arm swinging
/// in, and the 10-tick red overlay driven by that card's curve, viewed side-on in orthographic space.
public final class CurvePreviewModal extends Modal
{
    private static final int PAD = 10;
    private static final int HEADER_H = 24;
    private static final int FOOTER_H = 30;
    private static final int CARD_GAP = 6;
    private static final float HIT_TICK = 12.0f;
    private static final float FADE_TICKS = 10.0f;
    private static final float LOOP_TICKS = 36.0f;
    private static final float SWING_START = HIT_TICK - 5.0f;
    private static final int CARD_BG = 0x99101016;
    private static final int PANEL_BG = 0xF00E0E14;
    private static final int PANEL_BORDER = 0xFF45454F;
    private static final int CARD_BORDER = 0xFF55555E;
    private static final int CARD_BORDER_CURRENT = 0xFFFFFFFF;
    private static final int LABEL = 0xFFB8B8C0;
    private static final int LABEL_CURRENT = 0xFFFFFFFF;

    private static final PlayerSkin STEVE_SKIN = new PlayerSkin(
            new ClientAsset.ResourceTexture(Identifier.withDefaultNamespace("entity/player/wide/steve")),
            null, null, PlayerModelType.WIDE, true
    );
    private static final LivingEntity.SwingDescription SWING = new LivingEntity.SwingDescription(
            InteractionHand.MAIN_HAND,
            new SwingAnimation(SwingAnimationType.WHACK, 6),
            6
    );

    private final FadeCurve currentCurve;
    private final long startNanos = System.nanoTime();

    private Player mannequinSource;
    private int panelX;
    private int panelY;
    private int panelW;
    private int panelH;

    private CurvePreviewModal(FadeCurve currentCurve)
    {
        super(Component.translatable("gui.visual-swap.fade_preview.title"));
        this.currentCurve = currentCurve;
    }

    public static void open(FadeCurve currentCurve)
    {
        new CurvePreviewModal(currentCurve).open();
    }

    @Override
    protected void init()
    {
        this.panelW = Math.min(this.width - 20, 580);
        this.panelH = Math.min(this.height - 20, 390);
        this.panelX = (this.width - this.panelW) / 2;
        this.panelY = (this.height - this.panelH) / 2;

        Minecraft client = Minecraft.getInstance();
        this.mannequinSource = client.player;

        int buttonY = this.panelY + this.panelH - PAD - 20;
        addRenderableWidget(Button.builder(
                        Component.translatable("gui.visual-swap.button.close"), b -> close())
                .bounds(this.panelX + this.panelW - PAD - 80, buttonY, 80, 20).build());
    }

    @Override
    protected void extractPanel(@NonNull GuiGraphicsExtractor g)
    {
        int x1 = this.panelX + this.panelW;
        int y1 = this.panelY + this.panelH;
        g.fill(this.panelX, this.panelY, x1, y1, PANEL_BG);
        g.fill(this.panelX, this.panelY, x1, this.panelY + 1, PANEL_BORDER);
        g.fill(this.panelX, y1 - 1, x1, y1, PANEL_BORDER);
        g.fill(this.panelX, this.panelY, this.panelX + 1, y1, PANEL_BORDER);
        g.fill(x1 - 1, this.panelY, x1, y1, PANEL_BORDER);

        int cx = this.width / 2;
        g.text(this.font, getTitle().getVisualOrderText(), cx - this.font.width(getTitle()) / 2,
                this.panelY + 8, 0xFFFFFFFF, true);

        int gridX = this.panelX + PAD;
        int gridY = this.panelY + HEADER_H;
        int gridW = this.panelW - 2 * PAD;
        int gridH = this.panelH - HEADER_H - FOOTER_H;
        int cols = gridW >= 500 ? 3 : 2;
        int rows = (FadeCurve.values().length + cols - 1) / cols;
        int cardW = (gridW - (cols - 1) * CARD_GAP) / cols;
        int cardH = (gridH - (rows - 1) * CARD_GAP) / rows;
        if (cardW <= 0 || cardH <= 0) return;

        if (this.mannequinSource == null)
        {
            Component message = Component.translatable("gui.visual-swap.fade_preview.needs_world");
            g.text(this.font, message, this.width / 2 - this.font.width(message) / 2,
                    gridY + gridH / 2 - 4, LABEL, false);
            return;
        }

        double phase = phaseTicks();
        FadeCurve[] curves = FadeCurve.values();
        for (int i = 0; i < curves.length; i++)
        {
            int col = i % cols;
            int row = i / cols;
            int cardX = gridX + col * (cardW + CARD_GAP);
            int cardY = gridY + row * (cardH + CARD_GAP);
            drawCard(g, curves[i], cardX, cardY, cardW, cardH, (float) phase);
        }
    }

    private void drawCard(GuiGraphicsExtractor g, FadeCurve curve, int x, int y, int w, int h, float phase)
    {
        boolean current = curve == this.currentCurve;
        int border = current ? CARD_BORDER_CURRENT : CARD_BORDER;
        g.fill(x, y, x + w, y + h, CARD_BG);
        g.fill(x, y, x + w, y + 1, border);
        g.fill(x, y + h - 1, x + w, y + h, border);
        g.fill(x, y, x + 1, y + h, border);
        g.fill(x + w - 1, y, x + w, y + h, border);

        Component label = Component.translatable("gui.visual-swap.fade_curve." + curve.name().toLowerCase(Locale.ROOT));
        g.text(this.font, label, x + (w - this.font.width(label)) / 2, y + 4,
                current ? LABEL_CURRENT : LABEL, false);

        float age = phase - HIT_TICK;
        float alpha = (age >= 0.0f && age < FADE_TICKS) ? curve.alpha(age / FADE_TICKS) : 0.0f;
        float swing = (phase >= SWING_START && phase <= HIT_TICK + 1.0f)
                      ? Math.clamp((phase - SWING_START) / 6.0f, 0.0f, 1.0f) : 0.0f;

        int areaTop = y + 15;
        int areaBottom = y + h - 3;
        int midX = x + w / 2;

        if (this.mannequinSource == null) return;

        // Orthographic side-on duel view: attacker on the left faces right, target on the right faces left.
        drawMannequin(g, x + 1, areaTop, midX, areaBottom, 90.0f, -90.0f, swing, 0.0f);
        drawMannequin(g, midX, areaTop, x + w - 1, areaBottom, -90.0f, 90.0f, 0.0f, alpha);
    }

    private void drawMannequin(GuiGraphicsExtractor g, int x0, int y0, int x1, int y1,
                               float bodyRot, float yRot, float swing, float overlayAlpha)
    {
        AvatarRenderState state = extractState(this.mannequinSource);
        state.skin = STEVE_SKIN;
        state.bodyRot = bodyRot;
        state.yRot = yRot;
        state.xRot = 0.0f;
        state.isInvisible = false;
        state.deathTime = 0.0f;
        state.isCrouching = false;
        state.isFallFlying = false;
        state.isVisuallySwimming = false;
        state.isUsingItem = false;
        state.isPassenger = false;
        state.isSpectator = false;
        state.showCape = false;
        state.showExtraEars = false;
        state.parrotOnLeftShoulder = null;
        state.parrotOnRightShoulder = null;
        state.headEquipment = ItemStack.EMPTY;
        state.chestEquipment = ItemStack.EMPTY;
        state.legsEquipment = ItemStack.EMPTY;
        state.feetEquipment = ItemStack.EMPTY;
        state.leftHandItemStack = ItemStack.EMPTY;
        state.rightHandItemStack = ItemStack.EMPTY;
        state.leftHandItemState.clear();
        state.rightHandItemState.clear();
        state.headItem.clear();
        state.heldOnHead.clear();
        state.rightArmPose = HumanoidModel.ArmPose.EMPTY;
        state.leftArmPose = HumanoidModel.ArmPose.EMPTY;
        state.swingAnimation = swing;
        if (swing > 0.0f)
        {
            state.currentSwing = SWING;
        }
        else
        {
            state.currentSwing = null;
        }

        state.setData(DamageWindowRenderData.ALPHA, overlayAlpha);
        state.hasRedOverlay = overlayAlpha > 0.001f;

        float size = (y1 - y0) * 0.45f;
        float translateY = state.boundingBoxHeight / 2.0f + 0.0625f;
        Quaternionf rotation = new Quaternionf().rotateZ((float) Math.PI);
        g.entity(state, size, new Vector3f(0.0f, translateY, 0.0f), rotation, new Quaternionf(), x0, y0, x1, y1);
    }

    private AvatarRenderState extractState(Player source)
    {
        AvatarRenderState state = (AvatarRenderState) Minecraft.getInstance().getEntityRenderDispatcher().extractEntity(source, 1.0f);
        if (state.scale != 0.0f)
        {
            state.boundingBoxWidth /= state.scale;
            state.boundingBoxHeight /= state.scale;
            state.eyeHeight /= state.scale;
            state.scale = 1.0f;
        }
        return state;
    }

    private double phaseTicks()
    {
        double ticks = (System.nanoTime() - this.startNanos) / 50_000_000.0;
        return ticks % LOOP_TICKS;
    }
}
