package dev.nitron.wayfinder.config;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dev.nitron.wayfinder.WayfinderClient;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent->{
            ConfigBuilder builder = ConfigBuilder.create()
                    .setParentScreen(parent)
                    .setTitle(Text.of("Wayfinder"));
            ConfigCategory client=builder.getOrCreateCategory(Text.of("Client"));
            client.addEntry(builder.entryBuilder()
                    .startBooleanToggle(Text.of("Use Veil"),WayfinderClient.CONFIG.useVeilShaders)
                    .setDefaultValue(true)
                    .setSaveConsumer(value->WayfinderClient.CONFIG.useVeilShaders=value)
                    .build());

            return builder.build();
        };
    }
}
