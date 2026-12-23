package dev.nitron.wayfinder.item.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public record SignalscopeComponent(ItemStack lens, float gain, int frequency) {
    public static final Codec<SignalscopeComponent> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ItemStack.CODEC.xmap(
                    stack -> stack.getItem() == Items.BARRIER ? ItemStack.EMPTY : stack,
                    stack -> stack.isEmpty() ? new ItemStack(Items.BARRIER) : stack
            ).fieldOf("lens").forGetter(SignalscopeComponent::lens),
            Codec.FLOAT.fieldOf("gain").forGetter(SignalscopeComponent::gain),
            Codec.INT.fieldOf("frequency").forGetter(SignalscopeComponent::frequency)
    ).apply(instance, SignalscopeComponent::new));
}