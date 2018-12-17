package com.hgames.gdx.closed.screen;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.ui.Cell;
import com.badlogic.gdx.scenes.scene2d.ui.Container;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Label.LabelStyle;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.backend.tiles.Tile;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.item.misc.MiscItem;
import com.hgames.core.level.Level;
import com.hgames.core.level.colors.ColorTheme;
import com.hgames.core.persistent.Save;
import com.hgames.core.player.PlayerState;
import com.hgames.core.player.Skill;
import com.hgames.core.title.HTitle;
import com.hgames.core.title.RVETitle.RVEDungeonKind;
import com.hgames.core.title.RVETitle.RVELevelIdentifier;
import com.hgames.gdx.closed.UI;
import com.hgames.gdx.closed.backend.pixels.IPixelsBackend;
import com.hgames.gdx.closed.backend.pixels.PixelsBackend;
import com.hgames.gdx.closed.backend.pixels.StandaloneTileActor;
import com.hgames.gdx.closed.widget.CounterInc;
import com.hgames.lib.Exceptions;
import com.hgames.lib.collection.list.Lists;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidgrid.gui.gdx.ScreenSizeManager;
import squidpony.squidmath.IRNG;

public final class RewardsScreen<I extends ILevelIdentifier> extends AbstractActorScreen<I, Color> {

	/** The animate to which the reward applies */
	protected final IAnimate animate;
	protected final IRNG stable;
	protected final Save<I, Color> save;

	private Label premainings;

	private CounterInc attackCounter;
	private CounterInc evasionCounter;

	private short attackStat;
	private short evasionStat;

	/** Remaining points to spend */
	private short points;

	private final List<SkillActor> skillsActors;
	private final List<Label> skillsLabels;

	/** The costs of picking up a skill */
	private static final short SKILL_COST = 2;

	public RewardsScreen(ScreenInput<I, Color> si, Save<I, Color> save, IAnimate animate, IRNG stable) {
		super(si);
		assert save.wsave != null;
		this.save = save;
		this.animate = animate;
		this.stable = stable;

		this.skillsActors = Lists.newArrayList();
		this.skillsLabels = Lists.newArrayList();
	}

	@Override
	protected void afterStageCreation() {
		updateBackDisability();
		updateRemainingPoints();
	}

	@Override
	protected void beforeStageFilling() {
		final LabelStyle style = new LabelStyle(getTextFont(),
											    getColorCenter().getWhite());
		premainings = new Label(getRemainingsLabel(), style);
		final Container<Actor> container = new Container<Actor>(premainings);
		container.setBackground(getBackground());
		final ScreenSizeManager ssm = getScreenSizeManager();
		container.setSize(ssm.screenWidth, premainings.getHeight());
		container.setPosition(ssm.screenWidth / 2,
								ssm.screenHeight - (premainings.getHeight() / 2),
								Align.center);
		stage.addActor(container);
	}

	@Override
	protected Actor buildMaster() {
		final Table root = new Table();
		int nbRewards = getNbRewards();

		points = (short) (nbRewards * 2);

		final ScreenSizeManager ssm = getScreenSizeManager();
		final float width = ssm.screenWidth;
		root.setWidth(width);

		getTextFont().getData().markupEnabled |= true;
		getTitleFont().getData().markupEnabled |= true;

		final List<List<Skill>> slines = Skill.byLines();

		int i = 0;

		final Table stats = new Table();
		addStatChanges(stats);
		root.add(stats).align(Align.left).prefWidth(width);
		root.row();
		i++;
		nbRewards--;

		while(0 < nbRewards) {
			addReward(root, width, i + 1, slines);
			root.row();
			nbRewards--;
			i++;
		}

		return root;
	}

	@Override
	protected String getBottomButtonText() {
		return msgs.Continue_();
	}

