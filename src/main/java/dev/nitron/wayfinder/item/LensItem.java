package dev.nitron.wayfinder.item;

import dev.nitron.wayfinder.registries.WayfinderItems;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

public class LensItem extends Item {
    public LensItem(Settings settings) {
        super(settings);
    }

    @Override
    public void appendTooltip(ItemStack stack, TooltipContext context, List<Text> tooltip, TooltipType type) {
        if (stack.isOf(WayfinderItems.PRIVACY_LENS)) {
            tooltip.add(Text.translatable("tooltip.wayfinder.privacy_lens.0").formatted(Formatting.GRAY));
            tooltip.add(Text.translatable("tooltip.wayfinder.privacy_lens.1").formatted(Formatting.GRAY));
        }
        if (stack.isOf(WayfinderItems.VANTAGE_LENS)) {
            tooltip.add(Text.translatable("tooltip.wayfinder.vantage_lens.0").formatted(Formatting.GRAY));
            tooltip.add(Text.translatable("tooltip.wayfinder.vantage_lens.1").formatted(Formatting.GRAY));
        }
        if (stack.isOf(WayfinderItems.TWISTED_LENS)) {
            tooltip.add(Text.translatable("tooltip.wayfinder.twisted_lens.0").formatted(Formatting.GRAY));
            tooltip.add(Text.translatable("tooltip.wayfinder.twisted_lens.1").formatted(Formatting.GRAY));
        }
        if (stack.isOf(WayfinderItems.CONCAVE_LENS)) {
            tooltip.add(Text.translatable("tooltip.wayfinder.concave_lens.0").formatted(Formatting.GRAY));
            tooltip.add(Text.translatable("tooltip.wayfinder.concave_lens.1").formatted(Formatting.GRAY));
        }
    }
}
