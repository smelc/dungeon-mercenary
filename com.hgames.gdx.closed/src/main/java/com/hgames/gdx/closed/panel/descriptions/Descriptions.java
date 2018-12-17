package com.hgames.gdx.closed.panel.descriptions;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.Value;
import com.badlogic.gdx.utils.Align;
import com.hgames.gdx.actor.TextureRegionActor;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.UI;
import com.hgames.gdx.closed.assets.HAssetManager.TextureKind;

import squidpony.IColorCenter;
import squidpony.panel.IColoredString;
import squidpony.panel.IMarkup;

/**
 * Static helpers for classes in this package
 * 
 * @author smelC
 */
public class Descriptions {

	static final float LABEL_RIGHT_PAD = 10;

	static Cell<Actor> addSeparator(GDXGame<?> game, Table table, int colspan, Color color) {
		final Actor actor = new TextureRegionActor(1, 1, game.gameScreen.getAssetManager().getTextureRegion(TextureKind.PIXMAP));
		actor.setColor(color == null ? Color.WHITE : color);
		// fillX().expandX() doesn't work
		table.row();
		final Cell<Actor> cell = table.add(actor).colspan(colspan).width(Value.percentWidth(1, table));
		return cell;
	}

	static float getPadding(DescriptionPanelStyle sty) {
		return sty.textFont.getSpaceXadvance();
	}

	static Color getPropertyColor(IColorCenter<Color> cc) {
		return cc.get(150, 150, 150);
	}

	/**
	 * @param sty
	 * @param image
	 * @param text
	 * @return A table containing like this: {@code image text} or solely image if {@code text} is null
	 */
	static Actor newImageAndText(DescriptionPanelStyle sty, Actor image, /*@Nullable*/ Actor text) {
		if (text == null)
			return image;
		final Table result = new Table();
		final float lineHeight = sty.titleFont.getLineHeight();
		image.setSize(lineHeight, lineHeight);
		result.add(image).align(Align.left).padRight(getPadding(sty));
		result.add(text).align(Align.left);
		return result;
	}

	static Label newLabel(DescriptionPanelStyle sty, String string) {
		return newLabel(sty, string, null);
	}

	static Label newLabel(DescriptionPanelStyle sty, String string, /*@Nullable*/ Color color) {
		return UI.newLabel(sty.textFont, string, color);
	}

	static Label newLabel(DescriptionPanelStyle sty, IMarkup<? super Color> markup, String string,
			/* @Nullable */ Color color) {
		return UI.newLabel(sty.textFont, markup, string, color);
	}

	static <T> Label newLabel(DescriptionPanelStyle sty, IMarkup<? super T> markup, IColoredString<T> text) {
		return UI.newLabel(sty.textFont, markup, text);
	}

	@Deprecated
	static <T extends Actor> Cell<T> padHorizontally(Cell<T> cell, DescriptionPanelStyle sty) {
		final float padding = getPadding(sty);
		return cell.padLeft(padding).padRight(padding);
	}

	static String parenthesize(String s) {
		return "(" + s + ")";
	}

}
