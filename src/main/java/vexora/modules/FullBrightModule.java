package vexora.modules;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import vexora.core.Category;
import vexora.core.Module;

public class FullBrightModule extends Module {
    private StatusEffectInstance own;

    public FullBrightModule() { super("FullBright", Category.VISUAL, true); }

    @Override
    public void onTick(MinecraftClient mc) {
        if (mc.player != null && !mc.player.hasStatusEffect(StatusEffects.NIGHT_VISION)) {
            StatusEffectInstance effect = new StatusEffectInstance(StatusEffects.NIGHT_VISION, -1, 0, false, false, false);
            if (mc.player.addStatusEffect(effect)) own = effect;
        }
    }

    @Override
    protected void onDisable(MinecraftClient mc) {
        if (own != null && mc.player != null) {
            StatusEffectInstance current = mc.player.getStatusEffect(StatusEffects.NIGHT_VISION);
            // Remove only our own untouched instance, never one from a potion, beacon or command.
            if (current == own && current.isInfinite() && current.getAmplifier() == 0 && !current.shouldShowIcon()) {
                mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
            }
        }
        own = null;
    }
}
