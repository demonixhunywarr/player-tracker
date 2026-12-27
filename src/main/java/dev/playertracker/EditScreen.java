package dev.playertracker;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Black themed editor: drag the tracker to move it, scroll to resize it. */
final class EditScreen extends Screen {
	private static final String[] NAMES = {
		"Size -", "Size +", "Corner", "Reset",
		"Title color", "Text color", "Icon", "Show/Hide",
		"Distance", "Arrow", "Coords", "Done"
	};
	private static final int[] COLORS = {
		0xFFFF2B45, 0xFFFFFFFF, 0xFF55FFFF, 0xFF55FF55, 0xFFFFFF55, 0xFFFFAA00, 0xFFFF55FF, 0xFF5599FF
	};
	private static final int BW = 74;
	private static final int BH = 20;

	private final Screen parent;
	private boolean dragging;
	private double grabX;
	private double grabY;
	private int corner;

	EditScreen(Screen parent) {
		super(Component.literal("Player Tracker"));
		this.parent = parent;
	}

	@Override
	public void onClose() {
		minecraft.setScreen(parent);
	}

	@Override
	public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
		g.fill(0, 0, width, height, minecraft.level == null ? 0xFF000000 : 0xB0000000);
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
		super.render(g, mouseX, mouseY, delta);
		Config c = PlayerTracker.config;
		Hud.draw(g, true);

		// outline around the movable area
		int w = Math.round(Hud.width * c.scale);
		int h = Math.round(Hud.height * c.scale);
		outline(g, left() - 2, top() - 2, w + 4, h + 4, 0xFFFF2B45);

		g.drawCenteredString(font, "Drag the tracker to move it. Size: " + Math.round(c.scale * 100) + "%", width / 2, buttonY(0) - 14, 0xFFFFFFFF);

		for (int i = 0; i < NAMES.length; i++) {
			int bx = buttonX(i);
			int by = buttonY(i);
			boolean on = switch (i) {
				case 6 -> c.icon;
				case 7 -> c.visible;
				case 8 -> c.distance;
				case 9 -> c.arrow;
				case 10 -> c.coords;
				default -> true;
			};
			int text = i == 4 ? c.titleColor : i == 5 ? c.textColor : on ? 0xFFFFFFFF : 0xFF777777;
			boolean hover = inside(mouseX, mouseY, bx, by, BW, BH);
			g.fill(bx, by, bx + BW, by + BH, hover ? 0xFF222222 : 0xFF000000);
			outline(g, bx, by, BW, BH, on ? 0xFFFF2B45 : 0xFF555555);
			g.drawCenteredString(font, NAMES[i], bx + BW / 2, by + 6, text);
		}
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (event.button() != 0) return false;
		Config c = PlayerTracker.config;
		double mx = event.x();
		double my = event.y();

		for (int i = 0; i < NAMES.length; i++) {
			if (!inside(mx, my, buttonX(i), buttonY(i), BW, BH)) continue;
			switch (i) {
				case 0 -> resize(-0.1f);
				case 1 -> resize(0.1f);
				case 2 -> nextCorner();
				case 3 -> {
					c.x = 0.02f;
					c.y = 0.05f;
					c.scale = 1f;
					c.titleColor = 0xFFFF2B45;
					c.textColor = 0xFFFFFFFF;
				}
				case 4 -> c.titleColor = nextColor(c.titleColor);
				case 5 -> c.textColor = nextColor(c.textColor);
				case 6 -> c.icon = !c.icon;
				case 7 -> c.visible = !c.visible;
				case 8 -> c.distance = !c.distance;
				case 9 -> c.arrow = !c.arrow;
				case 10 -> c.coords = !c.coords;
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
		resize((float) Math.signum(scrollY) * 0.1f);
		return true;
	}

	private void resize(float step) {
		Config c = PlayerTracker.config;
		c.scale = Math.max(0.5f, Math.min(3.0f, c.scale + step));
	}

	/** Top left, top right, bottom right, bottom left. */
	private void nextCorner() {
		Config c = PlayerTracker.config;
		corner = (corner + 1) % 4;
		c.x = corner == 1 || corner == 2 ? 1f : 0f;
		c.y = corner >= 2 ? 1f : 0f;
	}

	private static int nextColor(int current) {
		for (int i = 0; i < COLORS.length; i++) {
			if (COLORS[i] == current) return COLORS[(i + 1) % COLORS.length];
		}
		return COLORS[0];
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
		return width / 2 - (4 * BW + 12) / 2 + (i % 4) * (BW + 4);
	}

	private int buttonY(int i) {
		return height / 2 - 34 + (i / 4) * (BH + 4);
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
