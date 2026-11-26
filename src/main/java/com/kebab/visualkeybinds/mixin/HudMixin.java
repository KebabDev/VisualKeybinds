package com.kebab.visualkeybinds.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Hud.class)
public abstract class HudMixin {
    private static final int LABEL_COLOR = 0xFFFFFFFF;
    private static final float MAX_LABEL_WIDTH = 16.0F;

    @Inject(method = "extractItemHotbar", at = @At("TAIL"))
    private void visualkeybinds$drawHotbarKeybinds(GuiGraphicsExtractor graphics,
                                                   DeltaTracker deltaTracker,
                                                   CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return;
        }

        Font font = minecraft.font;
        KeyMapping[] hotbarKeybinds = minecraft.options.keyHotbarSlots;
        int center = graphics.guiWidth() / 2;
        int top = graphics.guiHeight() - 20;

        for (int slot = 0; slot < 9; slot++) {
            KeyMapping keybind = hotbarKeybinds[slot];
            Component translatedLabel = keybind.getTranslatedKeyMessage();
            InputConstants.Key boundKey = ((KeyMappingAccessor) keybind).visualkeybinds$getBoundKey();
            Component label = boundKey.getType() == InputConstants.Type.MOUSE
                    ? Component.literal("M" + boundKey.getValue()).withStyle(translatedLabel.getStyle())
                    : translatedLabel;
            int labelWidth = font.width(label);
            if (labelWidth == 0) {
                continue;
            }

            float scaleX = Math.min(1.0F, MAX_LABEL_WIDTH / labelWidth);
            int right = center - 91 + slot * 20 + 19;

            graphics.pose().pushMatrix();
            graphics.pose().translate(right, top);
            graphics.pose().scale(scaleX, 1.0F);
            graphics.text(font, label, -labelWidth, 0, LABEL_COLOR, true);
            graphics.pose().popMatrix();
        }
    }
}
