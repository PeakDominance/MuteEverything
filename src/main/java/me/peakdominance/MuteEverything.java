package me.peakdominance;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;

import net.minecraft.sounds.SoundSource;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;

public class MuteEverything implements ModInitializer {
    public static final String MOD_ID = "mute-everything";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public double lastVolume;

    @Override
    public void onInitialize() {
        KeyMapping keybind = KeyBindingHelper.registerKeyBinding(new KeyMapping("muteeverything.mute", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, "Mute Everything"));
        ClientTickEvents.START_CLIENT_TICK.register((minecraft) -> {
            if (keybind.consumeClick()) {
                SoundSource src = Arrays.stream(SoundSource.values()).findFirst().orElse(null);
                if (src != null) {
                    if (minecraft.options.getSoundSourceVolume(src) != 0.0D) {
                        lastVolume = minecraft.options.getSoundSourceVolume(src);
                        minecraft.options.getSoundSourceOptionInstance(src).set(0.0D);
                        minecraft.gui.setOverlayMessage(Component.literal(String.format("Game muted. Saved volume: %,.2f", lastVolume)), false);
                    } else {
                        lastVolume = lastVolume == 0.0D ? 1.0D : lastVolume;
                        minecraft.options.getSoundSourceOptionInstance(src).set(lastVolume);
                        minecraft.gui.setOverlayMessage(Component.literal(String.format("Game unmuted. Volume: %,.2f", lastVolume)),false);
                        lastVolume = 0.0D;
                    }
                }
            }
        });

        LOGGER.info("Mute Everything loaded!");
    }
}
