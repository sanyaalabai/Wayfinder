package dev.nitron.wayfinder.mixin;

import dev.nitron.wayfinder.cca.WayfinderEntityComponent;
import dev.nitron.wayfinder.item.SignalscopeItem;
import dev.nitron.wayfinder.item.component.SignalscopeComponent;
import dev.nitron.wayfinder.networking.c2s.SignalScopeSyncC2SPayload;
import dev.nitron.wayfinder.registries.WayfinderDataComponents;
import dev.nitron.wayfinder.registries.WayfinderItems;
import dev.nitron.wayfinder.registries.WayfinderSounds;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public class MouseMixin {
    @Inject(method = "onMouseScroll", at = @At("HEAD"), cancellable = true)
    void onMouseScroll(long window, double horizontal, double vertical, CallbackInfo info) {
        //Check if player exists
        var player = MinecraftClient.getInstance().player;
        if (player == null) return;
        //Check buttons
        boolean altDown=Screen.hasAltDown();
        boolean ctrlDown=Screen.hasControlDown();
        if (!ctrlDown && !altDown) return;
        //Check if stack is signal scope
        ItemStack stack = WayfinderEntityComponent.getSignalScopeStack(player);
        if (!stack.isOf(WayfinderItems.SIGNALSCOPE) || MinecraftClient.getInstance().currentScreen!=null) return;
        //Check if stack has signal scope data
        var comp=stack.get(WayfinderDataComponents.SIGNALSCOPE_COMPONENT_COMPONENT_TYPE);
        if (comp==null) return;

        var diff=vertical>0?1:-1;
        info.cancel();
        //Formulate new component
        SignalscopeComponent newcomp;
        if (altDown && !ctrlDown)
            newcomp = new SignalscopeComponent(comp.lens(), comp.gain(), Math.clamp(comp.frequency() + diff,3,12));
        else newcomp = new SignalscopeComponent(comp.lens(), Math.clamp(comp.gain() + diff,30,40), comp.frequency());
        //Play sound if there is any difference in components
        if(newcomp.frequency()!=comp.frequency() || newcomp.gain()!=comp.gain()) {
            player.playSound(diff>0?WayfinderSounds.SIGNALSCOPE_INCREASE:WayfinderSounds.SIGNALSCOPE_DECREASE,1,1);
            stack.set(WayfinderDataComponents.SIGNALSCOPE_COMPONENT_COMPONENT_TYPE, newcomp);
            ClientPlayNetworking.send(new SignalScopeSyncC2SPayload(newcomp.gain(), newcomp.frequency()));
        }
    }
}
