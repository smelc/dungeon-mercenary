package com.hgames.gdx.closed.panel.descriptions;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.hgames.core.SerifFontUser;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.game.Game;
import com.hgames.core.item.ItemWithRunics;
import com.hgames.core.item.weapon.IWeaponDamage;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.messages.IDescriptions;
import com.hgames.core.messages.IMessages;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.panel.HPanel;
import com.hgames.lib.Exceptions;
import com.hgames.lib.color.IColor;

import squidpony.panel.IColoredString;
import squidpony.panel.IMarkup;
import squidpony.squidgrid.gui.gdx.GDXMarkup;

/**
 * @author smelC
 * @param <I>
 *            The type of items
 */
public class ItemDescriptionPanel<I extends ItemWithRunics> extends Table implements HPanel {

	public /* @Nullable */ Runnable atClosing;

	public ItemDescriptionPanel(GDXGame<?> game, I item) {
		this(game, createStyle(game), item);
	}

	private ItemDescriptionPanel(GDXGame<?> game, ItemDescriptionPanelStyle sty, I item) {
		final Table title = new Table();
		final Actor sprite = game.getMapBackend().createStandaloneActor(sty.titleFont, item);
		final float lineHeight = sty.titleFont.getLineHeight();
		sprite.setSize(lineHeight, lineHeight);
		title.add(sprite).align(Align.left);
		title.add(createTitleCell(game.getMessages(), sty.titleFont, item)).align(Align.left);

		add(title);
		row();
		final IMarkup<Color> markup = new GDXMarkup();
		add(new ItemTable<I>(game, markup, sty, item));

		// setDebug(true);
	}

	@Override
	public void dispose() {
		/* Nothing done */
	}

	@Override
	public Runnable getAtClosing() {
		return atClosing;
	}

	@Override
	public Actor getKeyboardFocus() {
		return this;
	}

	@Override
	public PanelKind getPanelKind() {
		return PanelKind.INGAME;
	}

	@Override
	public boolean isInputCapturing() {
		return true;
	}

	@Override
	public boolean needsBorder() {
		return true;
	}

	private Actor createTitleCell(IMessages msgs, BitmapFont font, I item) {
		final LabelStyle sty = new LabelStyle(font, null);
		String text = null;

		switch (item.getIWRKind()) {
		case ARMOR:
		case RING:
		case SHIELD:
		case SPELL:
			break;
		case WEAPON:
			text = msgs.presentWeaponKind(((Weapon) item).getWeaponKind());
			break;
		}

		if (text == null)
			throw Exceptions.newUnmatchedISE(item.getIWRKind());
		
		final Label result = new Label(text + ":", sty);
		return result;
	}

	private static ItemDescriptionPanelStyle createStyle(GDXGame<?> game) {
		final BitmapFont textFont = game.getSerifFont(SerifFontUser.TEXT_PANEL);
		return new ItemDescriptionPanelStyle(textFont, textFont);
	}

	public static class ItemDescriptionPanelStyle {

		public final BitmapFont textFont;
		public final BitmapFont titleFont;

		public ItemDescriptionPanelStyle(BitmapFont titleFont, BitmapFont textFont) {
			this.titleFont = titleFont;
			this.textFont = textFont;
		}

	}

	private static final class ItemTable<I extends ItemWithRunics> extends Table {

		protected ItemTable(Game<?, Color> game, IMarkup<Color> markup, ItemDescriptionPanelStyle sty, I item) {
			switch (item.getIWRKind()) {
			case ARMOR:
			case RING:
			case SHIELD:
			case SPELL:
				return;
			case WEAPON:
				fillWithWeapon(game, markup, sty, (Weapon) item);
				return;
			}
			throw Exceptions.newUnmatchedISE(item.getIWRKind());
		}

		private void addLevel(HColorCenter<Color> hcc, IColoredString<Color> builder, int level, boolean colorize) {
			if (level == 0)
				return;
			final Color color = hcc.get(getLevelColor(level, colorize));
			builder.append(level < 0 ? "-" : "+", color);
			builder.append(String.valueOf(Math.abs(level)), color);
		}

		private void fillWithWeapon(Game<?, Color> game, IMarkup<Color> markup, ItemDescriptionPanelStyle sty,
				Weapon item) {
			final IMessages msgs = game.getMessages();
			final HColorCenter<Color> hcc = game.getColorCenter();

			add(newLabel(sty, msgs.damage(true))).align(Align.left).padRight(10);
			final IWeaponDamage damage = item.getDamage();
			final IColoredString<Color> text = IColoredString.Impl.create();
			{
				final StringBuilder dices = new StringBuilder();
				damage.describe(dices);
				text.append(dices.toString());
			}
			final int vanillaLevel = item.getVanillaLevel();
			addLevel(hcc, text, vanillaLevel, true);
			add(newLabel(sty, text, markup)).align(Align.left);
		}

		private Actor newLabel(ItemDescriptionPanelStyle sty, IColoredString<Color> string, IMarkup<Color> markup) {
			final LabelStyle lsty = new LabelStyle(sty.textFont, null);
			return new Label(string.presentWithMarkup(markup), lsty);
		}

		private Actor newLabel(ItemDescriptionPanelStyle sty, String string) {
			final LabelStyle lsty = new LabelStyle(sty.textFont, null);
			return new Label(string, lsty);
		}

		private static /* @Nullable */ IColor getLevelColor(int level, boolean colorize) {
			return colorize ? (level < 0 ? IDescriptions.Skeleton.NEGATIVE : IDescriptions.Skeleton.POSITIVE) : null;
		}

	}
}
