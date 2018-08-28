package com.hgames.gdx.closed.widget;

import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.NinePatchDrawable;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.SnapshotArray;
import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.gdx.Disposables;
import com.hgames.gdx.GDXUtils;
import com.hgames.gdx.closed.assets.HAssetManager;
import com.hgames.gdx.closed.assets.HAssetManager.NinePatchFlavor;
import com.hgames.gdx.closed.input.MenuShortcutsHelper;
import com.hgames.gdx.closed.panel.HPanel;
import com.hgames.rhogue.Tags;

import squidpony.panel.IColoredString;
import squidpony.panel.IMarkup;
import squidpony.squidgrid.gui.gdx.GDXMarkup;
import squidpony.squidgrid.gui.gdx.UIUtil;

/**
 * The implementation of menus. By default tight menus are aligned to the right
 * while wide menus are centered.
 * 
 * @author smelC
 */
public abstract class TextMenu extends Table implements Disposable, HPanel {

	protected final MenuShortcutsHelper shortcutsHelper;
	protected final int numberOfButtons;

	public Color backgroundColor;
	public final boolean tight;
	public /* @Nullable */ Runnable atClosing;

	private Texture texture;

	private static final boolean DEBUG = false;

	/**
	 * @param ham
	 * @param font
	 * @param buttons
	 * @param shelper
	 * @param alignments
	 *            The alignments. May be null or smaller than {@code buttons}.
	 */
	public TextMenu(HAssetManager ham, TextMenuStyle sty, List<? extends IColoredString<Color>> buttons,
			MenuShortcutsHelper shelper) {
		this.numberOfButtons = buttons.size();
		this.shortcutsHelper = shelper;
		this.tight = sty.tight;
		final int focusedIndex = this.shortcutsHelper.getFocusedIdx();
		final /* @Nullable */ int[] alignments = getAlignments(getPanelKind(), numberOfButtons);

		final BitmapFont font = sty.font;
		final boolean vertical = shortcutsHelper.isVertical();

		final /* @Nullable */ NinePatchDrawable npd = tight ? null : ham.getButtonNinePatch(NinePatchFlavor.VANILLA);
		final NinePatchDrawable npdFocused = tight ? null : ham.getButtonNinePatch(NinePatchFlavor.FOCUSED);
		font.getData().markupEnabled |= true;
		final IMarkup<Color> markup = new GDXMarkup();
		float consumedHeight = 0;
		float largestText = 0;
		for (int i = 0; i < numberOfButtons; i++) {
			final IColoredString<Color> ics = buttons.get(i);
			largestText = Math.max(largestText, ics.width(font));
			shelper.contributeShortcut(numberOfButtons, ics, i);
			final IColoredString<Color> shown = shelper.presentButton(ics, i);
			final String str = shown.presentWithMarkup(markup);
			final TextButtonStyle style = new TextButtonStyle(npd == null ? null : GDXUtils.clone(npd),
					npd == null ? null : GDXUtils.clone(npd), npd == null ? null : GDXUtils.clone(npdFocused), font);
			style.fontColor = shortcutsHelper.fontColor;
			final TextButton textButton = new TextButton(str, style);
			if (i == focusedIndex) {
				textButton.setChecked(true);
				if (tight)
					style.fontColor = shortcutsHelper.focusedFontColor;
				/* else focusing is shown with nine patch */
			}
			add(textButton);
			if (vertical && i < numberOfButtons - 1)
				row();
			final int icpy = i;
			textButton.addListener(new ClickListener() {
				@Override
				public void clicked(InputEvent event, float x, float y) {
					selectedButton(icpy);
				}
			});
			final int defaultAlignment = vertical ? (tight ? Align.right : Align.center) : Align.center;
			getCell(textButton).align(alignments == null || alignments.length <= i ? defaultAlignment : alignments[i]);
			if (DEBUG)
				textButton.setDebug(true);
			final float prefHeight = textButton.getPrefHeight();
			consumedHeight += prefHeight;
		}
		if (!tight) {
			final float space = (sty.height - consumedHeight) / (numberOfButtons + 1);
			if (0 < space) {
				@SuppressWarnings("rawtypes")
				final Array<Cell> cells = getCells();
				for (int i = 0; i < cells.size; i++)
					cells.get(i).spaceBottom(space).spaceTop(space);
			}
		}
		final float largestTextWidth = largestText;
		final float aimedNinePatchWidth = largestTextWidth;
		final float ninePatchWidth = HAssetManager.NPD_WIDTH;
		final float scale = aimedNinePatchWidth / ninePatchWidth;
		if (!tight) {
			final SnapshotArray<Actor> children = getChildren();
			for (int i = 0; i < children.size; i++) {
				final TextButton button = (TextButton) children.get(i);
				final TextButtonStyle style = button.getStyle();
				((NinePatchDrawable) style.up).getPatch().scale(scale, scale);
				((NinePatchDrawable) style.down).getPatch().scale(scale, scale);
				((NinePatchDrawable) style.checked).getPatch().scale(scale, scale);
			}
		}
		// doesn't hold at absurd small sizes
		// assert tight || consumedHeight <= height;
		setSize(tight || sty.ignoresWidth() ? getPrefWidth() : sty.width,
				tight || sty.ignoresHeight() ? consumedHeight : sty.height);
		if (DEBUG)
			setDebug(true);

		addListener(new InputListener() {
			// FIXME CH Use ArrowsInputListener to share code
			@Override
			public boolean keyTyped(InputEvent event, char character) {
				if (0 <= shortcutsHelper.getFocusedIdx()) {
					if (MenuShortcutsHelper.VIM_SHORTCUTS) {
						if (character == 'k')
							// FIXME CH Return if handled
							handleDirection(UIUtil.YMoveKind.UP);
						else if (character == 'j')
							// FIXME CH Return if handled
							handleDirection(UIUtil.YMoveKind.DOWN);
					}
				}

				final Integer idx = shortcutsHelper.getButtonIdx(Character.valueOf(Character.toLowerCase(character)));
				if (idx == null)
					return false;
				else {
					selectedButton(idx.intValue());
					return true;
				}
			}

			@Override
			public boolean keyUp(InputEvent event, int keycode) {
				if (keycode == Keys.UP || keycode == Keys.DPAD_UP || keycode == Keys.NUMPAD_8)
					return handleDirection(UIUtil.YMoveKind.UP);
				else if (keycode == Keys.DOWN || keycode == Keys.DPAD_DOWN || keycode == Keys.NUMPAD_2)
					return handleDirection(UIUtil.YMoveKind.DOWN);
				else if (keycode == Keys.PAGE_UP)
					return handleDirection(UIUtil.YMoveKind.PAGE_UP);
				else if (keycode == Keys.PAGE_DOWN)
					return handleDirection(UIUtil.YMoveKind.PAGE_DOWN);
				else if (keycode == Keys.TAB)
					return handleDirection(
							Gdx.input.isKeyPressed(Keys.SHIFT_LEFT) || Gdx.input.isKeyPressed(Keys.SHIFT_RIGHT)
									? UIUtil.YMoveKind.UP
									: UIUtil.YMoveKind.DOWN);
				else if (keycode == Keys.ENTER && 0 <= shortcutsHelper.getFocusedIdx()) {
					selectedButton(shortcutsHelper.getFocusedIdx());
					return true;
				} else
					return false;
			}

			/**
			 * @param mk
			 * @return Whether something was done
			 */
			private boolean handleDirection(UIUtil.YMoveKind mk) {
				if (0 <= shortcutsHelper.getFocusedIdx()) {
					int newFocus = -2;
					switch (mk) {
					case DOWN:
						newFocus = shortcutsHelper.findFocusIndex(numberOfButtons, false);
						break;
					case UP:
						newFocus = shortcutsHelper.findFocusIndex(numberOfButtons, true);
						break;
					case PAGE_DOWN:
						newFocus = shortcutsHelper.findFullMoveFocusIndex(numberOfButtons, false);
						break;
					case PAGE_UP:
						newFocus = shortcutsHelper.findFullMoveFocusIndex(numberOfButtons, true);
						break;
					}
					if (0 <= newFocus) {
						/* Valid */
						final int oldFocus = shortcutsHelper.getFocusedIdx();
						final SnapshotArray<Actor> children = getChildren();
						if (children.size == 0) {
							Global.errLog(Tags.MENUS, "Cannot switch focused button from " + oldFocus + " to "
									+ newFocus + ", because there are no children actors. This is a bug.");
							return false;
						}
						if (oldFocus < children.size && newFocus < children.size) {
							/* Can do it */
							if (0 <= oldFocus) {
								final TextButton oldButton = (TextButton) children.get(oldFocus);
								if (tight)
									oldButton.getStyle().fontColor = shortcutsHelper.fontColor;
								/* else focusing is shown with nine patch */
								oldButton.setChecked(false);
							}
							final TextButton focusedButton = (TextButton) children.get(newFocus);
							focusedButton.setChecked(true);
							if (tight)
								focusedButton.getStyle().fontColor = shortcutsHelper.focusedFontColor;
							/* else focusing is shown with nine patch */
							shortcutsHelper.setFocusedIndex(numberOfButtons, newFocus);
							return true;
						} else {
							Global.errLog(Tags.MENUS,
									"Cannot switch focused button from " + oldFocus + " to " + newFocus
											+ ", because valid indexes are [0," + (children.size - 1)
											+ "]. This is a bug.");
							return false;
						}
					} else
						return false;
				} else
					return false;
			}
		});
	}

