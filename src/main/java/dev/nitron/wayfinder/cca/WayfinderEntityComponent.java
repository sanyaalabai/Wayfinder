package dev.nitron.wayfinder.cca;

import dev.nitron.wayfinder.Wayfinder;
import dev.nitron.wayfinder.block_entity.SignalArrayBlockEntity;
import dev.nitron.wayfinder.item.SignalscopeItem;
import dev.nitron.wayfinder.registries.WayfinderBlocks;
import dev.nitron.wayfinder.registries.WayfinderComponents;
import dev.nitron.wayfinder.registries.WayfinderDataComponents;
import dev.nitron.wayfinder.registries.WayfinderItems;
import dev.nitron.wayfinder.util.SignalscopeHelper;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.ladysnake.cca.api.v3.component.sync.AutoSyncedComponent;
import org.ladysnake.cca.api.v3.component.tick.CommonTickingComponent;

import java.util.List;

public class WayfinderEntityComponent implements AutoSyncedComponent, CommonTickingComponent {
    private final PlayerEntity player;

    private float factorDefault;
    private float factor1;
    private float factor2;
    private float factor3;
    private float factor4;
    private float factor5;
    private float factor6;
    private float factorDistress;

    private float prevSignalscopeVolume = 1F;
    private float signalscopeVolume = 1F;

    public WayfinderEntityComponent(PlayerEntity player) {
        this.player = player;
    }
    public void sync(){
        WayfinderComponents.WAYFINDER.sync(this.player);
    }

    public float getFactorDefault(){
        return this.factorDefault;
    }

    public float getFactor1(){
        return this.factor1;
    }

    public float getFactor2(){
        return this.factor2;
    }

    public float getFactor3(){
        return this.factor3;
    }
    public float getFactor4(){
        return this.factor4;
    }
    public float getFactor5(){
        return this.factor5;
    }
    public float getFactor6(){
        return this.factor6;
    }
    public float getFactorDistress(){
        return this.factorDistress;
    }

