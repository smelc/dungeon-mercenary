package com.hgames.gdx.closed.actor;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.hgames.core.Global;
import com.hgames.core.SerifFontUser;
import com.hgames.core.SizeManager;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.item.inventory.IInventory.StackableItem;
import com.hgames.core.messages.IMessages;
import com.hgames.core.ui.ToggableMenu;
import com.hgames.gdx.actor.TextureRegionActor;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.gdx.closed.actor.RosaceActor.RosaceActorStyle;
import com.hgames.gdx.closed.assets.HAssetManager;
import com.hgames.gdx.closed.assets.HAssetManager.TextureKind;
import com.hgames.gdx.closed.menus.GameMenusManager;
import com.hgames.gdx.closed.widget.ZoomSpinner;
import com.hgames.lib.Exceptions;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.text.IColoredStrings;

import squidpony.panel.IMarkup;
import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

public class RosaceNButtons extends Table {

	private final GDXGame<?> game;
	public final RosaceActor rosace;

	private /* @Nullable */ TextButton quaff;
	private /* @Nullable */ TextButton cast;
	private /* @Nullable */ TextButton throw_;
	private /* @Nullable */ TextButton drop;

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
		final TextButtonStyle sty = new TextButtonStyle();
		sty.font = font;
		sty.fontColor = white;
		sty.disabledFontColor = hcc.getDisabledButtonColor();
		sty.overFontColor = hcc.getOverColor();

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
		addToggableMenuButton(menu, sty, ToggableMenu.QUAFF, 'q', 'Q'); /* Most important */
		addToggableMenuButton(menu, sty, ToggableMenu.CAST, 'c', 'C');
		addToggableMenuButton(menu, sty, ToggableMenu.THROW, 't', 'T');
		addToggableMenuButton(menu, sty, ToggableMenu.DROP, 'd', 'D');
		addToggableMenuButton(menu, sty, ToggableMenu.INVENTORY, 'i', 'I'); /* Most important too */
		addMenuButton(menu, sty);
		add(menu).align(Align.bottom).expandY();
	}

	@Override
	public void draw(Batch batch, float parentAlpha) {
		updateDisabilities();
		batch.setColor(1, 1, 1, 1);
		super.draw(batch, parentAlpha);
	}

	public boolean isActing() {
		return rosace.isActing();
	}

	private void addMenuButton(Table table, TextButtonStyle sty) {
		addHorizontalSeparator(table);
		final IMessages msgs = game.getMessages();
		final TextButton menu = new TextButton(msgs.bundle_get("Menu"), new TextButtonStyle(sty));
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

	private void addToggableMenuButton(Table table, TextButtonStyle sty, final ToggableMenu menu, char... shortcuts) {
		addHorizontalSeparator(table);
		final IMessages msgs = game.getMessages();

		final String text = addBinding(msgs.getMenuName(menu, true), shortcuts);
		final TextButton label = new TextButton(text, new TextButtonStyle(sty));
		table.add(label).align(Align.center);
		label.addListener(new ClickListener() {
			@Override
			public void clicked(InputEvent event, float x, float y) {
				final GameMenusManager<?> mm = RosaceNButtons.this.game.getMenusManager();
				mm.toggleMenu(menu);
			}
		});
		table.row();

		switch (menu) {
		case CAST:  assert cast   == null; cast   = label; break;
		case DROP:  assert drop   == null; drop   = label; break;
		case QUAFF: assert quaff  == null; quaff  = label; break;
		case THROW: assert throw_ == null; throw_ = label; break;
		case INVENTORY:                                    break;
		}
	}

	private Color getMenuTextColor() {
		return game.getColorCenter().getWhite();
	}

	private Color getMenuHighlightColor() {
		return game.getColorCenter().getShortcutColor();
	}

	private void updateDisabilities() {
		final IAnimate player = game.getPlayerService().getFirstPlayer(false);
		final IInventory inventory = player.getInventory();
		final boolean hasPotion = inventory != null && 0 < inventory.countKinds(StackableItem.POTION);
		if (quaff != null) quaff.setDisabled(!hasPotion);
		if (cast != null) cast.setDisabled(inventory != null && !inventory.hasReadySpell());
		if (throw_ != null) {
			final boolean hasBomb = inventory != null && 0 < inventory.countKinds(StackableItem.BOMB);
			throw_.setDisabled(!(hasPotion && hasBomb));
		}
		if (drop != null) drop.setDisabled(inventory.size() == 0);
	}

	/**
	 * @param raw       A markupless string
	 * @param shortcuts
	 * @return raw colored if it contains a member of {@code shortcuts}, otherwise
	 *         {@code raw (shortcuts[0])} colored
	 */
	private String addBinding(String raw, char... shortcuts) {
		final IMarkup<Color> markup = game.gameScreen.getMarkup();
		final Color textColor = getMenuTextColor();
		final Color hlColor = getMenuHighlightColor();
		for (char shortcut : shortcuts) {
			if (0 <= raw.indexOf(shortcut)) {
				return IColoredStrings.colorizeFirstCharIn(raw, markup, textColor, hlColor, shortcuts);
			}
		}
		switch (game.getPlatformHandler().getPlatform()) {
		case ANDROID:
		case APPLE_PHONE:
			/* No keyboard anyway */
			return IColoredStrings.typeset(raw, markup, textColor);
		case DESKTOP:
		case HTML:
			/* Add suffix to show shortcut */
			String result = raw + " (" + shortcuts[0] + ")";
			return IColoredStrings.colorizeFirstCharIn(result, markup, textColor, hlColor, shortcuts);
		}
		throw Exceptions.newUnmatchedISE(game.getPlatformHandler().getPlatform());
	}

	private void addHorizontalSeparator(Table table) {
		final HAssetManager ham = game.gameScreen.getAssetManager();
		final TextureRegion region = ham.getTextureRegion(TextureKind.PIXMAP);
		final TextureRegionActor actor = new TextureRegionActor(getWidth(), 1, region);
		actor.setColor(game.getColorCenter().getWhite());
		table.add(actor).fillX();
		table.row();
	}

}
