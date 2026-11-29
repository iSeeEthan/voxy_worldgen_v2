package com.ethan.voxyworldgenv2.mixin;

import com.ethan.voxyworldgenv2.client.DebugRenderer;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

/**
 * Appends the Voxy WorldGen stats to the F3 debug screen.
 *
 * <p>On 1.21.1 the overlay builds a plain {@code List<String>} in {@code getGameInformation()},
 * so the mod appends its lines to that list on return.</p>
 */
@Mixin(DebugScreenOverlay.class)
public class DebugScreenOverlayMixin {

    @Inject(method = "getGameInformation", at = @At("RETURN"))
    private void voxyworldgenv2$appendStats(CallbackInfoReturnable<List<String>> cir) {
        DebugRenderer.appendTo(cir.getReturnValue());
    }
}
