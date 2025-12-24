package nightamre.mod;

import java.text.DecimalFormat;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

/**
 * Pantalla sencilla para ajustar escalas de hotbar e inventario.
 */
public class SmallHotbarConfigScreen extends Screen {
	private final Screen parent;

	public SmallHotbarConfigScreen(Screen parent) {
		super(Text.literal("Ajustes de SmallHotbar"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		super.init();
		int centerX = this.width / 2;
		int startY = this.height / 2 - 50;

		addDrawableChild(new ScaleSlider(centerX - 110, startY, 220, 20, 0.5D, 2.0D, SmallHotbarConfig.getHotbarScale(), ScaleType.HOTBAR));
		addDrawableChild(new ScaleSlider(centerX - 110, startY + 30, 220, 20, 0.5D, 2.0D, SmallHotbarConfig.getInventoryScale(), ScaleType.INVENTORY));

		addDrawableChild(ButtonWidget.builder(Text.literal("Restablecer"), button -> {
			SmallHotbarConfig.reset();
			client.setScreen(new SmallHotbarConfigScreen(parent));
		}).dimensions(centerX - 110, startY + 60, 220, 20).build());

		addDrawableChild(ButtonWidget.builder(Text.literal("Cerrar"), button -> close()).dimensions(centerX - 110, startY + 90, 220, 20).build());
	}

	@Override
	public void close() {
		if (client != null) {
			client.setScreen(parent);
		}
	}

	@Override
	public void render(DrawContext drawContext, int mouseX, int mouseY, float delta) {
		renderBackground(drawContext, mouseX, mouseY, delta);
		drawContext.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, this.height / 2 - 80, 0xFFFFFF);
		super.render(drawContext, mouseX, mouseY, delta);
	}

	private enum ScaleType {
		HOTBAR,
		INVENTORY
	}

	private static final class ScaleSlider extends SliderWidget {
		private static final DecimalFormat FORMAT = new DecimalFormat("0%");
		private final double min;
		private final double max;
		private final ScaleType type;

		private ScaleSlider(int x, int y, int width, int height, double min, double max, double currentValue, ScaleType type) {
			super(x, y, width, height, Text.empty(), normalize(min, max, currentValue));
			this.min = min;
			this.max = max;
			this.type = type;
			updateMessage();
		}

		@Override
		protected void updateMessage() {
			double scale = denormalize(min, max, this.value);
			String prefix = type == ScaleType.HOTBAR ? "Hotbar" : "Inventario";
			this.setMessage(Text.literal(prefix + ": " + FORMAT.format(scale)));
		}

		@Override
		protected void applyValue() {
			double scale = denormalize(min, max, this.value);
			if (type == ScaleType.HOTBAR) {
				SmallHotbarConfig.setHotbarScale(scale);
			} else {
				SmallHotbarConfig.setInventoryScale(scale);
			}
			SmallHotbarConfig.save();
		}

		private static double normalize(double min, double max, double value) {
			double clamped = Math.min(max, Math.max(min, value));
			return (clamped - min) / (max - min);
		}

		private static double denormalize(double min, double max, double value) {
			return min + value * (max - min);
		}
	}
}