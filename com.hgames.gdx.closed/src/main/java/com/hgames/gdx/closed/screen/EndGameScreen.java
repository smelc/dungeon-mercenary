package com.hgames.gdx.closed.screen;

import java.util.List;

import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.hgames.core.game.Game;
import com.hgames.core.game.PlayerService;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.level.Level;
import com.hgames.core.monster.MKind;
import com.hgames.core.persistent.Save;
import com.hgames.core.player.PlayerState;
import com.hgames.core.title.DMTitle;
import com.hgames.core.title.DMTitle.Tier;
import com.hgames.core.title.HTitle;
import com.hgames.core.title.RVETitle.RVELevelIdentifier;
import com.hgames.lib.Exceptions;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.level.IntegerLevelIdentifier;

import squidpony.panel.IColoredString;
import squidpony.squidgrid.gui.gdx.ScreenSizeManager;

/**
 * The end game screen in Dungeon Mercenary and Rogue Versus Evil. In addition,
 * in Rogue Versus Evil it is also the inbetween-dungeons screen.
 * 
 * @author smelC
 */
/*
 * Ideally I'd like to use a white background when winning, and writing in black
 * on it. But it looks bad.
 */
public final class EndGameScreen<I extends ILevelIdentifier> extends AbstractActorScreen<I, Color> {

	private final Game<I, Color> game;
	private final boolean lossOrWin;
	private final int score;

	public EndGameScreen(ScreenInput<I, Color> si, Game<I, Color> game, boolean lossOrWin, int score) {
		super(si);
		this.game = game;
		this.lossOrWin = lossOrWin;
		this.score = score;
	}

	@Override
	protected void afterStageCreation() {
		super.afterStageCreation();
		assert stage != null;
		final Actor zspinner = buildZSpinner(true, -1);
		stage.addActor(zspinner);
		if (stage.getScrollFocus() == null)
			stage.setScrollFocus(zspinner);
		stage.setKeyboardFocus(zspinner);
	}

	@Override
	protected Actor buildMaster() {
		final Table master = new Table();
		master.defaults().align(Align.left);
		final ScreenSizeManager ssm = getScreenSizeManager();
		final float width = ssm.screenWidth;
		master.setWidth(width);

		final PlayerService pservice = game.getPlayerService();
		final List<IAnimate> players = pservice.getPlayers(false);
		final /* @Nullable */ IAnimate player = players.isEmpty() ? null : players.get(0);
		final /* @Nullable */ PlayerState pstate = player == null ? null : pservice.getPlayerState(player);
		final EnumMultiset<MKind> kills = pstate == null ? null : pstate.getKillList();

		final int colspan = 2;

		{
			/* Title */
			final BitmapFont titleFont = getTitleFont();
			final Label title = new Label(msgs.youWinOrLose(!lossOrWin), new LabelStyle(titleFont, getTitleColor()));
			master.add(title).align(Align.center).padBottom(titleFont.getLineHeight()).colspan(colspan);
			master.row();
		}

		final BitmapFont textFont = getTextFont();
		textFont.getData().markupEnabled |= true;

		{
			/* Sentence */
			final IColoredString<Color> text = IColoredString.Impl.<Color>create();

			final HTitle<I> title = getTitle();
			switch (title.getKind()) {
			case DM:
				addDMText(title, player, text);
				break;
			case RVE:
				break;
			}

			if (kills != null && !kills.isEmpty()) {
				/* Kill list introduction */
				text.append(" ");
				text.append(msgs.heresYourKillList(kills.size() != 1));
			}

			final Label label = new Label(text.presentWithMarkup(markup), new LabelStyle(textFont, null));
			label.setWrap(true);
			master.add(label).prefWidth(width).padBottom(textFont.getLineHeight()).colspan(colspan);
			master.row();
		}

		if (kills != null && !kills.isEmpty()) {
			/* Kill list list */
			for (MKind mkind : MKind.values()) {
				final int nbKills = kills.count(mkind);
				if (0 < nbKills)
					addKillLine(master, mkind, nbKills, textFont);
			}
		}

		return master;
	}

	@Override
	protected String getBottomButtonText() {
		return msgs.Continue_();
	}

	@Override
	protected AbstractScreen<I, Color> getNext0() {
		final HTitle<I> title = getTitle();
		switch (title.getKind()) {
		case DM:
			return new StartupScreen<I>(toScreenInput());
		case RVE:
			final PlayerService pservice = game.getPlayerService();
			final IAnimate player = pservice.getFirstPlayer(false);
			if (lossOrWin) {
				assert nbLevels(pservice.getPlayers(false)) == 0;
				final Save<I, Color> save = game.toSave();
				/* Go back to world map. We could propose a quit button too. */
				RewardsScreen.alterStateForWorldMapScreen(player, save);
				return new WorldMapScreen<>(toScreenInput(), save, save.wsave);
			} else {
				/* A win. Is it the whole game ? */
				final Level<?, ?> level = player.getLevel();
				if (level == null)
					assert false;
				else {
					final RVELevelIdentifier rveID = (RVELevelIdentifier) level.getIdentifier();
					if (rveID.toDungeonKind().isLastDungeon())
						/* Won the entire game. FIXME FIXME I should do something special. */
						return new StartupScreen<I>(toScreenInput());
				}
				/* Not won the whole game, going to rewards */
				final Save<I, Color> save = game.toSave();
				assert save.wsave != null;
				return new RewardsScreen<I>(toScreenInput(), save, player, game.getStableRNG());
			}
		}
		throw Exceptions.newUnmatchedISE(title.getKind());
	}

	@Override
	protected AbstractScreen<I, Color> getNextAfterResize() {
		return new EndGameScreen<I>(toScreenInput(), game, lossOrWin, score);
	}

	@Override
	protected boolean isBackButtonKeycode(int keycode) {
		/* Because getBottomButtonText is overridden */
		return Keys.ENTER == keycode || Keys.SPACE == keycode;
	}

	private void addDMText(HTitle<I> title, IAnimate player, IColoredString<Color> text) {
		if (lossOrWin) {
			if (player != null) {
				int level = -1;
				final Level<?, ?> current = player.getLevel();
				if (current != null) {
					final IntegerLevelIdentifier levelID = (IntegerLevelIdentifier) current.getIdentifier();
					final Tier tier = ((DMTitle) title).getTier(levelID);
					switch (tier) {
					case FIRST:
						level = -1;
						break;
					case SECOND:
						level = 0;
						break;
					case THIRD:
						/* Baby you got it going on */
						level = 1;
						break;
					}
				}
				final String desc = msgs.getLoseText(level);
				if (desc != null)
					text.append(desc);
			}
			/* /A loss */
		} else {
			/* A win */
			text.append(msgs.getWinText());
		}
		if (!text.isEmpty())
			text.append(" ");
		text.append(msgs.yourFinalScoreIs(score));
	}

	private void addKillLine(Table master, MKind mkind, int nbKills, BitmapFont textFont) {
		final Label count = new Label(String.valueOf(nbKills), new LabelStyle(textFont, null));
		master.add(count).align(Align.right).padRight(textFont.getData().getGlyph(' ').width);

		final String text = nbKills == 1 ? msgs.presentMonsterKind(mkind) : msgs.plural(mkind);
		final Label desc = new Label(text, new LabelStyle(textFont, null));
		master.add(desc).align(Align.left);

		master.row();
	}

	/** @return The number of players that have a level setj */
	private int nbLevels(List<IAnimate> players) {
		final int nbp = players.size();
		int result = 0;
		for (int i = 0; i < nbp; i++) {
			if (players.get(i).hasLevel())
				result++;
		}
		return result;
	}

}