	@Override
	public /* @Nullable */ Runnable getAtClosing() {
		return atClosing;
	}

	@Override
	public void dispose() {
		Disposables.safeDispose(texture);
	}

	@Override
	public void draw(Batch batch, float parentAlpha) {
		if (backgroundColor != null) {
			if (texture == null)
				texture = GDXUtils.createTexture(backgroundColor);
			batch.draw(texture, getX(), getY(), getWidth(), getHeight());
		}

		super.draw(batch, parentAlpha);
	}

	@Override
	public final Actor getKeyboardFocus() {
		return this;
	}

	public MenuShortcutsHelper getShortcutsHelper() {
		return shortcutsHelper;
	}

	@Override
	public boolean needsBorder() {
		return tight;
	}

	/** What happens when back is selected */
	protected abstract void back();

	protected abstract void selectedButton(int idx);

	private static /* @Nullable */ int[] getAlignments(PanelKind pkind, int nbb) {
		switch (pkind) {
		case CANCEL_CAST_THROW:
		case HELP:
		case FULLSCREEN:
			Global.errLog(Tags.MENUS, "Unexpected state in TextMenu::getAlignments");
			return null;
		case INVENTORY:
			return null;
		case CAST:
		case DROP:
		case QUAFF:
		case THROW:
		case INGAME:
			if (1 <= nbb) {
				/* Align header to left */
				final int[] result = { Align.left };
				return result;
			}
			return null;
		}
		throw Utils.newUnmatchedISE(pkind);
	}

	public static class TextMenuStyle {

		public final BitmapFont font;
		public final float width;
		public final float height;
		public final boolean tight;

		/**
		 * @param font
		 * @param width
		 *            Ignored for tight menus or if negative
		 * @param height
		 *            Ignored for tight menus or if negative
		 * @param tight
		 */
		public TextMenuStyle(BitmapFont font, float width, float height, boolean tight) {
			this.font = font;
			this.width = width;
			this.height = height;
			this.tight = tight;
		}

		protected boolean ignoresHeight() {
			return height < 0;
		}

		protected boolean ignoresWidth() {
			return width < 0;
		}

	}
}
