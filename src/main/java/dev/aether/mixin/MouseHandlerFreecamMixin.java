package dev.aether.mixin;

import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({MouseHandler.class})
public abstract class MouseHandlerFreecamMixin {
   @Inject(
      method = {"onScroll(JDD)V"},
      at = {@At("TAIL")}
   )
   private void aetherclient$freecamMouse(long windowHandle, double mouseX, double scrollDelta, CallbackInfo ci) {
      // Freecam mouse look stub - Anubis-internal API disabled
   }
}
