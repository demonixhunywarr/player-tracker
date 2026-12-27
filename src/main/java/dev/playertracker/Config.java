package dev.playertracker;

import com.google.gson.Gson;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Saved settings. Position is a fraction of the screen, so it survives window resizing. */
public class Config {
	public float x = 0.02f;
	public float y = 0.05f;
	public float scale = 1.0f;
	public boolean visible = true;
	public boolean icon = true;
	public boolean distance = true;
	public boolean arrow = true;
	public boolean coords = true;
	public int titleColor = 0xFFFF2B45;
	public int textColor = 0xFFFFFFFF;

	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("playertracker.json");

	static Config load() {
		try {
			if (Files.exists(FILE)) {
				Config c = new Gson().fromJson(Files.readString(FILE), Config.class);
				if (c != null) return c;
			}
		} catch (IOException | RuntimeException e) {
			System.err.println("[PlayerTracker] Could not read config: " + e.getMessage());
		}
		return new Config();
	}

	void save() {
		try {
			Files.writeString(FILE, new Gson().toJson(this));
		} catch (IOException e) {
			System.err.println("[PlayerTracker] Could not save config: " + e.getMessage());
		}
	}
}
