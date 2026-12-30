package me.cliente.mixin;

import me.cliente.Config;
import me.cliente.AlfaClient;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public class CameraMixin {
    // require = 0: si el método cambia, el zoom no funciona pero el juego no se cierra
    @Inject(method = "calculateFov", at = @At("RETURN"), cancellable = true, require = 0)
    private void zoom(CallbackInfoReturnable<Float> cir) {
        if (Config.on("Zoom") && AlfaClient.zoom != null && AlfaClient.zoom.isDown()) {
            cir.setReturnValue(cir.getReturnValue() / 4f);
        }
    }
}
