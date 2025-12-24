package nightamre.mod;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

/**
 * Editor visual: arrastra para mover, rueda para escalar cada elemento.
 */
public class SmallHotbarConfigScreen extends Screen {
	private final Screen parent;
	private Element hovered;
	private Element dragging;
	private double dragDx;
	private double dragDy;

	private final List<Element> elements = new ArrayList<>();

	public SmallHotbarConfigScreen(Screen parent) {
		super(Text.literal("Editor HUD SmallHotbar"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		elements.clear();
		elements.add(new Element(ElementType.HOTBAR, 182, 22, 0x8034a1eb));
		elements.add(new Element(ElementType.STATUS, 81, 18, 0x80e36464));
		elements.add(new Element(ElementType.XP, 182, 10, 0x8075c17b));
		elements.add(new Element(ElementType.CROSSHAIR, 16, 16, 0x80999999));
		elements.add(new Element(ElementType.INVENTORY, 176, 166, 0x806b5bd6));

		int centerX = this.width / 2;
		int bottomY = this.height - 30;
		addScaleSliders();
		addDrawableChild(ButtonWidget.builder(Text.literal("Restablecer todo"), b -> {
			SmallHotbarConfig.reset();
			SmallHotbarConfig.save();
			init();
		}).dimensions(centerX - 160, bottomY, 150, 20).build());
		addDrawableChild(ButtonWidget.builder(Text.literal("Cerrar"), b -> close()).dimensions(centerX + 10, bottomY, 150, 20).build());
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		this.hovered = findElement(mouseX, mouseY);
		if (hovered != null) {
			if (button == 0) { // arrastrar
				dragging = hovered;
				dragDx = mouseX - hovered.anchorX;
				dragDy = mouseY - hovered.anchorY;
				return true;
			}
			if (button == 2) { // click medio reset elemento
				resetElement(hovered.type);
				SmallHotbarConfig.save();
				return true;
			}
		}
		return super.mouseClicked(mouseX, mouseY, button);
	}

	@Override
	public boolean mouseReleased(double mouseX, double mouseY, int button) {
		if (dragging != null) {
			dragging = null;
			SmallHotbarConfig.save();
			return true;
		}
		return super.mouseReleased(mouseX, mouseY, button);
	}

	@Override
	public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
		if (dragging != null && button == 0) {
			updateOffset(dragging.type, mouseX - dragDx, mouseY - dragDy);
			return true;
		}
		return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
		Element target = findElement(mouseX, mouseY);
		if (target != null) {
			adjustScale(target.type, verticalAmount * 0.05D);
			SmallHotbarConfig.save();
			return true;
		}
		return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		renderBackground(context, mouseX, mouseY, delta);
		context.fill(10, 10, this.width - 10, 48, 0x60000000);
		context.drawText(this.textRenderer, "Arrastra para mover. Rueda para cambiar tamano. Click medio resetea.", 20, 18, 0xFFFFFF, false);
		context.drawText(this.textRenderer, "Sliders arriba derecha ajustan escala. Tecla J abre/cierra.", 20, 32, 0xCCCCCC, false);

		this.hovered = findElement(mouseX, mouseY);
		for (Element e : elements) {
			drawElement(context, e, mouseX, mouseY);
		}
		super.render(context, mouseX, mouseY, delta);
	}

	@Override
	public void close() {
		if (this.client != null) {
			this.client.setScreen(parent);
		}
	}

	private void drawElement(DrawContext context, Element element, int mouseX, int mouseY) {
		double baseX = element.baseX(this.width);
		double baseY = element.baseY(this.height);
		double offsetX = getOffsetX(element.type);
		double offsetY = getOffsetY(element.type);
		double scale = getScale(element.type);

		double pivotX = baseX + offsetX;
		double pivotY = baseY + offsetY;
		double boxW = element.baseWidth * scale;
		double boxH = element.baseHeight * scale;
		double x1 = pivotX - boxW / 2.0D;
		double y1 = pivotY - boxH / 2.0D;
		double x2 = pivotX + boxW / 2.0D;
		double y2 = pivotY + boxH / 2.0D;

		element.anchorX = pivotX;
		element.anchorY = pivotY;

		int color = element.color;
		boolean isHovered = hovered == element;
		if (isHovered) {
			color = color | 0x40FFFFFF;
		}
		context.fill((int)x1, (int)y1, (int)x2, (int)y2, color);
		context.drawBorder((int)x1, (int)y1, (int)(x2 - x1), (int)(y2 - y1), isHovered ? 0xFFFFFFFF : 0xFFAAAAAA);
		String label = element.type.display + " " + SmallHotbarConfig.formatPercent(scale);
		context.drawCenteredTextWithShadow(this.textRenderer, label, (int)pivotX, (int)(y1 - 10), 0xFFFFFF);
	}

	private void adjustScale(ElementType type, double delta) {
		double scale = getScale(type) + delta;
		switch (type) {
			case HOTBAR -> SmallHotbarConfig.setHotbarScale(scale);
			case STATUS, XP -> SmallHotbarConfig.setStatusScale(scale);
			case CROSSHAIR -> SmallHotbarConfig.setCrosshairScale(scale);
			case INVENTORY -> SmallHotbarConfig.setInventoryScale(scale);
		}
	}

	private void updateOffset(ElementType type, double anchorX, double anchorY) {
		double baseX = Element.baseX(type, this.width);
		double baseY = Element.baseY(type, this.height);
		double newOffsetX = anchorX - baseX;
		double newOffsetY = anchorY - baseY;
		switch (type) {
			case HOTBAR -> { SmallHotbarConfig.setHotbarOffsetX(newOffsetX); SmallHotbarConfig.setHotbarOffsetY(newOffsetY); }
			case STATUS -> { SmallHotbarConfig.setStatusOffsetX(newOffsetX); SmallHotbarConfig.setStatusOffsetY(newOffsetY); }
			case XP -> { SmallHotbarConfig.setXpOffsetX(newOffsetX); SmallHotbarConfig.setXpOffsetY(newOffsetY); }
			case CROSSHAIR -> { SmallHotbarConfig.setCrosshairOffsetX(newOffsetX); SmallHotbarConfig.setCrosshairOffsetY(newOffsetY); }
			case INVENTORY -> { SmallHotbarConfig.setInventoryOffsetX(newOffsetX); SmallHotbarConfig.setInventoryOffsetY(newOffsetY); }
		}
	}

	private void resetElement(ElementType type) {
		switch (type) {
			case HOTBAR -> { SmallHotbarConfig.setHotbarOffsetX(0); SmallHotbarConfig.setHotbarOffsetY(0); SmallHotbarConfig.setHotbarScale(1); }
			case STATUS -> { SmallHotbarConfig.setStatusOffsetX(0); SmallHotbarConfig.setStatusOffsetY(0); SmallHotbarConfig.setStatusScale(1); }
			case XP -> { SmallHotbarConfig.setXpOffsetX(0); SmallHotbarConfig.setXpOffsetY(0); SmallHotbarConfig.setStatusScale(1); }
			case CROSSHAIR -> { SmallHotbarConfig.setCrosshairOffsetX(0); SmallHotbarConfig.setCrosshairOffsetY(0); SmallHotbarConfig.setCrosshairScale(1); }
			case INVENTORY -> { SmallHotbarConfig.setInventoryOffsetX(0); SmallHotbarConfig.setInventoryOffsetY(0); SmallHotbarConfig.setInventoryScale(1); }
		}
	}

	private Element findElement(double mouseX, double mouseY) {
		for (Element e : elements) {
			double baseX = e.baseX(this.width);
			double baseY = e.baseY(this.height);
			double pivotX = baseX + getOffsetX(e.type);
			double pivotY = baseY + getOffsetY(e.type);
			double boxW = e.baseWidth * getScale(e.type);
			double boxH = e.baseHeight * getScale(e.type);
			double x1 = pivotX - boxW / 2.0D;
			double y1 = pivotY - boxH / 2.0D;
			double x2 = pivotX + boxW / 2.0D;
			double y2 = pivotY + boxH / 2.0D;
			if (mouseX >= x1 && mouseX <= x2 && mouseY >= y1 && mouseY <= y2) {
				return e;
			}
		}
		return null;
	}

	private double getScale(ElementType type) {
		return switch (type) {
			case HOTBAR -> SmallHotbarConfig.getHotbarScale();
			case STATUS, XP -> SmallHotbarConfig.getStatusScale();
			case CROSSHAIR -> SmallHotbarConfig.getCrosshairScale();
			case INVENTORY -> SmallHotbarConfig.getInventoryScale();
		};
	}

	private void addScaleSliders() {
		int sliderX = this.width - 160;
		int sliderY = 10;
		int spacing = 22;
		addDrawableChild(new ScaleSlider(sliderX, sliderY, 150, 20, ElementType.HOTBAR));
		addDrawableChild(new ScaleSlider(sliderX, sliderY + spacing, 150, 20, ElementType.STATUS));
		addDrawableChild(new ScaleSlider(sliderX, sliderY + spacing * 2, 150, 20, ElementType.CROSSHAIR));
		addDrawableChild(new ScaleSlider(sliderX, sliderY + spacing * 3, 150, 20, ElementType.INVENTORY));
	}

	private double getOffsetX(ElementType type) {
		return switch (type) {
			case HOTBAR -> SmallHotbarConfig.getHotbarOffsetX();
			case STATUS -> SmallHotbarConfig.getStatusOffsetX();
			case XP -> SmallHotbarConfig.getXpOffsetX();
			case CROSSHAIR -> SmallHotbarConfig.getCrosshairOffsetX();
			case INVENTORY -> SmallHotbarConfig.getInventoryOffsetX();
		};
	}

	private double getOffsetY(ElementType type) {
		return switch (type) {
			case HOTBAR -> SmallHotbarConfig.getHotbarOffsetY();
			case STATUS -> SmallHotbarConfig.getStatusOffsetY();
			case XP -> SmallHotbarConfig.getXpOffsetY();
			case CROSSHAIR -> SmallHotbarConfig.getCrosshairOffsetY();
			case INVENTORY -> SmallHotbarConfig.getInventoryOffsetY();
		};
	}

	private static final class Element {
		final ElementType type;
		final int baseWidth;
		final int baseHeight;
		final int color;
		double anchorX;
		double anchorY;

		Element(ElementType type, int baseWidth, int baseHeight, int color) {
			this.type = type;
			this.baseWidth = baseWidth;
			this.baseHeight = baseHeight;
			this.color = color;
		}

		double baseX(int screenWidth) { return baseX(type, screenWidth); }
		double baseY(int screenHeight) { return baseY(type, screenHeight); }

		static double baseX(ElementType type, int w) {
			return switch (type) {
				case HOTBAR, STATUS, XP, CROSSHAIR, INVENTORY -> w / 2.0D;
			};
		}

		static double baseY(ElementType type, int h) {
			return switch (type) {
				case HOTBAR -> h - 22.0D;
				case STATUS -> h - 39.0D;
				case XP -> h - 28.0D;
				case CROSSHAIR, INVENTORY -> h / 2.0D;
			};
		}
	}

	private enum ElementType {
		HOTBAR("Hotbar"),
		STATUS("Vida/Hambre"),
		XP("Barra XP"),
		CROSSHAIR("Crosshair"),
		INVENTORY("Inventario");

		final String display;
		ElementType(String display) { this.display = display; }
	}

	private final class ScaleSlider extends SliderWidget {
		private static final double MIN = 0.5D;
		private static final double MAX = 2.0D;
		private final ElementType type;

		private ScaleSlider(int x, int y, int width, int height, ElementType type) {
			super(x, y, width, height, Text.empty(), normalize(initialScale(type)));
			this.type = type;
			updateMessage();
		}

		@Override
		protected void updateMessage() {
			double scale = denormalize(this.value);
			this.setMessage(Text.literal(labelFor(type) + " " + SmallHotbarConfig.formatPercent(scale)));
		}

		@Override
		protected void applyValue() {
			double scale = denormalize(this.value);
			adjustScale(type, scale - getScale(type));
			SmallHotbarConfig.save();
		}

		private static double normalize(double value) {
			double clamped = Math.max(MIN, Math.min(MAX, value));
			return (clamped - MIN) / (MAX - MIN);
		}

		private static double denormalize(double value) {
			return MIN + value * (MAX - MIN);
		}

		private String labelFor(ElementType type) {
			return switch (type) {
				case HOTBAR -> "Hotbar";
				case STATUS -> "Vida/Hambre";
				case XP -> "XP";
				case CROSSHAIR -> "Crosshair";
				case INVENTORY -> "Inventario";
			};
		}

		private static double initialScale(ElementType type) {
			return switch (type) {
				case HOTBAR -> SmallHotbarConfig.getHotbarScale();
				case STATUS, XP -> SmallHotbarConfig.getStatusScale();
				case CROSSHAIR -> SmallHotbarConfig.getCrosshairScale();
				case INVENTORY -> SmallHotbarConfig.getInventoryScale();
			};
		}
	}
}