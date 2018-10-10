package com.hgames.gdx.closed.screen;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.hgames.core.Utils;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.level.Level;
import com.hgames.core.messages.IMessages;
import com.hgames.core.persistent.Save;
import com.hgames.core.title.HTitle;
import com.hgames.core.title.RVETitle.RVEDungeonKind;
import com.hgames.core.title.RVETitle.RVELevelIdentifier;
import com.hgames.lib.Exceptions;
import com.hgames.rhogue.level.ILevelIdentifier;

public final class RewardsScreen<I extends ILevelIdentifier, T extends Color> extends AbstractActorScreen<I, T> {

	/** The animate to which the reward applies */
	protected final IAnimate animate;
	protected final Save<I, T> save;

	public RewardsScreen(ScreenInput<I, T> si, Save<I, T> save, IAnimate animate) {
		super(si);
		assert save.wsave != null;
		this.save = save;
		this.animate = animate;
	}

	@Override
	protected Actor buildMaster() {
		final Table root = new Table();
		final int nbRewards = getNbRewards();
		for (int i = 0; i < nbRewards; i++) {
			addReward(root, i + 1);
		}
		return root;
	}

	private void addReward(Table root, int idx) {
		// TODO Auto-generated method stub
		
	}

	@Override
	protected AbstractScreen<I, T> getNext0() {
		final HTitle<I> title = getTitle();
		assert title.useWorldMap();
		@SuppressWarnings("unchecked")
		final Save<I, Color> csave = (Save<I, Color>) this.save;
		final ScreenInput<I, T> si = toScreenInput();
		@SuppressWarnings("unchecked")
		final ScreenInput<I, Color> csi = (ScreenInput<I, Color>) si;
		final AbstractScreen<I, Color> result = new WorldMapScreen<I>(csi, csave, csave.wsave);
		@SuppressWarnings("unchecked")
		final AbstractScreen<I, T> sent = (AbstractScreen<I, T>) result;
		return sent;
	}

	@Override
	protected AbstractScreen<I, T> getNextAfterResize() {
		return new RewardsScreen<I, T>(toScreenInput(), save, animate);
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

	private int probability(HTitle<I> title, RewardKind kind, I levelID) {
		switch (title.getKind()) {
		case DM:
			assert false; return 0;
		case RVE:
			final RVELevelIdentifier rveID = (RVELevelIdentifier) levelID;
		}
		throw Utils.newUnmatchedTitle(title);
	}

	private final class RewardsScreenTableStyle {

		// protected final BitmapFont titleFont;
		
	}

	private static enum RewardKind {
		ALLIES,
		ITEMS,
	}


	private final /* non-static */ class RewardTable extends Table {

		protected RewardTable(int rewardIdx) {
			final IMessages msgs = getMessages();
			final BitmapFont textFont = getTextFont();

			final LabelStyle sty = new LabelStyle(textFont, null);
			final Label label = new Label(msgs.bundle_get("Reward") + " #" + String.valueOf(rewardIdx), sty);
			add(label);
		}

	}
}
