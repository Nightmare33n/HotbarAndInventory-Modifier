package nightamre.mod;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.DecimalFormat;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;

import net.fabricmc.loader.api.FabricLoader;

/**
 * Configuración simple en disco para los factores de escala.
 */
public final class SmallHotbarConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("smallhotbar.json");
	private static final double MIN_SCALE = 0.5D;
	private static final double MAX_SCALE = 2.0D;
	private static final double MIN_OFFSET = -200.0D;
	private static final double MAX_OFFSET = 200.0D;

	private static SmallHotbarConfig INSTANCE = new SmallHotbarConfig();

	private double hotbarScale = 1.0D;
	private double statusScale = 1.0D;
	private double crosshairScale = 1.0D;
	private double inventoryScale = 1.0D;

	private double hotbarOffsetX = 0.0D;
	private double hotbarOffsetY = 0.0D;
	private double statusOffsetX = 0.0D;
	private double statusOffsetY = 0.0D;
	private double xpOffsetX = 0.0D;
	private double xpOffsetY = 0.0D;
	private double crosshairOffsetX = 0.0D;
	private double crosshairOffsetY = 0.0D;
	private double inventoryOffsetX = 0.0D;
	private double inventoryOffsetY = 0.0D;

	public static void load() {
		if (!Files.exists(CONFIG_PATH)) {
			save();
			return;
		}
		try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
			SmallHotbarConfig loaded = GSON.fromJson(reader, SmallHotbarConfig.class);
			if (loaded != null) {
				INSTANCE.hotbarScale = clamp(loaded.hotbarScale);
				INSTANCE.statusScale = clamp(loaded.statusScale);
				INSTANCE.crosshairScale = clamp(loaded.crosshairScale);
				INSTANCE.inventoryScale = clamp(loaded.inventoryScale);
				INSTANCE.hotbarOffsetX = clampOffset(loaded.hotbarOffsetX);
				INSTANCE.hotbarOffsetY = clampOffset(loaded.hotbarOffsetY);
				INSTANCE.statusOffsetX = clampOffset(loaded.statusOffsetX);
				INSTANCE.statusOffsetY = clampOffset(loaded.statusOffsetY);
				INSTANCE.xpOffsetX = clampOffset(loaded.xpOffsetX);
				INSTANCE.xpOffsetY = clampOffset(loaded.xpOffsetY);
				INSTANCE.crosshairOffsetX = clampOffset(loaded.crosshairOffsetX);
				INSTANCE.crosshairOffsetY = clampOffset(loaded.crosshairOffsetY);
				INSTANCE.inventoryOffsetX = clampOffset(loaded.inventoryOffsetX);
				INSTANCE.inventoryOffsetY = clampOffset(loaded.inventoryOffsetY);
			}
		} catch (IOException | JsonSyntaxException e) {
			SmallHotbar.LOGGER.warn("No se pudo cargar la configuración, se usarán valores por defecto", e);
			save();
		}
	}

	public static void save() {
		try {
			Files.createDirectories(CONFIG_PATH.getParent());
			try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
				GSON.toJson(INSTANCE, writer);
			}
		} catch (IOException e) {
			SmallHotbar.LOGGER.error("No se pudo guardar la configuración", e);
		}
	}

	public static double getHotbarScale() {
		return INSTANCE.hotbarScale;
	}

	public static double getInventoryScale() {
		return INSTANCE.inventoryScale;
	}

	public static double getStatusScale() { return INSTANCE.statusScale; }
	public static double getCrosshairScale() { return INSTANCE.crosshairScale; }
	public static double getHotbarOffsetX() { return INSTANCE.hotbarOffsetX; }
	public static double getHotbarOffsetY() { return INSTANCE.hotbarOffsetY; }
	public static double getStatusOffsetX() { return INSTANCE.statusOffsetX; }
	public static double getStatusOffsetY() { return INSTANCE.statusOffsetY; }
	public static double getXpOffsetX() { return INSTANCE.xpOffsetX; }
	public static double getXpOffsetY() { return INSTANCE.xpOffsetY; }
	public static double getCrosshairOffsetX() { return INSTANCE.crosshairOffsetX; }
	public static double getCrosshairOffsetY() { return INSTANCE.crosshairOffsetY; }
	public static double getInventoryOffsetX() { return INSTANCE.inventoryOffsetX; }
	public static double getInventoryOffsetY() { return INSTANCE.inventoryOffsetY; }

	public static void setHotbarScale(double value) {
		INSTANCE.hotbarScale = clamp(value);
	}

	public static void setInventoryScale(double value) { INSTANCE.inventoryScale = clamp(value); }
	public static void setStatusScale(double value) { INSTANCE.statusScale = clamp(value); }
	public static void setCrosshairScale(double value) { INSTANCE.crosshairScale = clamp(value); }
	public static void setHotbarOffsetX(double value) { INSTANCE.hotbarOffsetX = clampOffset(value); }
	public static void setHotbarOffsetY(double value) { INSTANCE.hotbarOffsetY = clampOffset(value); }
	public static void setStatusOffsetX(double value) { INSTANCE.statusOffsetX = clampOffset(value); }
	public static void setStatusOffsetY(double value) { INSTANCE.statusOffsetY = clampOffset(value); }
	public static void setXpOffsetX(double value) { INSTANCE.xpOffsetX = clampOffset(value); }
	public static void setXpOffsetY(double value) { INSTANCE.xpOffsetY = clampOffset(value); }
	public static void setCrosshairOffsetX(double value) { INSTANCE.crosshairOffsetX = clampOffset(value); }
	public static void setCrosshairOffsetY(double value) { INSTANCE.crosshairOffsetY = clampOffset(value); }
	public static void setInventoryOffsetX(double value) { INSTANCE.inventoryOffsetX = clampOffset(value); }
	public static void setInventoryOffsetY(double value) { INSTANCE.inventoryOffsetY = clampOffset(value); }

	public static void reset() {
		INSTANCE.hotbarScale = 1.0D;
		INSTANCE.inventoryScale = 1.0D;
		INSTANCE.crosshairScale = 1.0D;
		INSTANCE.statusScale = 1.0D;
		INSTANCE.hotbarOffsetX = 0.0D;
		INSTANCE.hotbarOffsetY = 0.0D;
		INSTANCE.statusOffsetX = 0.0D;
		INSTANCE.statusOffsetY = 0.0D;
		INSTANCE.xpOffsetX = 0.0D;
		INSTANCE.xpOffsetY = 0.0D;
		INSTANCE.crosshairOffsetX = 0.0D;
		INSTANCE.crosshairOffsetY = 0.0D;
		INSTANCE.inventoryOffsetX = 0.0D;
		INSTANCE.inventoryOffsetY = 0.0D;
		save();
	}

	public static String formatPercent(double value) {
		DecimalFormat format = new DecimalFormat("0%");
		return format.format(value);
	}

	private static double clamp(double value) {
		return Math.min(MAX_SCALE, Math.max(MIN_SCALE, value));
	}

	private static double clampOffset(double value) {
		return Math.min(MAX_OFFSET, Math.max(MIN_OFFSET, value));
	}
}