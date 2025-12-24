package nightamre.mod.mixin.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import nightamre.mod.SmallHotbarConfig;

@Mixin(InGameHud.class)
public class CrosshairMixin {
	@Unique private boolean smallhotbar$scaled;

	@Inject(method = "renderCrosshair", at = @At("HEAD"))
	private void smallhotbar$beginScaleCrosshair(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
		float scale = (float) SmallHotbarConfig.getCrosshairScale();
		float offsetX = (float) SmallHotbarConfig.getCrosshairOffsetX();
		float offsetY = (float) SmallHotbarConfig.getCrosshairOffsetY();
		if (Math.abs(scale - 1.0F) < 0.001F && Math.abs(offsetX) < 0.001F && Math.abs(offsetY) < 0.001F) {
			return;
		}
		MatrixStack matrices = context.getMatrices();
		matrices.push();
		float pivotX = context.getScaledWindowWidth() / 2.0F;
		float pivotY = context.getScaledWindowHeight() / 2.0F;
		matrices.translate(offsetX, offsetY, 0.0F);
		matrices.translate(pivotX, pivotY, 0.0F);
		matrices.scale(scale, scale, 1.0F);
		matrices.translate(-pivotX, -pivotY, 0.0F);
		this.smallhotbar$scaled = true;
	}

	@Inject(method = "renderCrosshair", at = @At("TAIL"))
	private void smallhotbar$endScaleCrosshair(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
		if (this.smallhotbar$scaled) {
			context.getMatrices().pop();
			this.smallhotbar$scaled = false;
		}
	}
}