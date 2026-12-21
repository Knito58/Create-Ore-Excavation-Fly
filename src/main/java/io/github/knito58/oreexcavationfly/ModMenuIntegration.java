package io.github.knito58.oreexcavationfly;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;

/** Mod Menu entry. The config screen needs Cloth Config; without it there is simply no screen. */
public class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        if (!FabricLoader.getInstance().isModLoaded("cloth-config")) {
            return parent -> null;
        }
        return parent -> {
            Config c = Config.get();
            ConfigBuilder b = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Component.translatable("config.oreexcavationfly.title"))
                .setSavingRunnable(Config::save);
            ConfigEntryBuilder e = b.entryBuilder();

            ConfigCategory finder = b.getOrCreateCategory(Component.translatable("config.oreexcavationfly.finder"));
            finder.addEntry(e.startIntField(Component.translatable("config.oreexcavationfly.finderRangeChunks"), c.finderRangeChunks)
                .setDefaultValue(16).setMin(1).setMax(64).setSaveConsumer(v -> c.finderRangeChunks = v).build());
            finder.addEntry(e.startIntField(Component.translatable("config.oreexcavationfly.finderTypeRangeChunks"), c.finderTypeRangeChunks)
                .setDefaultValue(8).setMin(1).setMax(64).setSaveConsumer(v -> c.finderTypeRangeChunks = v).build());
            finder.addEntry(e.startIntField(Component.translatable("config.oreexcavationfly.finderExactRangeChunks"), c.finderExactRangeChunks)
                .setDefaultValue(3).setMin(0).setMax(64).setSaveConsumer(v -> c.finderExactRangeChunks = v).build());
            finder.addEntry(e.startIntField(Component.translatable("config.oreexcavationfly.finderCooldownTicks"), c.finderCooldownTicks)
                .setDefaultValue(100).setMin(10).setMax(1000).setSaveConsumer(v -> c.finderCooldownTicks = v).build());
            finder.addEntry(e.startIntField(Component.translatable("config.oreexcavationfly.finderSecondsPerCoal"), c.finderSecondsPerCoal)
                .setDefaultValue(240).setMin(30).setMax(1200).setSaveConsumer(v -> c.finderSecondsPerCoal = v).build());
            finder.addEntry(e.startIntField(Component.translatable("config.oreexcavationfly.finderRadarRadius"), c.finderRadarRadius)
                .setDefaultValue(64).setMin(24).setMax(160).setSaveConsumer(v -> c.finderRadarRadius = v).build());
            ConfigCategory colors = b.getOrCreateCategory(Component.translatable("config.oreexcavationfly.colors"));
            for (Veins.Vein v : Veins.ALL) {
                String def = Veins.DEFAULT_COLORS.getOrDefault(v.id(), "C0C0C0");
                String cur = c.finderVeinColors.getOrDefault(v.id(), def);
                colors.addEntry(e.startStrField(v.displayName(), cur)
                    .setDefaultValue(def)
                    .setTooltip(Component.translatable("config.oreexcavationfly.colorHint"))
                    .setErrorSupplier(text -> {
                        try {
                            Veins.parseHex(text);
                            return java.util.Optional.empty();
                        } catch (NumberFormatException ex) {
                            return java.util.Optional.of(Component.translatable("config.oreexcavationfly.colorInvalid"));
                        }
                    })
                    .setSaveConsumer(text -> c.finderVeinColors.put(v.id(), String.format("%06X", Veins.parseHex(text))))
                    .build());
            }
            ConfigCategory drill = b.getOrCreateCategory(Component.translatable("config.oreexcavationfly.drill"));
            drill.addEntry(e.startDoubleField(Component.translatable("config.oreexcavationfly.drillStressImpact"), c.drillStressImpact)
                .setDefaultValue(8.0).setMin(0).setMax(1024).setSaveConsumer(v -> c.drillStressImpact = v).build());
            return b.build();
        };
    }
}
