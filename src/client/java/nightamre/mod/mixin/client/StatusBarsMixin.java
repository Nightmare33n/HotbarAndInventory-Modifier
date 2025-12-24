package nightamre.mod.mixin.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import nightamre.mod.SmallHotbarConfig;

@Mixin(InGameHud.class)
public class StatusBarsMixin {
	@Unique private boolean smallhotbar$statusScaled;
	@Unique private boolean smallhotbar$xpScaled;

	@Inject(method = "renderStatusBars", at = @At("HEAD"))
	private void smallhotbar$beginStatusScale(DrawContext context, CallbackInfo ci) {
		float scale = (float) SmallHotbarConfig.getStatusScale();
		float offsetX = (float) SmallHotbarConfig.getStatusOffsetX();
		float offsetY = (float) SmallHotbarConfig.getStatusOffsetY();
		if (Math.abs(scale - 1.0F) < 0.001F && Math.abs(offsetX) < 0.001F && Math.abs(offsetY) < 0.001F) {
			return;
		}
		MatrixStack matrices = context.getMatrices();
		matrices.push();
		float pivotX = context.getScaledWindowWidth() / 2.0F;
		float pivotY = context.getScaledWindowHeight() - 39.0F;
		matrices.translate(offsetX, offsetY, 0.0F);
		matrices.translate(pivotX, pivotY, 0.0F);
		matrices.scale(scale, scale, 1.0F);
		matrices.translate(-pivotX, -pivotY, 0.0F);
		this.smallhotbar$statusScaled = true;
	}

	@Inject(method = "renderStatusBars", at = @At("TAIL"))
	private void smallhotbar$endStatusScale(DrawContext context, CallbackInfo ci) {
		if (this.smallhotbar$statusScaled) {
			context.getMatrices().pop();
			this.smallhotbar$statusScaled = false;
		}
	}

	@Inject(method = "renderExperienceBar", at = @At("HEAD"))
	private void smallhotbar$beginXpScale(DrawContext context, int centerX, CallbackInfo ci) {
		float scale = (float) SmallHotbarConfig.getStatusScale();
		float offsetX = (float) SmallHotbarConfig.getXpOffsetX();
		float offsetY = (float) SmallHotbarConfig.getXpOffsetY();
		if (Math.abs(scale - 1.0F) < 0.001F && Math.abs(offsetX) < 0.001F && Math.abs(offsetY) < 0.001F) {
			return;
		}
		MatrixStack matrices = context.getMatrices();
		matrices.push();
		float pivotX = context.getScaledWindowWidth() / 2.0F;
		float pivotY = context.getScaledWindowHeight() - 28.0F;
		matrices.translate(offsetX, offsetY, 0.0F);
		matrices.translate(pivotX, pivotY, 0.0F);
		matrices.scale(scale, scale, 1.0F);
		matrices.translate(-pivotX, -pivotY, 0.0F);
		this.smallhotbar$xpScaled = true;
	}

	@Inject(method = "renderExperienceBar", at = @At("TAIL"))
	private void smallhotbar$endXpScale(DrawContext context, int centerX, CallbackInfo ci) {
		if (this.smallhotbar$xpScaled) {
			context.getMatrices().pop();
			this.smallhotbar$xpScaled = false;
		}
	}
}