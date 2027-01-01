package dev.nitron.wayfinder.client.render.hud;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.nitron.wayfinder.Wayfinder;
import dev.nitron.wayfinder.WayfinderClient;
import dev.nitron.wayfinder.cca.WayfinderWorldComponent;
import dev.nitron.wayfinder.client.render.ShaderController;
import dev.nitron.wayfinder.item.SignalscopeItem;
import dev.nitron.wayfinder.registries.WayfinderComponents;
import dev.nitron.wayfinder.registries.WayfinderDataComponents;
import dev.nitron.wayfinder.registries.WayfinderItems;
import dev.nitron.wayfinder.util.SignalscopeHelper;
import dev.nitron.wayfinder.util.ZoomHandler;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;

import java.util.Objects;

public class SignalscopeHud implements HudRenderCallback {
    static final Identifier leftTexture1 = Identifier.of(Wayfinder.MOD_ID, "textures/gui/half_circle_left1.png");
    static final Identifier leftTexture2 = Identifier.of(Wayfinder.MOD_ID, "textures/gui/half_circle_left2.png");
    static final Identifier leftTexture3 = Identifier.of(Wayfinder.MOD_ID, "textures/gui/half_circle_left3.png");
    static final Identifier rightTexture1 = Identifier.of(Wayfinder.MOD_ID, "textures/gui/half_circle_right1.png");
    static final Identifier rightTexture2 = Identifier.of(Wayfinder.MOD_ID, "textures/gui/half_circle_right2.png");
    static final Identifier rightTexture3 = Identifier.of(Wayfinder.MOD_ID, "textures/gui/half_circle_right3.png");

    private static ItemStack getSignalScopeItem(PlayerEntity player) {
        return player.getMainHandStack();
    }

    static boolean shaderEnabled=false;
    static float gainTransitionValue=100;
    static float nextGainTransitionValue=100;

    @Override
    public void onHudRender(DrawContext drawContext, RenderTickCounter renderTickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();

        RenderSystem.enableBlend();
        float alpha = ZoomHandler.getZoomProgress(renderTickCounter.getTickDelta(false)) * 2;
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, alpha);
        drawContext.drawTexture(Identifier.of(Wayfinder.MOD_ID, "textures/gui/vignette.png"), 0, 0, 0, 0, drawContext.getScaledWindowWidth(), drawContext.getScaledWindowHeight(), drawContext.getScaledWindowWidth(), drawContext.getScaledWindowHeight());
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();

        if (client.player == null || client.world == null
                || client.options.hudHidden || !WayfinderClient.shouldPartialDrawSignalScopeUI(client.player)) return;

        boolean full=WayfinderClient.shouldFullDrawSignalScopeUI(client.player);
        if (shaderEnabled && (!WayfinderClient.CONFIG.useVeilShaders || !full)) {
            ShaderController.disable(ShaderController.LENS_SHADER);
            shaderEnabled=false;
        }

        int x = drawContext.getScaledWindowWidth() / 2;
        int y = drawContext.getScaledWindowHeight() / 2;

        RenderSystem.enableBlend();

        WayfinderWorldComponent comp = WayfinderComponents.WAYFINDER_W.get(client.world);
        var finderComp=getSignalScopeItem(client.player).get(WayfinderDataComponents.SIGNALSCOPE_COMPONENT_COMPONENT_TYPE);
        int gainDelta=(int)finderComp.gain()-35;
        boolean concave = finderComp.lens().isOf(WayfinderItems.CONCAVE_LENS);
        boolean privacy = finderComp.lens().isOf(WayfinderItems.PRIVACY_LENS);
        boolean vantage = finderComp.lens().isOf(WayfinderItems.VANTAGE_LENS);
        boolean twisted = finderComp.lens().isOf(WayfinderItems.TWISTED_LENS);

        drawContext.drawText(
                client.textRenderer, Text.translatable("text.wayfindef.hz",
                        twisted?Text.literal("hzz").formatted(Formatting.OBFUSCATED):finderComp.frequency()),
                drawContext.getScaledWindowWidth() / 2 - 45,
                drawContext.getScaledWindowHeight() - 65, twisted?0xDD22FF:-728989, true);
        drawContext.drawText(
                client.textRenderer, Text.translatable("text.wayfindef.mm",finderComp.gain()),
                drawContext.getScaledWindowWidth() / 2 + 5,
                drawContext.getScaledWindowHeight() - 65, twisted?0xDD22FF:-728989, true);

        if (!full) return;

        if (!shaderEnabled && WayfinderClient.CONFIG.useVeilShaders) {
            shaderEnabled=true;
            ShaderController.enable(ShaderController.LENS_SHADER);
        }

        ShaderController.setUniform(ShaderController.LENS_SHADER,"aperture",gainTransitionValue);

        if (twisted) ShaderController.setUniform(ShaderController.LENS_SHADER,"lensType",1);
        else if (privacy) ShaderController.setUniform(ShaderController.LENS_SHADER,"lensType",2);
        else if (vantage) ShaderController.setUniform(ShaderController.LENS_SHADER,"lensType",3);
        else ShaderController.setUniform(ShaderController.LENS_SHADER,"lensType",0);

        nextGainTransitionValue=180-(gainDelta+10)*7-(concave?20:0);
        gainTransitionValue=Wayfinder.lerp(gainTransitionValue,nextGainTransitionValue,0.1f);

        BlockPos lookedAtSignal = SignalscopeHelper.getLookedAtSignal(client.player, comp.getSignalPositions(), SignalscopeHelper.getMaxAngle(finderComp.gain())/3,
                SignalscopeHelper.getMaxDistance(twisted, finderComp.gain()), privacy, vantage, twisted);

