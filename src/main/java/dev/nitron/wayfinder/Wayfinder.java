package dev.nitron.wayfinder;

import dev.nitron.wayfinder.cca.WayfinderEntityComponent;
import dev.nitron.wayfinder.item.component.SignalscopeComponent;
import dev.nitron.wayfinder.item.tooltip.SignalscopeTooltipComponent;
import dev.nitron.wayfinder.item.tooltip.SignalscopeTooltipData;
import dev.nitron.wayfinder.networking.c2s.SignalArrayC2SPayload;
import dev.nitron.wayfinder.networking.c2s.SignalScopeSyncC2SPayload;
import dev.nitron.wayfinder.registries.WayfinderBlocks;
import dev.nitron.wayfinder.registries.WayfinderDataComponents;
import dev.nitron.wayfinder.registries.WayfinderItems;
import dev.nitron.wayfinder.registries.WayfinderSounds;
import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.client.rendering.v1.TooltipComponentCallback;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.advancement.AdvancementEntry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemGroups;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Wayfinder implements ModInitializer {
	public static final String MOD_ID = "wayfinder";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		WayfinderItems.init();
		WayfinderBlocks.init();
		WayfinderSounds.init();
		WayfinderDataComponents.init();

		//Nitrogen.registerNitronMod(MOD_ID);

		PayloadTypeRegistry.playC2S().register(SignalArrayC2SPayload.ID, SignalArrayC2SPayload.CODEC);
		ServerPlayNetworking.registerGlobalReceiver(SignalArrayC2SPayload.ID, new SignalArrayC2SPayload.Receiver());
		PayloadTypeRegistry.playC2S().register(SignalScopeSyncC2SPayload.ID, SignalScopeSyncC2SPayload.CODEC);

		ServerPlayNetworking.registerGlobalReceiver(SignalScopeSyncC2SPayload.ID, (payload, context) -> {
			context.server().execute(() -> {
				var player = context.player();
				ItemStack stack = WayfinderEntityComponent.getSignalScopeStack(player);
				if (!stack.isOf(WayfinderItems.SIGNALSCOPE)) return;

				var comp = stack.get(WayfinderDataComponents.SIGNALSCOPE_COMPONENT_COMPONENT_TYPE);
				if (comp == null) return;
				SignalscopeComponent newComp =
						new SignalscopeComponent(comp.lens(), Math.clamp(payload.gain(), 30, 40), Math.clamp(payload.frequency(), 3, 12));

				if (!newComp.equals(comp)) stack.set(WayfinderDataComponents.SIGNALSCOPE_COMPONENT_COMPONENT_TYPE, newComp);
			});
		});

		ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> {
			entries.addBefore(Items.MAP, WayfinderItems.PRIVACY_LENS);
			entries.addBefore(WayfinderItems.PRIVACY_LENS, WayfinderItems.VANTAGE_LENS);
			entries.addBefore(WayfinderItems.VANTAGE_LENS, WayfinderItems.CONCAVE_LENS);
			entries.addBefore(WayfinderItems.CONCAVE_LENS, WayfinderItems.TWISTED_LENS);
			entries.addBefore(WayfinderItems.TWISTED_LENS, WayfinderItems.SIGNALSCOPE);
			entries.addBefore(Items.COMPASS, WayfinderItems.WAYFINDERS_COMPASS);
		});

		ItemGroupEvents.modifyEntriesEvent(ItemGroups.REDSTONE).register(entries -> {
			entries.addBefore(Items.BELL, WayfinderBlocks.SIGNAL_ARRAY);
			entries.addBefore(WayfinderBlocks.SIGNAL_ARRAY, WayfinderBlocks.SIGNAL_BEACON);
		});
	}

	public static void grantAdvancement(PlayerEntity player, Identifier identifier, String criterion){
		if (!(player instanceof ServerPlayerEntity serverPlayer)) return;
		MinecraftServer server = serverPlayer.getServer();
		if (server == null) return;
		AdvancementEntry advancement = server.getAdvancementLoader().get(identifier);
		serverPlayer.getAdvancementTracker().grantCriterion(advancement, criterion);
	}

	public static float lerp(float a, float b, float c) {
		return a + (b - a) * c;
	}
}