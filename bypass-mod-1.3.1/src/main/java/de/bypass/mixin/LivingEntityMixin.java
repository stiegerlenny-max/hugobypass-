package de.bypass.mixin;

import de.bypass.Cfg;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Slow Swing: verlaengert nur bei dir (clientseitig, nur die Optik) die Dauer der Schwung-Animation. */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Inject(method = "getCurrentSwingDuration", at = @At("RETURN"), cancellable = true, require = 0)
    private void bypass$slowSwing(CallbackInfoReturnable<Integer> cir) {
        if (Cfg.swingOn && (Object) this == Minecraft.getInstance().player) {
            cir.setReturnValue(Math.max(1, Math.round(cir.getReturnValue() * (float) Cfg.swingFactor)));
        }
    }
}
