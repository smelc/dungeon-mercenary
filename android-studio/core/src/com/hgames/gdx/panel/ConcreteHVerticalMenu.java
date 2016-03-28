package com.hgames.gdx.panel;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.hgames.gdx.HPanelBuilder;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.messages.IMessages;

import squidpony.squidgrid.gui.gdx.GDXMarkup;
import squidpony.squidgrid.gui.gdx.ScreenSizeManager;

/**
 * The subtype of {@link HVerticalMenu} that I should always use.
 * 
 * @author smelC
 */
public abstract class ConcreteHVerticalMenu extends HVerticalMenu<Color> {

	protected final HPanelBuilder hpb;

	protected int mainFontSize = 0;

	/** Set by {@link #setMainFont(int)}. */
	public /* @Nullable */ BitmapFont helpFont;

	public static final boolean mouseInHelp;

	static {
		switch (Gdx.app.getType()) {
		case Android:
		case Applet:
		case HeadlessDesktop:
		case iOS:
			mouseInHelp = false;
			break;
		case Desktop:
		case WebGL:
			mouseInHelp = true;
			break;
		default:
			mouseInHelp = false;
			break;
		}
	}

	public ConcreteHVerticalMenu(HPanelBuilder hpb, ScreenSizeManager szm,
			HColorCenter<? extends Color> hcc) {
		super(null, new GDXMarkup());

		this.hpb = hpb;

		this.buttonMargin = szm.cellHeight / 3;
		this.buttonsMarginColor = hcc.getButtonsMargin();
		this.insideButtonBGColor = hcc.getButtonsInside();
		this.shortcutCharacterColor = hcc.getShortcutColor();
	}

	public void setMainFont(int cellSize) {
		this.mainFontSize = cellSize;
		super.setFont(hpb.serifFontForCellSize(cellSize));
		this.helpFont = hpb.serifFontForCellSize(getHelpFontSize());
	}

	public float getHelpOffset() {
		return mainFontSize / 6;
	}

	public void drawHelpTip(Batch batch, IMessages messages, boolean cancel) {
		final ScrollPane master = getMasterGroup();
		final float helpOffset = getHelpOffset();
		batch.begin();
		helpFont.draw(batch, messages.menuHelp(true, ConcreteHVerticalMenu.mouseInHelp),
				master.getX() + helpOffset, master.getY() + helpFont.getLineHeight() + helpOffset);
		batch.end();
	}

	protected int getHelpFontSize() {
		if (mainFontSize == 0)
			throw new IllegalStateException();
		int helpFontSize;
		if (mainFontSize % 2 == 0)
			helpFontSize = mainFontSize / 2;
		else
			helpFontSize = (mainFontSize + 1) / 2;
		if (helpFontSize < HPanelBuilder.SMALLEST_FONT_SZ)
			helpFontSize = HPanelBuilder.SMALLEST_FONT_SZ;
		assert HPanelBuilder.SMALLEST_FONT_SZ <= helpFontSize;
		assert helpFontSize <= HPanelBuilder.LARGEST_FONT_SZ;
		assert helpFontSize % 2 == 0;
		return helpFontSize;
	}
}
