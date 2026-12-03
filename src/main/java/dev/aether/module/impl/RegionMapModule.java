package dev.aether.module.impl;

import dev.aether.module.Module;
import dev.aether.module.Category;
import dev.aether.settings.BooleanSetting;
import dev.aether.settings.ColorSetting;
import dev.aether.settings.SliderSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class RegionMapModule extends Module {
    private final SliderSetting squareSize = this.addSetting(new SliderSetting("Cell Size", "Cell Size", 6.0, 3.0, 16.0, 0.5F));
    private final SliderSetting playerScale = this.addSetting(new SliderSetting("Player Scale", "Player Scale", 1.0, 0.5, 3.0, 0.1F));
    private final SliderSetting textScale = this.addSetting(new SliderSetting("Text Scale", "Text Scale", 1.0, 0.1, 2.0, 0.1F));
    private final SliderSetting opacity = this.addSetting(new SliderSetting("Opacity", "Opacity", 1.0, 0.1, 1.0, 0.05F));
    private final BooleanSetting shadow = this.addSetting(new BooleanSetting("Shadow", "Shadow", true));
    private final BooleanSetting showRegionIds = this.addSetting(new BooleanSetting("Show Goliath Numbers", "Show Goliath Numbers", true));
    private final BooleanSetting showLegend = this.addSetting(new BooleanSetting("Show Legend", "Show Legend", true));
    private final BooleanSetting showCoordinates = this.addSetting(new BooleanSetting("Show Coordinates", "Show Coordinates", true));
    private final ColorSetting playerIndicatorColor = this.addSetting(new ColorSetting("Player Indicator", "Player Indicator", -52686));

    private final Set<String> scannedChunks = Collections.synchronizedSet(new HashSet<>());

    public RegionMapModule() {
        super("region-map", "DonutSMP goliath map with directional indicator.", Category.CLIENT);
    }

    @Override
    public void onTick() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        Level level = mc.level;
        if (player == null || level == null) {
            return;
        }
        int px = (int) Math.floor(player.getX() / 16.0);
        int pz = (int) Math.floor(player.getZ() / 16.0);
        // Scan a 3x3 chunk area around the player each tick
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int cx = px + dx;
                int cz = pz + dz;
                LevelChunk chunk = level.getChunkSource().getChunk(cx, cz, false);
                if (chunk != null) {
                    scannedChunks.add(cx + "," + cz);
                }
            }
        }
    }

    @Override
    protected void onDisable() {
        scannedChunks.clear();
    }

    public float squareSize() {
        return this.squareSize.getFloat();
    }

    public float playerScale() {
        return this.playerScale.getFloat();
    }

    public float textScale() {
        return this.textScale.getFloat();
    }

    public float opacity() {
        return this.opacity.getFloat();
    }

    public boolean shadow() {
        return this.shadow.get();
    }

    public boolean showRegionIds() {
        return this.showRegionIds.get();
    }

    public boolean showLegend() {
        return this.showLegend.get();
    }

    public boolean showCoordinates() {
        return this.showCoordinates.get();
    }

    public boolean hasData() {
        return !scannedChunks.isEmpty();
    }

    public Set<String> scannedChunks() {
        return new HashSet<>(scannedChunks);
    }

    public ColorSetting playerIndicatorColor() {
        return this.playerIndicatorColor;
    }
}
