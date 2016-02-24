package com.hgames.gdx.screen;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.hgames.shared.Global;
import com.hgames.shared.item.Bomb;
import com.hgames.shared.item.Bomb.BombKind;
import com.hgames.shared.item.IArmor;
import com.hgames.shared.item.IArmor.ArmorKind;
import com.hgames.shared.item.Item;
import com.hgames.shared.item.Potion;
import com.hgames.shared.item.Potion.PotionKind;
import com.hgames.shared.item.Shield;
import com.hgames.shared.item.Shield.ShieldKind;
import com.hgames.shared.item.Weapons;
import com.hgames.shared.messages.EnglishMessages;
import com.hgames.shared.messages.IMessages;
import com.hgames.shared.persistent.Save;

import squidpony.SquidTags;
import squidpony.panel.IColoredString;
import squidpony.squidgrid.Direction;

/**
 * The startup screen, shown when the game is launched.
 * 
 * @author smelC
 */
public class StartupScreen extends AbstractMenuScreen {

	protected boolean loadSave;
	protected/* @Nullable */Save<Color> save = null;

	protected boolean error = false;

	protected boolean NEW_AND_CONTINUE = false;

	public StartupScreen(ScreenInput<Color> si) {
		super(si);
		this.loadSave = ipd.hasSave();

		// To have log in HTML
		// Gdx.app.setLogLevel(Application.LOG_INFO);
	}

	@Override
	public AbstractScreen<Color> getNext0() {
		return error ? new StartupScreen(toScreenInput()) : new GameScreen(toScreenInput(), save);
	}

	@Override
	protected AbstractMenuScreen getNextAfterResize() {
		return new StartupScreen(toScreenInput());
	}

	@Override
	protected List<IColoredString<Color>> buildButtonsText(IMessages msgs) {
		final List<IColoredString<Color>> result = new ArrayList<IColoredString<Color>>(3);
		final Color color = hcc.getDefaultTextColor();
		if (NEW_AND_CONTINUE) {
			/*
			 * We always propose to start a new game, even if there's a save.
			 * This makes sure players can always play, even if loading the save
			 * crashes.
			 */
			result.add(new IColoredString.Impl<Color>(msgs.newGame(), color));
			if (loadSave)
				result.add(new IColoredString.Impl<Color>(msgs.continue_(), color));
		} else {
			result.add(new IColoredString.Impl<Color>(loadSave ? msgs.continue_() : msgs.newGame(), color));
		}
		result.add(new IColoredString.Impl<Color>(msgs.credits(), color));
		if (EnglishMessages.ITCH_IMAGE) {
			final IColoredString.Impl<Color> symbols = IColoredString.Impl.create();
			{
				final List<Item> items = new ArrayList<>();
				for (PotionKind pk : PotionKind.values())
					items.add(new Potion.Impl(pk, 1));
				items.add(Weapons.WARHAMMER.clone());
				items.add(Weapons.WARHAMMER.clone());
				items.add(new Shield.Impl(ShieldKind.HEAVY_METAL_SHIELD, null));
				items.add(new IArmor.Impl(ArmorKind.PLATE, null));
				items.add(new Shield.Impl(ShieldKind.HEAVY_METAL_SHIELD, null));
				items.add(Weapons.WARHAMMER.clone());
				items.add(Weapons.WARHAMMER.clone());
				for (BombKind bk : BombKind.values())
					items.add(Bomb.Impl.unplantedBomb(bk));

				for (Item item : items)
					symbols.append(item.toDraw(), hcc.getColor(item));
			}
			result.add(symbols);
		} else
			result.add(new IColoredString.Impl<Color>(msgs.quit(), color));
		return result;
	}

	@Override
	protected void postPanelBuildHook() {
		final Color color = hcc.getDefaultTextColor();
		final int w = buttonsPanel.getGridWidth();
		final int vlen = Global.VERSION.length() + 1;
		if (vlen <= w) {
			buttonsPanel.putBottomLeft(IColoredString.Impl.<Color> create("V" + Global.VERSION, null));

			final IColoredString<Color> legend = new IColoredString.Impl<Color>();
			legend.append("Coded with ", color);
			legend.append("♥", colorCenter.get(255, 0, 0));
			legend.append(" by smelC", color);

			if (vlen + 1 + legend.length() <= w)
				buttonsPanel.putBottomRight(legend);
		}
		super.postPanelBuildHook();
	}

	@Override
	protected Direction getSlidingDirection() {
		return Direction.NONE;
	}

	@Override
	protected void selectedButton(int i) {
		if (NEW_AND_CONTINUE) {
			/*
			 * I know that some of these tests on 'loadSave' are redundant, but
			 * they make the code clearer
			 */
			if (i == 0) {
				if (loadSave)
					ipd.destroyCurrentSave();
				/* This'll trigger the creation of a GameScreen */
				dispose();
			} else if (i == 1 && loadSave)
				loadGame();
			else if ((i == 1 && !loadSave) || (i == 2 && !loadSave))
				credits();
			else if ((i == 2 && !loadSave) || (i == 3 && !loadSave))
				quit();
			else
				Gdx.app.log(SquidTags.SCREEN,
						"Unknown button index: " + i + " in " + getClass().getSimpleName());
		} else {
			if (i == 0) {
				if (loadSave)
					loadGame();
				/* This'll trigger the creation of a GameScreen */
				dispose();
			} else if (i == 1)
				credits();
			else if (i == 2)
				quit();
			else
				Gdx.app.log(SquidTags.SCREEN,
						"Unknown button index: " + i + " in %s" + getClass().getSimpleName());
		}
	}

	protected void loadGame() {
		if (ipd.canSave())
			save = ipd.load();
		assert loadSave;
		if (save == null) {
			buttonsPanel.putBottomRight(
					IColoredString.Impl.<Color> create("Ooops I could not load the save file", null));
			/*
			 * Not very nice, but hey you need to be able to create a new game
			 * again
			 */
			ipd.destroyCurrentSave();
			error = true;
		}
	}

	protected void credits() {
		/* 'Credits' CH Implement me */
	}

	protected void quit() {
		ipd.quit();
	}
}
