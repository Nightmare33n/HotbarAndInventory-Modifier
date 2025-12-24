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

	private static SmallHotbarConfig INSTANCE = new SmallHotbarConfig();

	private double hotbarScale = 1.0D;
	private double inventoryScale = 1.0D;

	public static void load() {
		if (!Files.exists(CONFIG_PATH)) {
			save();
			return;
		}
		try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
			SmallHotbarConfig loaded = GSON.fromJson(reader, SmallHotbarConfig.class);
			if (loaded != null) {
				INSTANCE.hotbarScale = clamp(loaded.hotbarScale);
				INSTANCE.inventoryScale = clamp(loaded.inventoryScale);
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

	public static void setHotbarScale(double value) {
		INSTANCE.hotbarScale = clamp(value);
	}

	public static void setInventoryScale(double value) {
		INSTANCE.inventoryScale = clamp(value);
	}

	public static void reset() {
		INSTANCE.hotbarScale = 1.0D;
		INSTANCE.inventoryScale = 1.0D;
		save();
	}

	public static String formatPercent(double value) {
		DecimalFormat format = new DecimalFormat("0%");
		return format.format(value);
	}

	private static double clamp(double value) {
		return Math.min(MAX_SCALE, Math.max(MIN_SCALE, value));
	}
}