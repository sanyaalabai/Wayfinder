package dev.nitron.wayfinder.mixin;

import com.sun.jna.platform.KeyboardUtils;
import dev.nitron.wayfinder.Wayfinder;
import dev.nitron.wayfinder.item.component.SignalscopeComponent;
import dev.nitron.wayfinder.registries.WayfinderDataComponents;
import dev.nitron.wayfinder.registries.WayfinderItems;
import dev.nitron.wayfinder.registries.WayfinderSounds;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.awt.event.KeyEvent;

@Mixin(Mouse.class)
public class MouseMixin {
    @Inject(method = "onMouseScroll", at = @At("HEAD"), cancellable = true)
    void onMouseScroll(long window, double horizontal, double vertical, CallbackInfo info) {
        boolean altDown=KeyboardUtils.isPressed(KeyEvent.VK_ALT);
        boolean ctrlDown=KeyboardUtils.isPressed(KeyEvent.VK_CONTROL);
        var player = MinecraftClient.getInstance().player;
        if (player == null) return;
        var main=player.getMainHandStack().isOf(WayfinderItems.SIGNALSCOPE);
        var off=player.getOffHandStack().isOf(WayfinderItems.SIGNALSCOPE);
        if ((!main && !off)
                || MinecraftClient.getInstance().currentScreen!=null) return;
        if (!ctrlDown && !altDown) return;
        ItemStack stack = main?player.getMainHandStack():player.getOffHandStack();
        var comp=stack.get(WayfinderDataComponents.SIGNALSCOPE_COMPONENT_COMPONENT_TYPE);
        if (comp==null) return;
        var diff=vertical>0?1:-1;
        info.cancel();
        SignalscopeComponent newcomp;
        player.playSound(diff>0?WayfinderSounds.SIGNALSCOPE_INCREASE:WayfinderSounds.SIGNALSCOPE_DECREASE,1,1);
        if (altDown && !ctrlDown) {
            var f=comp.frequency() + diff;
            if (f>12) f=3;
            if (f<3) f=12;
            newcomp = new SignalscopeComponent(comp.lens(), comp.gain(), f);
        } else {
            var g=comp.gain() + diff;
            if (g>40) g=30;
            if (g<30) g=40;
            newcomp = new SignalscopeComponent(comp.lens(), g, comp.frequency());
        }
        stack.set(WayfinderDataComponents.SIGNALSCOPE_COMPONENT_COMPONENT_TYPE, newcomp);
    }
}
