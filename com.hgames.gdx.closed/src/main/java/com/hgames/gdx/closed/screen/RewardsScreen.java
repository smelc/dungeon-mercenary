package com.hgames.gdx.closed.screen;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton.TextButtonStyle;
import com.badlogic.gdx.utils.Align;
import com.hgames.core.Utils;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.Item;
import com.hgames.core.level.Level;
import com.hgames.core.level.colors.ColorTheme;
import com.hgames.core.persistent.Save;
import com.hgames.core.player.Skill;
import com.hgames.core.title.HTitle;
import com.hgames.core.title.RVETitle.RVEDungeonKind;
import com.hgames.core.title.RVETitle.RVELevelIdentifier;
import com.hgames.gdx.closed.UI;
import com.hgames.gdx.closed.backend.pixels.PixelsBackend;
import com.hgames.gdx.closed.backend.pixels.StandaloneTileActor;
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
		final float height = ssm.screenHeight;

		getTextFont().getData().markupEnabled |= true;
		getTitleFont().getData().markupEnabled |= true;

		final List<List<Skill>> slines = Skill.byLines();

		for (int i = 0; i < nbRewards; i++) {
			addReward(root, width, ssm.screenHeight, i + 1, nbRewards, slines);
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

	private void addReward(Table root, float totalWidth, float totalHeight, int idx, int nbRewards, List<List<Skill>> skillLines) {
		{
			final String text = msgs.bundle_get("Reward") + " #" + String.valueOf(idx);
			final Label label = UI.newLabel(getTitleFont(), markup, text, getTitleColor());
			root.add(label).prefWidth(totalWidth / 4);
		}
		{
			final int nbSkillLines = skillLines.size();
			int maxLineSize = 0;
			{
				for (int i = 0; i < nbSkillLines; i++)
					maxLineSize = Math.max(skillLines.get(i).size(), maxLineSize);
			}
			final float skillsTableWidth = (totalWidth / 4) * 3;
			final int skillWidth = getCellSize() * 2; // (int) Math.floor(skillsTableWidth / maxLineSize);
			final int skillHeight = skillWidth;
			final PixelsBackend backend = getPixelsBackend(ColorTheme.GREY_CASTLE, skillWidth, skillHeight);

			final Table skills = new Table();
			skills.defaults().align(Align.left);
			for (int i = 0; i < nbSkillLines; i++) {
				System.out.println("Adding line " + i);
				final List<Skill> line = skillLines.get(i);
				final int lineSize = line.size();
				for (int j = 0; j < lineSize; j++) {
					System.out.println("Adding skill " + j + " in line " + i);
					final Skill skill = line.get(j);
					final StandaloneTileActor actor = new StandaloneTileActor(backend, skill.toTile());
					actor.setSize(skillWidth, skillHeight);
					final boolean lastInLine = j == (lineSize - 1);
					skills.add(actor).prefWidth(skillWidth).colspan(lastInLine ? 1 : maxLineSize - lineSize);
				}
				skills.row();
			}
			skills.setSize(skillsTableWidth, nbSkillLines * skillHeight);
			root.add(skills).prefWidth(skillsTableWidth); // .prefHeight(totalHeight / nbRewards);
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
