package nightamre.mod.mixin.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import nightamre.mod.SmallHotbarConfig;

@Mixin(InventoryScreen.class)
public class InventoryScreenMixin {

	@Unique
	private boolean smallhotbar$scaled;

	@Inject(method = "render", at = @At("HEAD"))
	private void smallhotbar$beginScaleInventory(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
		float scale = (float) SmallHotbarConfig.getInventoryScale();
		if (Math.abs(scale - 1.0F) < 0.001F) {
			return;
		}
		MatrixStack matrices = context.getMatrices();
		matrices.push();
		float pivotX = (float) (context.getScaledWindowWidth() / 2.0F + SmallHotbarConfig.getInventoryOffsetX());
		float pivotY = (float) (context.getScaledWindowHeight() / 2.0F + SmallHotbarConfig.getInventoryOffsetY());
		matrices.translate(pivotX, pivotY, 0.0F);
		matrices.scale(scale, scale, 1.0F);
		matrices.translate(-pivotX, -pivotY, 0.0F);
		this.smallhotbar$scaled = true;
	}

	@Inject(method = "render", at = @At("RETURN"))
	private void smallhotbar$endScaleInventory(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
		if (this.smallhotbar$scaled) {
			context.getMatrices().pop();
			this.smallhotbar$scaled = false;
		}
	}
}