	@Override
	protected AbstractScreen<I, Color> getNext0() {
		commitChanges();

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
		final PixelsBackend<Color> backend = getPixelsBackend(ColorTheme.GREY_CASTLE, skillWidth, skillHeight);

		final HTitle<I> title = getTitle();

		final Color skillColor = getSkillActorColor(true, false);

		final Table skills = new Table();
		for (int cur = maxLineSize - 1; 0 <= cur; cur--) {
			for (int i = 0; i < nbSkillLines; i++) {
				final List<Skill> line = skillLines.get(i);
				final Skill skill = cur < line.size() ? line.get(cur) : null;
				if (skill == null) {
					/* Line doesn't extend that far, add placeholder */
					skills.add();
				} else {
					final SkillActor actor = new SkillActor(title, backend, skill.toTile(), skill);
					actor.setColor(skillColor);
					actor.setSize(skillWidth, skillHeight);
					skills.add(actor).prefWidth(skillWidth).prefHeight(skillHeight);
					skillsActors.add(actor);
					actor.addListener(new ClickListener() {
						@Override
						public void clicked(InputEvent event, float x, float y) {
							if (!actor.selected) {
								if (actor.otherSelectedInTable) {
									// Changing skill in this table
									points += SKILL_COST; // will get reduced right away
									actor.otherSelectedInTable = false;
								} else {
									if (points < SKILL_COST) return; // Not toggling, no points left
								}
							}
							actor.selected = !actor.selected;
							final boolean selected = actor.selected;
							if (selected) { points -= SKILL_COST; }
							else { points += SKILL_COST; }
							for (SkillActor other : skillsActors) {
								if (other == actor) continue;
								if (selected) {
									other.selected = false;
									other.otherSelectedInTable = true;
								} else {
									other.otherSelectedInTable = false;
								}
							}
							updatePlusNBackDisabilities();
							updateRemainingPoints();
							updateSkillsActorsSelectdness();
						}
					});
				}
			}
			skills.row();
		}

		final BitmapFont titleFont = getTitleFont();
		final Cell<Table> skillsCell = root.add(skills);
		final float padding = getBigVerticalPadding();
		if (1 < idx)
			skillsCell.padTop(padding);
		root.row();

		{
			final String text = msgs.bundle_get("Reward") + " #" + String.valueOf(idx) +
								": " + msgs.bundle_get("reward_pick_a_skill") +
								(Global.DEMO ? " - Not Working in DEMO" : "");
			final Label label = UI.newLabel(titleFont, text);
			label.setColor(getSkillActorColor(false, false));
			root.add(label).colspan(nbSkillLines).padTop(padding);
			skillsLabels.add(label);
		}
	}

	private void addStatChanges(Table stats) {
		attackStat = animate.getAttack();
		evasionStat = animate.getEvasion();

		addStatChanges(stats, true);
		final int colspan = addStatChanges(stats, false);

		final String text = msgs.bundle_get("Reward") + " #1: " + msgs.bundle_get("stat_enhance");
		final Label title = UI.newLabel(getTitleFont(), text, getTitleColor());
		stats.add(title).align(Align.center).colspan(colspan)
			 .padTop(getBigVerticalPadding());
	}

	private int addStatChanges(Table stats, final boolean attackOrEvasion) {
		final BitmapFont font = getTextFont();
		String text = msgs.bundle_get(attackOrEvasion ? "Attack" : "Evasion");
		text += " ";
		String doc = "(" + msgs.bundle_get("stat_" + (attackOrEvasion ? "attack" : "evasion") + "_doc") + ")";
		text +=   markup.getMarkup(getDisabledColorForGreyBG())
				+ doc
				+ markup.closeMarkup();
		int colspan = 0;
		stats.add(UI.newLabel(font, text)).align(Align.left);
		colspan++;
		final LabelStyle sty = new LabelStyle();
		sty.font = font;
		final HColorCenter<Color> hcc = getColorCenter();
		sty.fontColor = hcc.getWhite();
		final Label label = new Label(String.valueOf(attackOrEvasion ? attackStat : evasionStat),
									  sty);
		// stats.add(label).padLeft(font.getSpaceWidth());
		// colspan++;
		final CounterInc chooser = new CounterInc(hcc, font, false, label) {
			@Override
			protected void pressed(boolean plusOrMinus) {
				final short base = attackOrEvasion ? animate.getAttack() :
												     animate.getEvasion();
				final short now = attackOrEvasion ? attackStat : evasionStat;
				final short novel = (short) (now + (plusOrMinus ? 1 : -1));
				/* Update UI */
				label.setText(String.valueOf(novel));
				assert base <= novel;
				/* Update runtime */
				if (plusOrMinus) { assert points > 0; points--; }
				else 			   points++;
				if (attackOrEvasion) attackStat = novel;
				else				 evasionStat = novel;
				/* Update disabledness */
				sty.fontColor = base == novel ? hcc.getWhite() : hcc.get(0, 255, 0);
				updatePlusNBackDisabilities();
				setDisabled(minus, base == novel);
				/* Update label */
				updateRemainingPoints();
			}

		};
		if (attackOrEvasion) attackCounter = chooser;
		else			     evasionCounter = chooser;
		chooser.minus.setDisabled(true);
		chooser.setDisabledFontColor(getDisabledColorForGreyBG());
		stats.add(chooser).padLeft(font.getSpaceXadvance() * 3);
		colspan++;
		stats.row();

		return colspan;
	}

