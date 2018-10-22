package com.hgames.gdx.closed.screen;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.hgames.core.Utils;
import com.hgames.core.gridelement.IAnimate;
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
		final int nbRewards = getNbRewards();

		final ScreenSizeManager ssm = getScreenSizeManager();
		final float width = ssm.screenWidth;
		root.setWidth(width);

		getTextFont().getData().markupEnabled |= true;
		getTitleFont().getData().markupEnabled |= true;

		final List<List<Skill>> slines = Skill.byLines();

		for (int i = 0; i < nbRewards; i++) {
			addReward(root, width, i + 1, slines);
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
		alterStateForWorldMapScreen(animate, save);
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

	private void addReward(Table root, float totalWidth, int idx, List<List<Skill>> skillLines) {
		final int nbSkillLines = skillLines.size();
		int maxLineSize = 0;
		{
			for (int i = 0; i < nbSkillLines; i++)
				maxLineSize = Math.max(skillLines.get(i).size(), maxLineSize);
		}
		final int skillWidth = (int) Math.floor(((totalWidth * 3) / 4) / nbSkillLines);
		final int skillHeight = skillWidth;
		final PixelsBackend backend = getPixelsBackend(ColorTheme.GREY_CASTLE, skillWidth, skillHeight);

		final HTitle<I> title = getTitle();

		final Table skills = new Table();
		for (int cur = maxLineSize - 1; 0 <= cur; cur--) {
			for (int i = 0; i < nbSkillLines; i++) {
				final List<Skill> line = skillLines.get(i);
				final Skill skill = cur < line.size() ? line.get(cur) : null;
				if (skill == null) {
					/* Line doesn't extend that far, add placeholder */
					skills.add();
				} else {
					final StandaloneTileActor actor = new StandaloneTileActor(title, backend, skill.toTile());
					actor.setSize(skillWidth, skillHeight);
					skills.add(actor).prefWidth(skillWidth).prefHeight(skillHeight);
				}
			}
			skills.row();
		}

		final BitmapFont titleFont = getTitleFont();
		final Cell<Table> skillsCell = root.add(skills);
		final float padding = titleFont.getLineHeight();
		if (1 < idx)
			skillsCell.padTop(padding);
		root.row();

		{
			final String text = msgs.bundle_get("Reward") + " #" + String.valueOf(idx);
			final Label label = UI.newLabel(titleFont, markup, text, getTitleColor());
			root.add(label).colspan(nbSkillLines).padTop(padding);
		}
	}


	// Should match WorldMapScreen::isValidSave
	static void alterStateForWorldMapScreen(IAnimate animate, Save<?, ?> save) {
		animate.setLevel(null); // Forget Level, required by WorldMapScreen
		if (save.depthToLevel != null)
			save.depthToLevel.clear(); // We're going to a new streak of dungeons
		if (save.toAddToNewDepth != null)
			save.toAddToNewDepth.clear();
		if (save.scheduler != null)
			save.scheduler.clear();
	}
}
