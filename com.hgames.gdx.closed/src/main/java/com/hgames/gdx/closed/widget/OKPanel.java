package com.hgames.gdx.closed.widget;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.core.Global;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.messages.IMessages;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.assets.HAssetManager;
import com.hgames.gdx.closed.input.MenuShortcutsHelper;
import com.hgames.lib.collection.list.Lists;
import com.hgames.rhogue.Tags;

import squidpony.panel.IColoredString;

/**
 * A panel with only one button: OK.
 * 
 * @author smelC
 * 
 * @see YesNoPanel
 */
public abstract class OKPanel extends TextAndChoicesPanel {

	public OKPanel(GDXGame<?> game, float width, List<? extends IColoredString<Color>> text) {
		super(game, width, text, buildButton(game.getMessages()), 0);
	}

	public OKPanel(HAssetManager ham, HColorCenter<Color> hcc, IMessages msgs, TextAndChoicesStyle sty,
			List<? extends IColoredString<Color>> text) {
		super(ham, sty, text, buildButton(msgs), buildShorcutsHelper(hcc));
	}

	protected abstract void ok();

	@Override
	protected final void selectedButton(int idx) {
		switch (idx) {
		case 0:
			ok();
			return;
		default:
			Global.errLog(Tags.MENUS,
					"Unrecognized button index in instance of " + getClass().getSimpleName() + ": " + idx);
			return;
		}
	}

	private static List<? extends IColoredString<Color>> buildButton(IMessages msgs) {
		final List<IColoredString<Color>> result = Lists.newArrayListWithExpectedSize(1);
		result.add(IColoredString.Impl.<Color>create(msgs.ok()));
		return result;
	}

	private static MenuShortcutsHelper buildShorcutsHelper(HColorCenter<Color> hcc) {
		final MenuShortcutsHelper result = new MenuShortcutsHelper(hcc, /* whatever */ false);
		result.setFocusedIndex(1, 0);
		return result;
	}

}
