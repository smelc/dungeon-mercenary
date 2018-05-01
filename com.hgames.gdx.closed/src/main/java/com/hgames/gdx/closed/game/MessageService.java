package com.hgames.gdx.closed.game;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.Global;
import com.hgames.core.color.HColorCenter;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.InfoPanel;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.game.IMessageService;

import squidpony.panel.IColoredString;

/**
 * @author smelC
 */
public class MessageService implements IMessageService {

	protected final GDXGame<?> game;

	public MessageService(GDXGame<?> game) {
		this.game = game;
	}

	@Override
	public void write(String text) {
		write0(IColoredString.Impl.<Color> create(text));
	}

	@Override
	public void write(String text, IColor color) {
		final HColorCenter<Color> hcc = game.getColorCenter();
		if (hcc == null || color == null)
			write(text);
		else
			write0(IColoredString.Impl.create(text, hcc.get(color)));
	}

	public void write(String text, Color color) {
		write0(IColoredString.Impl.create(text, color));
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

	private void write0(IColoredString<Color> text) {
		if (text == null)
			return;

		final InfoPanel<Color> infoPanel = game.getInfoPanel();
		if (infoPanel == null) {
			Global.infoLog(Tags.GAME, "Cannot write message: '" + text.present()
					+ "', because I'm initializing. This is not a bug.");
			return;
		}

		infoPanel.addFirst(text);
	}
}
