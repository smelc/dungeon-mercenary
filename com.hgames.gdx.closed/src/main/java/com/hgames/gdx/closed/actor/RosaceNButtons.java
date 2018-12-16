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
import com.hgames.core.SerifFontUser;
import com.hgames.core.SizeManager;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.messages.IMessages;
import com.hgames.core.ui.ToggableMenu;
import com.hgames.gdx.actor.TextureRegionActor;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.UI;
import com.hgames.gdx.closed.actor.RosaceActor.RosaceActorStyle;
import com.hgames.gdx.closed.assets.HAssetManager;
import com.hgames.gdx.closed.assets.HAssetManager.TextureKind;
import com.hgames.gdx.closed.menus.GameMenusManager;
import com.hgames.gdx.closed.widget.ZoomSpinner;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.text.IColoredStrings;

import squidpony.panel.IMarkup;
import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

public class RosaceNButtons extends Table {

	private final GDXGame<?> game;
	public final RosaceActor rosace;

	private static final boolean DEBUG = false;

	public RosaceNButtons(final GDXGame<?> game) {
		this.game = game;

		final SizeManager szm = game.getSizeManager();
		if (szm.sty.statusPanelDirection == Direction.DOWN)
			Global.errLog(Tags.LAYOUT, "Unhandled status panel direction: " + szm.sty.statusPanelDirection);
		final Coord bottomLeft = szm.getRosaceNButtonsBottomLeft();
		setPosition(bottomLeft.x, bottomLeft.y);
		setSize(szm.rosaceNButtonsPixelsWidth, szm.rosaceNButtonsPixelsHeight);

		setDebug(DEBUG);

		final HColorCenter<Color> hcc = game.getColorCenter();
		final BitmapFont font = game.getSerifFont(SerifFontUser.INFO_PANEL);
		font.getData().markupEnabled |= true;
		final HAssetManager ham = game.gameScreen.getAssetManager();

		final Color white = hcc.getWhite();
		final LabelStyle sty = new LabelStyle(font, white);

		final float rosaceSize = getWidth();
		final float subtableHeight = (getHeight() - rosaceSize) / 2;

		/* 1/3: zoomer */
		final ZoomSpinner zspinner = new ZoomSpinner(game.gameScreen, szm.cellPixelsWidth) {
			@Override
			protected void zoom(boolean plusOrMinus) {
				if (game.getSizeManager().acceptsCellSizeOffset(game, plusOrMinus))
					game.handleCellSizeOffset(plusOrMinus);
			}
		};
		final Table zborderer = ZoomSpinner.createBorderer(ham, zspinner, 0);
		add(zborderer).align(Align.top).prefWidth(zspinner.getWidth()).expandY();
		row();

		/* 2/3: rosace */
		final RosaceActorStyle rsty = new RosaceActorStyle(false);
		this.rosace = new RosaceActor(ham, rsty) {
			@Override
			protected void pressed(Direction dir) {
				game.gameInputProcessor.handleDirection(dir, true);
			}
		};
		rosace.setSize(rosaceSize, rosaceSize);
		add(rosace).align(Align.top).expandY();
		row();

		/* 3/3: menu */
		final Table menu = new Table();
		menu.setSize(getWidth(), subtableHeight);
		addInventoryButton(menu, sty);
		addMenuButton(menu, sty);
		add(menu).align(Align.bottom).expandY();
	}

	public boolean isActing() {
		return rosace.isActing();
	}

	private void addInventoryButton(Table table, LabelStyle sty) {
		addHorizontalSeparator(table);
		final IMessages msgs = game.getMessages();
		final IMarkup<Color> markup = game.gameScreen.getMarkup();

		String invName = msgs.getMenuName(ToggableMenu.INVENTORY, true);
		invName = IColoredStrings.colorizeFirstCharIn(invName, markup, getMenuTextColor(), getMenuHighlightColor(), 'i',
				'I');
		final Label inventory = new Label(invName, UI.clone(sty));
		table.add(inventory).align(Align.center);
		inventory.addListener(new ClickListener() {
			@Override
			public void clicked(InputEvent event, float x, float y) {
				final GameMenusManager<?> mm = RosaceNButtons.this.game.getMenusManager();
				mm.toggleMenu(ToggableMenu.INVENTORY);
			}
		});
		table.row();
	}

	private void addMenuButton(Table table, LabelStyle sty) {
		addHorizontalSeparator(table);
		final IMessages msgs = game.getMessages();
		final Label menu = new Label(msgs.bundle_get("Menu"), UI.clone(sty));
		table.add(menu).align(Align.center);
		menu.addListener(new ClickListener() {
			@Override
			public void clicked(InputEvent event, float x, float y) {
				final GameMenusManager<?> mm = RosaceNButtons.this.game.getMenusManager();
				mm.closeAnyMenu();
				mm.openResumeSaveQuitMenu();
			}
		});
		table.row();
	}

	private Color getMenuTextColor() { return game.getColorCenter().getWhite(); }
	private Color getMenuHighlightColor() { return game.getColorCenter().getShortcutColor(); }

	private void addHorizontalSeparator(Table table) {
		final HAssetManager ham = game.gameScreen.getAssetManager();
		final TextureRegion region = ham.getTextureRegion(TextureKind.PIXMAP);
		final TextureRegionActor actor = new TextureRegionActor(getWidth(), 1, region);
		actor.setColor(game.getColorCenter().getWhite());
		table.add(actor).fillX();
		table.row();
	}

}