	private void commitChanges() {
		if (attackStat != animate.getAttack()) {
			Global.infoLog(Tags.GAME, "Setting attack: " + attackStat + " (was " + animate.getAttack() + ")");
			animate.setAttack(attackStat);
		}
		if (evasionStat != animate.getEvasion()) {
			Global.infoLog(Tags.GAME, "Setting evasion: " + evasionStat + " (was " + animate.getEvasion() + ")");
			animate.setEvasion(evasionStat);
		}
	}

	private float getBigVerticalPadding() {
		return getTitleFont().getLineHeight() / 2;
	}

	private String getRemainingsLabel() {
		final StringBuilder result = new StringBuilder();
		result.append(msgs.bundle_get("reward_points_to_spend"));
		result.append(": ");
		final HColorCenter<Color> hcc = getColorCenter();
		result.append(markup.getMarkup(points == 0 ? hcc.getMessagesRedish()
									    		   : hcc.get(0, 255, 0)));
		result.append(String.valueOf(points));
		result.append(markup.closeMarkup());
		return result.toString();
	}

	private Color getSkillActorColor(boolean imageOrLabel, boolean disabled) {
		if (disabled)
			return getDisabledColorForGreyBG();
		else {
			final HColorCenter<Color> hcc = getColorCenter();
			return imageOrLabel ? hcc.getWhite() : getTitleColor();
		}
	}

	private void setDisabled(TextButton button, boolean val) {
		button.setDisabled(val);
		if (!val)
			// Required for font color to update
			button.getStyle().fontColor = getColorCenter().getWhite();
	}

	private void updateBackDisability() {
		setDisabled(back, points != 0);
	}

	private void updatePlusNBackDisabilities() {
		final boolean noPoints = points == 0;
		setDisabled(attackCounter.plus, noPoints);
		setDisabled(evasionCounter.plus, noPoints);
		updateBackDisability();
	}

	private void updateRemainingPoints() {
		premainings.setText(getRemainingsLabel());

		final boolean noSkill = points < SKILL_COST;
		Color color = getSkillActorColor(true, noSkill);
		for (SkillActor actor : skillsActors) {
			if (actor.otherSelectedInTable || actor.selected)
				/* Managed in another manner */
				continue;
			actor.setColor(color);
		}

		color = getSkillActorColor(false, noSkill);
		for (Label actor : skillsLabels)
			actor.setColor(color);
	}

	private void updateSkillsActorsSelectdness() {
		final HColorCenter<Color> hcc = getColorCenter();
		
		for (SkillActor actor : skillsActors) {
			if (actor.selected)
				actor.setColor(hcc.get(0, 255, 0));
			else if (actor.otherSelectedInTable || points < SKILL_COST)
				actor.setColor(getDisabledColorForGreyBG());
			else
				actor.setColor(hcc.getWhite());
		}
	}

	// Should match WorldMapScreen::isValidSave
	static void alterStateForWorldMapScreen(IAnimate animate, Save<?, ?> save) {
		final Level<?, ?> level = animate.getLevel();
		final IInventory inventory = animate.getInventory();
		if (level != null && inventory != null) {
			/* Remove all keys from the the previous dungeon */
			final List<MiscItem> miscs = inventory.getMiscs();
			if (miscs != null) {
				for (MiscItem misc: new ArrayList<MiscItem>(miscs)) {
					switch (misc.getMiscItemKind()) {
					case KEY: inventory.removeNonStackable(misc); continue;
					default:  assert false; continue;
					}
				}
			}
		}
		animate.setLevel(null); // Forget Level, required by WorldMapScreen
		if (save.depthToLevel != null)
			save.depthToLevel.clear(); // We're going to a new streak of dungeons
		if (save.toAddToNewDepth != null)
			save.toAddToNewDepth.clear();
		if (save.scheduler != null)
			save.scheduler.clear();
		if (save.pstates != null) {
			final PlayerState ps = save.pstates.get(animate);
			if (ps != null) ps.clearKillList();
		}
	}

	private static final class SkillActor extends StandaloneTileActor {

		@SuppressWarnings("unused")
		protected final Skill skill;
		public boolean selected = false;
		public boolean otherSelectedInTable = false;

		protected SkillActor(HTitle<?> title, IPixelsBackend pixelsMapBackend, Tile tile, Skill skill) {
			super(title, pixelsMapBackend, tile);
			this.skill = skill;
		}
		
	}
}
