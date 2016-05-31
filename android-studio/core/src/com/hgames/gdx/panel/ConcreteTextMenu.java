package com.hgames.gdx.panel;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.hgames.gdx.HPanelBuilder;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.messages.IMessages;

import squidpony.squidgrid.gui.gdx.GDXMarkup;

/**
 * The subtype of {@link TextMenu} that I should always use.
 * 
 * @author smelC
 */
public abstract class ConcreteTextMenu extends TextMenu<Color> {

	protected final HPanelBuilder hpb;

	protected int mainFontSize = 0;

	/** Set by {@link #setMainFont(int)}. */
	public /* @Nullable */ BitmapFont helpFont;

	public boolean needsDrawing = true;

	public static final boolean mouseInHelp;
	public static final boolean mouseLeftInHelp;
	public static final boolean mouseRightInHelp;

	static {
		switch (Gdx.app.getType()) {
		case Android:
		case Applet:
		case HeadlessDesktop:
		case iOS:
			mouseInHelp = false;
			mouseLeftInHelp = false;
			mouseRightInHelp = false;
			break;
		case Desktop:
		case WebGL:
			mouseInHelp = true;
			mouseLeftInHelp = true;
			mouseRightInHelp = true;
			break;
		default:
			mouseInHelp = false;
			mouseLeftInHelp = false;
			mouseRightInHelp = false;
			break;
		}
	}

	/**
	 * @param width
	 *            The desired width of the menu. Can be negative to indicate
	 *            that it'll get set later.
	 * @param height
	 *            The desired height of the menu. Can be negative to indicate
	 *            that it'll get set later.
	 */
	public ConcreteTextMenu(HPanelBuilder hpb, HColorCenter<? extends Color> hcc, int width, int height) {
		super(null, new GDXMarkup());

		if (0 <= width)
			this.scrollPane.setWidth(width);
		if (0 <= height)
			this.scrollPane.setHeight(height);

		this.hpb = hpb;

		this.buttonsMarginColor = hcc.getButtonsMargin();
		this.insideButtonBGColor = hcc.getButtonsInside();
		this.shortcutCharacterColor = hcc.getShortcutColor();
		this.focusColor = hcc.getFocusColor();
	}

	@Override
	public void prepare() {
		super.prepare();

		scrollPane.addListener(new InputListener() {
			@Override
			public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
				return button == Input.Buttons.BACK || button == Input.Buttons.RIGHT;
			}

			@Override
			public void touchUp(InputEvent event, float x, float y, int pointer, int button) {
				assert button == Input.Buttons.BACK || button == Input.Buttons.RIGHT;
				cancel();
			}
		});
	}

	public void setMainFont(int cellSize) {
		this.mainFontSize = cellSize;
		super.setFont(hpb.serifFontForCellSize(cellSize));
		this.helpFont = hpb.serifFontForCellSize(getHelpFontSize());

		this.buttonMargin = MathUtils.round(cellSize / 4);
	}

	public float getHelpOffset() {
		return mainFontSize / 6;
	}

	public void drawHelpTip(Batch batch, IMessages messages, boolean cancel) {
		final ScrollPane master = getMasterGroup();
		final float helpOffset = getHelpOffset();
		batch.begin();
		helpFont.draw(batch,
				messages.menuHelp(true, ConcreteTextMenu.mouseInHelp, ConcreteTextMenu.mouseLeftInHelp,
						ConcreteTextMenu.mouseRightInHelp),
				master.getX() + helpOffset, master.getY() + helpFont.getLineHeight() + helpOffset);
		batch.end();
	}

	protected int getHelpFontSize() {
		if (mainFontSize == 0)
			throw new IllegalStateException();
		int helpFontSize = mainFontSize / 2;
		if (helpFontSize < HPanelBuilder.SMALLEST_FONT_SZ)
			helpFontSize = HPanelBuilder.SMALLEST_FONT_SZ;
		if (helpFontSize % 2 != 0) {
			if (HPanelBuilder.LARGEST_FONT_SZ <= helpFontSize)
				helpFontSize--;
			else
				helpFontSize++;
		}
		assert HPanelBuilder.SMALLEST_FONT_SZ <= helpFontSize;
		assert helpFontSize <= HPanelBuilder.LARGEST_FONT_SZ;
		assert helpFontSize % 2 == 0;
		return helpFontSize;
	}

	@Override
	protected void displayChanged() {
		needsDrawing |= true;
	}

	protected abstract void cancel();

}