    @Override
    public void tick() {
        if (player.getWorld().isClient) return;

        WayfinderWorldComponent comp = WayfinderComponents.WAYFINDER_W.get(player.getWorld());
        List<WayfinderWorldComponent.SignalData> signals = comp.getSignalPositions();

        float newFactorDefault = 0f;
        float newFactor1 = 0f;
        float newFactor2 = 0f;
        float newFactor3 = 0f;
        float newFactor4 = 0f;
        float newFactor5 = 0f;
        float newFactor6 = 0f;
        float newFactorDisstress = 0f;

        if (!signals.isEmpty()) {
            for (WayfinderWorldComponent.SignalData signalData : signals){
                BlockPos pos = signalData.pos;
                double distance = player.getPos().distanceTo(Vec3d.ofCenter(pos));
                BlockEntity be = player.getWorld().getBlockEntity(pos);
                SignalArrayBlockEntity signalArrayBlockEntity =
                        be instanceof SignalArrayBlockEntity sa ? sa : null;
                boolean isBeacon = player.getWorld().getBlockState(pos).isOf(WayfinderBlocks.SIGNAL_BEACON);
                if (signalArrayBlockEntity == null && !isBeacon) continue;

                var signalscope=player.getActiveItem().get(WayfinderDataComponents.SIGNALSCOPE_COMPONENT_COMPONENT_TYPE);

                boolean privacy = false;
                if (player.getActiveItem().contains(WayfinderDataComponents.SIGNALSCOPE_COMPONENT_COMPONENT_TYPE)&&signalscope!=null){
                    privacy = signalscope.lens().isOf(WayfinderItems.PRIVACY_LENS);
                }
                boolean vantage = false;
                if (player.getActiveItem().contains(WayfinderDataComponents.SIGNALSCOPE_COMPONENT_COMPONENT_TYPE)&&signalscope!=null){
                    vantage = signalscope.lens().isOf(WayfinderItems.VANTAGE_LENS);
                }
                boolean twisted = false;
                if (player.getActiveItem().contains(WayfinderDataComponents.SIGNALSCOPE_COMPONENT_COMPONENT_TYPE)&&signalscope!=null){
                    twisted = signalscope.lens().isOf(WayfinderItems.TWISTED_LENS);
                }

                if (signalArrayBlockEntity != null) {
                    if (signalscope != null
                            && signalArrayBlockEntity.frequency != signalscope.frequency()) continue;
                    boolean powered = signalData.isPowered;
                    if (powered && !player.getUuidAsString().equals(signalArrayBlockEntity.owner_uuid)) {
                        continue;
                    }
                }

                if (privacy &&  !this.player.getUuidAsString().equals(signalData.ownerUUID)) continue;
                if (vantage &&  this.player.getUuidAsString().equals(signalData.ownerUUID)) continue;
                if (twisted &&  !signalData.ownerUUID.equals("beacon")) continue;
                if (!twisted &&  signalData.ownerUUID.equals("beacon")) continue;
                int type;
                if (signalArrayBlockEntity != null) {
                    type = signalArrayBlockEntity.type;
                } else {
                    // beacon case
                    type = 4;
                }

                boolean concave = false;
                if (player.getActiveItem().contains(WayfinderDataComponents.SIGNALSCOPE_COMPONENT_COMPONENT_TYPE)&&signalscope!=null){
                    concave = signalscope.lens().isOf(WayfinderItems.CONCAVE_LENS);
                }
                if (signalscope!=null && distance < SignalscopeHelper.getMaxDistance(twisted, signalscope.gain())) {
                    float factor = SignalscopeHelper.getLookFactor(
                            player,
                            pos,
                            SignalscopeHelper.getMaxAngle(signalscope.gain())/2,
                            1.0F
                    );
                    switch (type) {
                        case 0 -> newFactorDefault = Math.max(newFactorDefault, factor);
                        case 1 -> newFactor1 = Math.max(newFactor1, factor);
                        case 2 -> newFactor2 = Math.max(newFactor2, factor);
                        case 3 -> newFactor3 = Math.max(newFactor3, factor);
                        case 4 -> newFactor4 = Math.max(newFactor4, factor);
                        case 5 -> newFactor5 = Math.max(newFactor5, factor);
                        case 6 -> newFactor6 = Math.max(newFactor6, factor);
                        case 7 -> newFactorDisstress = Math.max(newFactorDisstress, factor);
                        default -> {}
                    }

                }
            }
        }

        this.factorDefault = newFactorDefault;
        this.factor1 = newFactor1;
        this.factor2 = newFactor2;
        this.factor3 = newFactor3;
        this.factor4 = newFactor4;
        this.factor5 = newFactor5;
        this.factor6 = newFactor6;
        this.factorDistress = newFactorDisstress;
        sync();

        if (this.factorDefault == 1 && this.factor1 == 1 && this.factor2 == 1
                && this.factor3 == 1 && this.factor4 == 1 && this.factor5 == 1 && this.factor6 == 1
                && this.signalscopeVolume >= 0.9){
            Wayfinder.grantAdvancement(this.player, Identifier.of(Wayfinder.MOD_ID, "let_the_choir_sing"), "incode");
        }

        if (player.getActiveItem().getItem() instanceof SignalscopeItem){
            this.prevSignalscopeVolume = this.signalscopeVolume;
            this.signalscopeVolume += 0.3F;
            if (this.signalscopeVolume > 1){
                this.signalscopeVolume = 1;
            }
            if (this.prevSignalscopeVolume != this.signalscopeVolume){
                this.sync();
            }
        } else {
            this.prevSignalscopeVolume = this.signalscopeVolume;
            this.signalscopeVolume -= 0.05F;
            if (this.signalscopeVolume < 0){
                this.signalscopeVolume = 0;
            }
            if (this.prevSignalscopeVolume != this.signalscopeVolume){
                this.sync();
            }
        }
    }

    public float getSignalscopeVol(float tickDelta){
        return MathHelper.lerp(tickDelta, this.prevSignalscopeVolume, this.signalscopeVolume);
    }

    @Override
    public void readFromNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup wrapperLookup) {
        this.factorDefault = nbt.getFloat("factor0");
        this.factor1 = nbt.getFloat("factor1");
        this.factor2 = nbt.getFloat("factor2");
        this.factor3 = nbt.getFloat("factor3");
        this.factor4 = nbt.getFloat("factor4");
        this.factor5 = nbt.getFloat("factor5");
        this.factor6 = nbt.getFloat("factor6");
        this.factorDistress = nbt.getFloat("factor7");
        this.prevSignalscopeVolume = nbt.getFloat("prevSignalscopeVolume");
        this.signalscopeVolume = nbt.getFloat("signalscopeVolume");
    }

    @Override
    public void writeToNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup wrapperLookup) {
        nbt.putFloat("factor0", this.factorDefault);
        nbt.putFloat("factor1", this.factor1);
        nbt.putFloat("factor2", this.factor2);
        nbt.putFloat("factor3", this.factor3);
        nbt.putFloat("factor4", this.factor4);
        nbt.putFloat("factor5", this.factor5);
        nbt.putFloat("factor6", this.factor6);
        nbt.putFloat("factor7", this.factorDistress);
        nbt.putFloat("prevSignalscopeVolume", this.prevSignalscopeVolume);
        nbt.putFloat("signalscopeVolume", this.signalscopeVolume);
    }
}
