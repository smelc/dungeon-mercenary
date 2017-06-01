package com.hgames.gdx.dm.panel;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.hgames.core.dm.Global;
import com.hgames.core.dm.Tags;
import com.hgames.core.dm.color.HColorCenter;
import com.hgames.core.dm.messages.IMessages;
import com.hgames.gdx.dm.HPanelBuilder;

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

	public boolean displayHelp = true;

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
	public ConcreteTextMenu(HPanelBuilder hpb, HColorCenter<? extends Color> hcc, float width, float height) {
		super(null, new GDXMarkup());

		if (0 <= width)
			this.scrollPane.setWidth(width);
		if (0 <= height)
			this.scrollPane.setHeight(height);

		this.hpb = hpb;

		this.buttonsBorderColor = hcc.getButtonsMargin();
		this.insideButtonBGColor = hcc.getButtonsInside();
		this.shortcutCharacterColor = hcc.getShortcutColor();
		this.focusColor = hcc.getFocusColor();
	}

	/**
	 * Do not forget to call {@link #setMainFont(int)} too!
	 */
	@Override
	public void prepare() {
		if (buttons.isEmpty()) {
			Global.log(Tags.MENUS, "Preparing an empty menu. Weird! Did you forget to call addButton{,s} ?",
					true);
		}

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
		this.buttonBorder = getButtonMargin(cellSize);
	}

	/**
	 * Prefer using {@link #setMainFont(int)}, as this method disables the help
	 * message.
	 * 
	 * @param font
	 * @param cellSize
	 */
	public void setMainFont(BitmapFont font, int cellSize) {
		super.setFont(font);
		this.buttonBorder = getButtonMargin(cellSize);
	}

	public float getHelpOffset() {
		return mainFontSize / 6;
	}

	public void drawHelpTip(Batch batch, IMessages messages, @SuppressWarnings("unused") boolean cancel) {
		if (helpFont == null || !displayHelp)
			return;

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
		if (mainFontSize == 0) {
			Global.log(Tags.INPUT, "Cannot display help, because main font size is missing", true);
			return -1;
		}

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
	protected void displayChanged(int oldFocus, int newFocus) {
		super.displayChanged(oldFocus, newFocus);

		needsDrawing |= true;
	}

	protected abstract void cancel();

	public static int getButtonMargin(int cellSize) {
		return MathUtils.round(cellSize / 4);
	}
}
