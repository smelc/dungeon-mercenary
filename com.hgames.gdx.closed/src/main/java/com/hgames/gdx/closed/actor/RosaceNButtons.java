package com.hgames.gdx.closed.actor;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.hgames.core.Global;
import com.hgames.core.SizeManager;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.messages.IMessages;
import com.hgames.gdx.actor.TextureRegionActor;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.assets.HAssetManager;
import com.hgames.gdx.closed.assets.HAssetManager.TextureKind;
import com.hgames.gdx.closed.menus.GameMenusManager;
import com.hgames.rhogue.Tags;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

public class RosaceNButtons extends Table {

	private final GDXGame<?> game;
	private final Label menu;

	private static final boolean DEBUG = false;

	public RosaceNButtons(final GDXGame<?> game) {
		this.game = game;

		final SizeManager szm = game.getSizeManager();
		if (szm.sty.statusPanelDirection == Direction.DOWN)
			Global.errLog(Tags.LAYOUT, "Unhandled status panel direction: " + szm.sty.statusPanelDirection);
		final Coord bottomLeft = szm.getRosaceNButtonsBottomLeft();
		setPosition(bottomLeft.x, bottomLeft.y);
		setSize(szm.statusPanelPixelsWidth, szm.statusPanelPixelsHeight);
		setDebug(DEBUG);

		final IMessages msgs = game.getMessages();
		final HColorCenter<Color> hcc = game.getColorCenter();
		final BitmapFont font = game.statusPanel.font; // game.getSerifFont(SerifFontUser.INFO_PANEL); 

		final LabelStyle sty = new LabelStyle(font, hcc.getWhite());

		align(Align.bottom);

		this.menu = new Label(msgs.bundle_get("Menu"), sty);
		addHorizontalSeparator();
		add(menu).align(Align.center).fillX();
		this.menu.addListener(new ClickListener() {
			@Override
			public void clicked(InputEvent event, float x, float y) {
				final GameMenusManager<?> mm = RosaceNButtons.this.game.getMenusManager();
				mm.closeAnyMenu();
				mm.openResumeSaveQuitMenu();
			}
		});
	}

	private void addHorizontalSeparator() {
		final HAssetManager ham = game.gameScreen.getAssetManager();
		final TextureRegion region = ham.getTextureRegion(TextureKind.PIXMAP);
		final TextureRegionActor actor = new TextureRegionActor(getWidth(), 1, region);
		actor.setColor(game.getColorCenter().getWhite());
		add(actor).fillX();
		row();
	}

}
