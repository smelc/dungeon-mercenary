package com.hgames.gdx.closed.messages;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.Global;
import com.hgames.core.color.HColorCenter;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.InfoPanel;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;

import squidpony.panel.IColoredString;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
@Deprecated
final class InfoPanelMessageService extends AbstractMessageService {

	InfoPanelMessageService(GDXGame<?> game) {
		super(game);
	}

	@Override
	public void clear() {
		final InfoPanel<Color> infoPanel = game.getInfoPanel();
		if (infoPanel == null)
			return;
		infoPanel.empty();
	}

	@Override
	public void handleMapViewPortChange(int deltax, int deltay) {
		/* Nothing to do */
	}

	@Override
	public boolean isActing() {
		return false;
	}

	@Override
	public void write(Coord where, String text, IColor color) {
		write(text, color);
	}

	@Override
	public void write(IColoredString<IColor> text) {
		if (text != null) {
			final HColorCenter<Color> hcc = game.getColorCenter();
			if (hcc == null)
				write(text.present());
			else
				write0(hcc.translate(text));
		}
	}

	@Override
	public void write(List<? extends IColoredString<IColor>> text) {
		if (text == null)
			return;

		final int bound = text.size();
		for (int i = 0; i < bound; i++) {
			final IColoredString<IColor> ics = text.get(i);
			write(ics);
		}
	}

	@Override
	public void write(String text) {
		write0(IColoredString.Impl.<Color>create(text));
	}

	@Override
	public void write(Coord coord, String text) {
		write(text);
	}

	public void write(String text, Color color) {
		write0(IColoredString.Impl.create(text, color));
	}

	@Override
	public void write(String text, IColor color) {
		final HColorCenter<Color> hcc = game.getColorCenter();
		if (hcc == null || color == null)
			write(text);
		else
			write0(IColoredString.Impl.create(text, hcc.get(color)));
	}

	private void write0(IColoredString<Color> text) {
		if (text == null)
			return;

		final InfoPanel<Color> infoPanel = game.getInfoPanel();
		if (infoPanel == null) {
			Global.infoLog(Tags.GAME,
					"Cannot write message: '" + text.present() + "', because I'm initializing. This is not a bug.");
			return;
		}

		infoPanel.addFirst(text);
	}
}
