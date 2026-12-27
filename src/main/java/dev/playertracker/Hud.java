package dev.playertracker;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Draws the icon and text with no background box. */
final class Hud {
	private static final Identifier ICON = Identifier.fromNamespaceAndPath("playertracker", "textures/gui/icon.png");
	private static final String[] ARROWS = {"↑", "↗", "→", "↘", "↓", "↙", "←", "↖"};
	private static final int ICON_SIZE = 24;
	private static final int LINE = 11;

	/** Size at scale 1, updated on each draw. Used by the editor for dragging. */
	static int width = 100;
	static int height = 40;

	static void draw(GuiGraphics g, boolean preview) {
		Minecraft mc = Minecraft.getInstance();
		Config c = PlayerTracker.config;
		List<String> lines;
		if (mc.player != null && mc.level != null) {
			lines = lines(mc, c);
		} else if (preview) {
			lines = sample(c);
		} else {
			return;
		}

		int textTop = c.icon ? ICON_SIZE + 2 : LINE + 2;
		int w = 90;
		for (String s : lines) w = Math.max(w, mc.font.width(s));
		width = w;
		height = textTop + lines.size() * LINE;

		int px = Math.round(c.x * g.guiWidth());
		int py = Math.round(c.y * g.guiHeight());
		px = Math.max(0, Math.min(px, g.guiWidth() - Math.round(width * c.scale)));
		py = Math.max(0, Math.min(py, g.guiHeight() - Math.round(height * c.scale)));

		g.pose().pushMatrix();
		g.pose().translate(px, py);
		g.pose().scale(c.scale, c.scale);
		int titleX = 0;
		if (c.icon) {
			g.blit(RenderPipelines.GUI_TEXTURED, ICON, 0, 0, 0f, 0f, ICON_SIZE, ICON_SIZE, 128, 128, 128, 128);
			titleX = ICON_SIZE + 4;
		}
		g.drawString(mc.font, "PLAYER TRACKER", titleX, c.icon ? 8 : 0, c.titleColor, true);
		for (int i = 0; i < lines.size(); i++) {
			g.drawString(mc.font, lines.get(i), 0, textTop + i * LINE, c.textColor, true);
		}
		g.pose().popMatrix();
	}

	private static List<String> lines(Minecraft mc, Config c) {
		Player me = mc.player;
		List<Player> others = new ArrayList<>();
		for (Player p : mc.level.players()) {
			// Players the game hides from you stay hidden here too.
			if (p != me && !p.isSpectator() && !p.isInvisible()) others.add(p);
		}
		others.sort(Comparator.comparingDouble((Player p) -> me.distanceTo(p)));

		List<String> out = new ArrayList<>();
		if (!others.isEmpty()) {
			// Details for the nearest player only; the rest are just counted.
			Player p = others.get(0);
			out.add(p.getName().getString()
					+ (c.distance ? "  " + Math.round(me.distanceTo(p)) + "m" : "")
					+ (c.arrow ? " " + arrow(me, p) : ""));
			if (c.coords) {
				out.add("XYZ: " + p.getBlockX() + ", " + p.getBlockY() + ", " + p.getBlockZ());
			}
		}
		out.add(countLine(others.size() - 1));
		return out;
	}

	private static String countLine(int more) {
		if (more <= 0) return "No more players";
		return "+" + more + (more == 1 ? " more player" : " more players");
	}

	/** Example text for the settings screen when no world is open. */
	private static List<String> sample(Config c) {
		List<String> out = new ArrayList<>();
		out.add("Steve" + (c.distance ? "  12m" : "") + (c.arrow ? " ↗" : ""));
		if (c.coords) out.add("XYZ: 100, 64, -20");
		out.add(countLine(2));
		return out;
	}

	/** Arrow relative to where you are looking. Yaw 0 is +Z. */
	private static String arrow(Player me, Player other) {
		double target = Math.toDegrees(Math.atan2(-(other.getX() - me.getX()), other.getZ() - me.getZ()));
		double turn = ((target - me.getYRot()) % 360 + 360) % 360;
		return ARROWS[(int) Math.round(turn / 45) % 8];
	}
}
