package dev.playertracker;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Black themed editor: drag the tracker to move it, scroll to resize it. */
final class EditScreen extends Screen {
	private static final String[] NAMES = {"Icon", "Distance", "Arrow", "Coords", "Reset", "Done"};
	private static final int BW = 62;
	private static final int BH = 20;

	private boolean dragging;
	private double grabX;
	private double grabY;

	EditScreen() {
		super(Component.literal("Player Tracker"));
	}

	@Override
	public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
		g.fill(0, 0, width, height, 0xB0000000);
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
		super.render(g, mouseX, mouseY, delta);
		Config c = PlayerTracker.config;
		Hud.draw(g, true);

		// outline around the movable area
		int x = left();
		int y = top();
		int w = Math.round(Hud.width * c.scale);
		int h = Math.round(Hud.height * c.scale);
		outline(g, x - 2, y - 2, w + 4, h + 4, 0xFFFF2B45);

		g.drawCenteredString(font, "Drag to move  |  Scroll to resize  (" + Math.round(c.scale * 100) + "%)", width / 2, height - 46, 0xFFFFFFFF);

		boolean[] on = {c.icon, c.distance, c.arrow, c.coords, true, true};
		for (int i = 0; i < NAMES.length; i++) {
			int bx = buttonX(i);
			int by = height - 30;
			boolean hover = inside(mouseX, mouseY, bx, by, BW, BH);
			g.fill(bx, by, bx + BW, by + BH, hover ? 0xFF222222 : 0xFF000000);
			outline(g, bx, by, BW, BH, on[i] ? 0xFFFF2B45 : 0xFF555555);
			g.drawCenteredString(font, NAMES[i], bx + BW / 2, by + 6, on[i] ? 0xFFFFFFFF : 0xFF888888);
		}
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (event.button() != 0) return false;
		Config c = PlayerTracker.config;
		double mx = event.x();
		double my = event.y();

		for (int i = 0; i < NAMES.length; i++) {
			if (!inside(mx, my, buttonX(i), height - 30, BW, BH)) continue;
			switch (i) {
				case 0 -> c.icon = !c.icon;
				case 1 -> c.distance = !c.distance;
				case 2 -> c.arrow = !c.arrow;
				case 3 -> c.coords = !c.coords;
				case 4 -> {
					c.x = 0.02f;
					c.y = 0.05f;
					c.scale = 1f;
				}
				default -> onClose();
			}
			return true;
		}

		if (inside(mx, my, left(), top(), Math.round(Hud.width * c.scale), Math.round(Hud.height * c.scale))) {
			dragging = true;
			grabX = mx - left();
			grabY = my - top();
			return true;
		}
		return false;
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
		if (!dragging) return false;
		Config c = PlayerTracker.config;
		double maxX = Math.max(0, width - Hud.width * c.scale);
		double maxY = Math.max(0, height - Hud.height * c.scale);
		c.x = (float) (Math.max(0, Math.min(event.x() - grabX, maxX)) / width);
		c.y = (float) (Math.max(0, Math.min(event.y() - grabY, maxY)) / height);
		return true;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		dragging = false;
		return true;
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		Config c = PlayerTracker.config;
		c.scale = (float) Math.max(0.5, Math.min(3.0, c.scale + Math.signum(scrollY) * 0.1));
		return true;
	}

	@Override
	public void removed() {
		PlayerTracker.config.save();
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	private int left() {
		int max = width - Math.round(Hud.width * PlayerTracker.config.scale);
		return Math.max(0, Math.min(Math.round(PlayerTracker.config.x * width), max));
	}

	private int top() {
		int max = height - Math.round(Hud.height * PlayerTracker.config.scale);
		return Math.max(0, Math.min(Math.round(PlayerTracker.config.y * height), max));
	}

	private int buttonX(int i) {
		return width / 2 - (NAMES.length * (BW + 4)) / 2 + i * (BW + 4);
	}

	private static boolean inside(double mx, double my, int x, int y, int w, int h) {
		return mx >= x && mx < x + w && my >= y && my < y + h;
	}

	private static void outline(GuiGraphics g, int x, int y, int w, int h, int color) {
		g.fill(x, y, x + w, y + 1, color);
		g.fill(x, y + h - 1, x + w, y + h, color);
		g.fill(x, y, x + 1, y + h, color);
		g.fill(x + w - 1, y, x + w, y + h, color);
	}
}