        WayfinderWorldComponent.SignalData signal = comp.getSignalPositions().stream()
                .filter(signalData -> signalData.pos.equals(lookedAtSignal) && (signalData.frequency==finderComp.frequency()
                        && !Objects.equals(signalData.ownerUUID, "beacon")))
                .findFirst()
                .orElse(null);

        for (WayfinderWorldComponent.SignalData signals : comp.getSignalPositions()) {
            if (finderComp.frequency()!=signals.frequency
                    && !Objects.equals(signals.ownerUUID, "beacon")) continue;
            BlockPos signalPos = signals.pos;

            if (signals.isPowered && !client.player.getUuidAsString().equals(signals.ownerUUID)) continue;

            if (privacy && !client.player.getUuidAsString().equals(signals.ownerUUID)) continue;
            if (vantage && client.player.getUuidAsString().equals(signals.ownerUUID)) continue;
            if (twisted && !signals.ownerUUID.equals("beacon")) continue;
            if (!twisted && signals.ownerUUID.equals("beacon")) continue;

            float factor = (float) (1.0 - SignalscopeHelper.getLookFactor(
                    client.player,
                    signalPos,
                    SignalscopeHelper.getMaxAngle(finderComp.gain()),
                    renderTickCounter.getTickDelta(false)
            ));

            int maxDistance = (int) (130 * factor);

            Vec3d targetColor = new Vec3d(1.0F, 1.0F, 1.0F);
            if (factor == 0) {
                targetColor = new Vec3d(0.3F, 1.0F, 0.6F);
                if (signal != null){
                    targetColor = new Vec3d((double) signal.color.getX() / 255, (double) signal.color.getY() / 255, (double) signal.color.getZ() / 255);
                }
            }
            if (factor > 0.66) {
                targetColor = new Vec3d(1.0F, 0.0F, 0.25F);
            }

            double distanceToSignal = client.player.getPos().distanceTo(Vec3d.ofCenter(signalPos));

            float fadeFactor = 1.0f;
            float fadeStart = concave ? 2900F : twisted ? 450F : 900F;
            float fadeEnd = concave ? 3000F : twisted ? 500F : 1000F;

            if (distanceToSignal > fadeStart) {
                if (distanceToSignal >= fadeEnd) {
                    fadeFactor = 0f;
                } else {
                    fadeFactor = 1.0f - (float)((distanceToSignal - fadeStart) / (fadeEnd - fadeStart));
                }
            }

            float alpha1 = 1.0F - factor;
            alpha1 *= fadeFactor;

            RenderSystem.setShaderColor((float) targetColor.x, (float) targetColor.y, (float) targetColor.z, alpha1);

            Identifier targetLeftTexture;
            if (factor > 0.66) {
                targetLeftTexture = leftTexture3;
            } else if (factor > 0.33 && factor < 0.66) {
                targetLeftTexture = leftTexture2;
            } else {
                targetLeftTexture = leftTexture1;
            }

            Identifier targetRightTexture;
            if (factor > 0.66) {
                targetRightTexture = rightTexture3;
            } else if (factor > 0.33 && factor < 0.66) {
                targetRightTexture = rightTexture2;
            } else {
                targetRightTexture = rightTexture1;
            }

            int sizeModX=gainDelta*2;
            int sizeModY=(int)(gainDelta*3.5f);

            drawContext.drawTexture(
                    targetLeftTexture,
                    x - 29 - maxDistance - sizeModX, y - 29 - sizeModX,
                    0, 0,
                    29+sizeModX, 58+sizeModY,
                    29+sizeModX, 58+sizeModY
            );

            drawContext.drawTexture(
                    targetRightTexture,
                    x + maxDistance + gainDelta, y - 29 - sizeModX,
                    0, 0,
                    29+sizeModX, 58+sizeModY,
                    29+sizeModX, 58+sizeModY
            );
        }

        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.disableBlend();

        //text



        if (signal != null){
            double distance = client.player.getPos().distanceTo(Vec3d.ofCenter(signal.pos));
            Text text = Text.literal("Signal: " + String.format("%.0f", distance) + "m").formatted(Formatting.BOLD);
            int color = 0xFF4cff99;

            if (signal.isPowered && !client.player.getUuidAsString().equals(signal.ownerUUID)) return;
            if (privacy && !client.player.getUuidAsString().equals(signal.ownerUUID)) return;
            if (vantage && client.player.getUuidAsString().equals(signal.ownerUUID)) return;
            if (twisted && !signal.ownerUUID.equals("beacon")) return;
            if (!twisted && signal.ownerUUID.equals("beacon")) return;

            float fadeFactor = 1.0f;
            float fadeStart = concave ? 2900F : twisted ? 450F : 900F;
            float fadeEnd = concave ? 3000F : twisted ? 500F : 1000F;

            if (distance > fadeStart) {
                if (distance >= fadeEnd) {
                    fadeFactor = 0f;
                } else {
                    fadeFactor = 1.0f - (float)((distance - fadeStart) / (fadeEnd - fadeStart));
                }
            }

            text = Text.literal(signal.name + ": " + String.format("%.0f", distance) + "m").formatted(Formatting.BOLD);
            Vec3i vec3i = signal.color;
            int r  = vec3i.getX();
            int g  = vec3i.getY();
            int b  = vec3i.getZ();
            int a = (int)(255 * fadeFactor);
            a = Math.clamp(a, 0, 255);
            color = (a << 24) | (r << 16) | (g << 8) | b;

            if (distance < SignalscopeHelper.getMaxDistance(twisted,finderComp.gain())-2){
                drawContext.drawText(
                        client.textRenderer,
                        text,
                        x - (client.textRenderer.getWidth(text) / 2), y + 60, color, true
                );
            }
        }
    }
}