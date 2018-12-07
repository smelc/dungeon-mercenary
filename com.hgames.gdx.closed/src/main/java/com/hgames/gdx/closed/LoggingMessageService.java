package com.hgames.gdx.closed;

import java.util.List;

import com.hgames.core.Global;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.game.IMessageService;

import squidpony.panel.IColoredString;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
final class LoggingMessageService implements IMessageService {

	static final IMessageService INSTANCE = new LoggingMessageService();

	@Override
	public void clear() {
		/* Nothing to do */
	}

	@Override
	public void handleMapViewPortChange(int deltax, int deltay) {
		/* Nothing to do */
	}

	@Override
	public void write(Coord where, String text, IColor color) {
		write(text, color);
	}

	@Override
	public void write(IColoredString<IColor> text) {
		write(text.toString());
	}

	@Override
	public void write(List<? extends IColoredString<IColor>> text) {
		final int sz = text.size();
		for (int i = 0; i < sz; i++) {
			write(text.get(i));
		}
	}

	@Override
	public void write(String text) {
		Global.log(Tags.INFOS, text, false);
	}

	@Override
	public void write(Coord coord, String text) {
		write(text);
	}

	@Override
	public void write(String text, IColor color) {
		write(text);
	}

}
