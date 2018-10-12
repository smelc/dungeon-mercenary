package com.hgames.gdx.closed.screen;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.hgames.core.Utils;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.IItemGenerator;
import com.hgames.core.item.Item;
import com.hgames.core.level.Level;
import com.hgames.core.persistent.RVEWorldSave;
import com.hgames.core.persistent.Save;
import com.hgames.core.rogueversusevil.RVEItemGenerator;
import com.hgames.core.title.HTitle;
import com.hgames.core.title.RVETitle.RVEDungeonKind;
import com.hgames.core.title.RVETitle.RVELevelIdentifier;
import com.hgames.gdx.closed.UI;
import com.hgames.lib.Exceptions;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidgrid.gui.gdx.ScreenSizeManager;
import squidpony.squidmath.IRNG;

public final class RewardsScreen<I extends ILevelIdentifier> extends AbstractActorScreen<I, Color> {

	/** The animate to which the reward applies */
	protected final IAnimate animate;
	protected final IRNG stable;
	protected final Save<I, Color> save;
	private /*@Nullable*/ List<List<Item>> rewards;

	public RewardsScreen(ScreenInput<I, Color> si, Save<I, Color> save, IAnimate animate, IRNG stable) {
		super(si);
		assert save.wsave != null;
		this.save = save;
		this.animate = animate;
		this.stable = stable;
	}

	@Override
	protected Actor buildMaster() {
		final Table root = new Table();
		root.defaults().spaceBottom(getTextFont().getLineHeight());
		final int nbRewards = getNbRewards();

		final ScreenSizeManager ssm = getScreenSizeManager();
		final float width = ssm.screenWidth;
		root.setWidth(width);

		final HTitle<I> title = getTitle();

		getTextFont().getData().markupEnabled |= true;
		getTitleFont().getData().markupEnabled |= true;

		I levelID = null;
		if (animate.hasLevel()) {
			final Level<?, ?> level = animate.getLevel();
			final ILevelIdentifier levelID_ = level.getIdentifier();
			@SuppressWarnings("unchecked")
			final I iLevelID = (I) levelID_;
			levelID = iLevelID;
			final IItemGenerator<I> ig = save.lg.getItemGenerator(levelID);
			switch (title.getKind()) {
			case DM:
				assert false;
				break;
			case RVE:
				final RVEWorldSave rsave = (RVEWorldSave) save.wsave.gameSpecific;
				final RVELevelIdentifier rveLevelID = (RVELevelIdentifier) levelID;
				final RVEItemGenerator rveIG = (RVEItemGenerator) ig;
				/* Theoretically we should redo the Save here, because we alter the stable rng */
				// 4 possible lists of items per reward
				rewards = rsave.getRewards(stable, rveIG, rveLevelID.toDungeonKind(), nbRewards * 4);
				break;
			}
		}
		else
			levelID = null;

		for (int i = 0; i < nbRewards; i++) {
			addReward(root, width, i + 1);
			root.row();
		}

		return root;
	}

	@Override
	protected String getBottomButtonText() {
		return msgs.Continue_();
	}

	@Override
	protected AbstractScreen<I, Color> getNext0() {
		final HTitle<I> title = getTitle();
		assert title.useWorldMap();
		final ScreenInput<I, Color> si = toScreenInput();
		return new WorldMapScreen<I>(si, this.save, this.save.wsave);
	}

	@Override
	protected AbstractScreen<I, Color> getNextAfterResize() {
		return new RewardsScreen<I>(toScreenInput(), save, animate, stable);
	}

	protected int getNbRewards() {
		final Level<?, ?> level = animate.getLevel();
		final ILevelIdentifier levelID = level == null ? null : level.getIdentifier();
		final int default_ = 1;
		if (levelID == null) {
			assert false;
			return default_;
		}
		final HTitle<I> title = getTitle();
		switch (title.getKind()) {
		case DM:
			assert false;
			return default_;
		case RVE:
			final RVELevelIdentifier rveID = (RVELevelIdentifier) levelID;
			final RVEDungeonKind rveDungeon = rveID.toDungeonKind();
			switch (rveDungeon) {
			case EVIL:
				/* Because should go to endgame screen */
				assert false;
				return 3;
			case OGRES_N_TROLLS:
			case UNDEAD_HARD:
				return 4;
			case KOBOLDS:
			case RATS:
				return 2;
			case GOBLINS:
			case ORCS:
			case UNDEAD_EASY:
				return 3;
			}
			throw Exceptions.newUnmatchedISE(rveDungeon);
		}
		throw Utils.newUnmatchedTitle(title);
	}

	private void addReward(Table root, float width, int idx) {
		{
			final String text = msgs.bundle_get("Reward") + " #" + String.valueOf(idx);
			final Label label = UI.newLabel(getTitleFont(), markup, text, getTitleColor());
			root.add(label).prefWidth(width / 4);
		}
		{
			final Table menu = new Table();
			final TextButton but1 = new TextButton(msgs.bundle_get("Items"), getTextButtonStyle());
			final TextButton but2 = new TextButton(msgs.bundle_get("Skills"), getTextButtonStyle());
			menu.add(but1);
			menu.row();
			menu.add(but2);
			root.add(menu).prefWidth(width / 4);
		}
	}

	private TextButtonStyle getTextButtonStyle() {
		final TextButtonStyle sty = new TextButtonStyle();
		sty.font = getTextFont();
		final HColorCenter<Color> hcc = getColorCenter();
		sty.checkedFontColor = hcc.getFocusColor();
		sty.disabledFontColor = hcc.getDisabledButtonColor();
		return sty;
	}

}
