package com.xarthfirealert;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.inject.Inject;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayPosition;

class XarthFireAlertOverlay extends Overlay
{
	private static final String MESSAGE = "You're standing in fire!";

	private final XarthFireAlertPlugin plugin;
	private final XarthFireAlertConfig config;

	@Inject
	XarthFireAlertOverlay(XarthFireAlertPlugin plugin, XarthFireAlertConfig config)
	{
		super(plugin);
		this.plugin = plugin;
		this.config = config;
		// Sits just above the chatbox; players can Alt+drag it elsewhere
		setPosition(OverlayPosition.BOTTOM_LEFT);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!config.showPopup() || !plugin.isStandingInFire())
		{
			return null;
		}

		Font font = FontManager.getRunescapeBoldFont().deriveFont((float) config.popupTextSize());
		graphics.setFont(font);
		graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

		FontMetrics fm = graphics.getFontMetrics();
		int padX = Math.max(6, config.popupTextSize() / 2);
		int padY = Math.max(4, config.popupTextSize() / 3);
		int width = fm.stringWidth(MESSAGE) + padX * 2;
		int height = fm.getAscent() + fm.getDescent() + padY * 2;

		graphics.setColor(config.popupBackgroundColor());
		graphics.fillRoundRect(0, 0, width, height, 8, 8);

		graphics.setColor(config.popupTextColor());
		graphics.drawString(MESSAGE, padX, padY + fm.getAscent());

		return new Dimension(width, height);
	}
}
