package dev.aether.module.impl;

import dev.aether.module.Module;
import dev.aether.module.Category;
import dev.aether.settings.BooleanSetting;
import dev.aether.settings.ModeSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

public class NameProtectModule extends Module {
    public final BooleanSetting selfOnly = this.addSetting(new BooleanSetting("Self Only", "Self Only", false));
    private final ModeSetting others = this.addSetting(new ModeSetting("Others", "Others", "Keep", "Keep", "Same Label", "Numbered"));
    private final ModeSetting othersLabel = this.addSetting(new ModeSetting("Others Label", "Others Label", "Player", "Player", "Anonymous", "Unknown"));

    public NameProtectModule() {
        super("name-protect", "Shows aliases instead of player names on your screen.", Category.MISC);
    }

    @Override
    public void onTick() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null) {
            return;
        }
        // Name protect logic stub - core name replacement functionality
        // preserved as module registration; detailed name matching disabled
    }

    public String getOthers() {
        return this.others.get();
    }

    public net.minecraft.network.chat.Component censorChat(net.minecraft.network.chat.Component component) {
        return component;
    }

    public String getOthersLabel() {
        return this.othersLabel.get();
    }
}
