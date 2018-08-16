package com.hgames.core.level.placement;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.game.IQuestGenerator;
import com.hgames.core.group.IGroup.GroupKind;
import com.hgames.core.level.DungeonPrepper;
import com.hgames.core.level.ILevelBuildingInstructions;
import com.hgames.core.level.Level;
import com.hgames.core.level.LevelGenerator;
import com.hgames.core.level.LevelPlacement;
import com.hgames.core.level.QuestKind;
import com.hgames.core.level.specialroom.SpecialRoomCreator;
import com.hgames.core.monster.AI.AIState;
import com.hgames.core.monster.HMonstersFactory;
import com.hgames.core.monster.MKind;
import com.hgames.core.monster.MoverKind;
import com.hgames.core.team.Team;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.level.IntegerLevelIdentifier;
import com.hgames.rhogue.zone.Zone;

import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * If possible, prefer using the {@link SpecialRoomCreator} interface and its
 * friends; instead of this installer. This one's good for quests that span
 * multiple rooms. It's there for historical reasons.
 * 
 * @author smelC
 */
public class QuestsInstaller<I extends ILevelIdentifier> extends LevelPlacement<I> {

	protected final EnumMultiset<QuestKind> questsDone;

	public QuestsInstaller(Level<I, ?> level, ILevelBuildingInstructions instructions,
			IRNG stable, IRNG detail,
			EnumMultiset<QuestKind> questsDone) {
		super(level, instructions, stable, detail);
		this.questsDone = questsDone;
	}

	/**
	 * This method fills {@link #questsDone}.
	 * 
	 * @param lg
	 * @param gmap
	 * @param questsDone
	 * @return Whether a cemetary was placed.
	 */
	/* We don't need to record monsters, because they are engraved */
	public boolean placeCemetery(LevelGenerator<I, ?> lg, HMonstersFactory hatchery, DungeonPrepper gmap) {
		if (!level.levelKind.acceptsQuests())
			return false;

		final IQuestGenerator<I> qg = lg.getQuestGenerator();
		final /* @Nullable */ EnumMultiset<QuestKind> quests = qg.getQuests(level.getIdentifier());
		final boolean doIt = quests != null && quests.contains(QuestKind.CEMETERY);

		if (!doIt)
			return false;

		final List<? extends Zone> grasses = gmap.getDungeon().getGrassPools();
		if (grasses.isEmpty()) {
			Global.infoLog(Tags.GENERATION, "Could not honor request to place a " + QuestKind.CEMETERY + " quest");
			return false;
		}

		final int min = GroupKind.SKELETON_GROUP.getMinSize();
		final int max = GroupKind.SKELETON_GROUP.getMaxSize();
		/* We want a monsterless cemetery at depth 1, just for the demo */
		final I levelID = level.getIdentifier();
		final boolean first = (levelID instanceof IntegerLevelIdentifier)
				&& ((IntegerLevelIdentifier) levelID).isFirst();
		final int nbMonsters = first ? 0 : stable.between(min, max + 1);

		final int nbg = grasses.size();

		for (int i = 0; i < nbg; i++) {
			final Zone grass = grasses.get(i);
			if (placeCemetery0(hatchery, grass, nbMonsters)) {
				questsDone.add(QuestKind.CEMETERY);
				return true;
			}
		}

		/* Retry with the minimum number of monsters */

		for (int i = 0; i < nbg; i++) {
			final Zone grass = grasses.get(i);
			if (placeCemetery0(hatchery, grass, min)) {
				questsDone.add(QuestKind.CEMETERY);
				return true;
			}
		}

		Global.infoLog(Tags.GENERATION, "Could not honor request to place a " + QuestKind.CEMETERY
				+ " quest, because patchs of grasses where too small");
		return false;
	}

	private boolean placeCemetery0(HMonstersFactory hatchery, Zone grass, int nbMonsters) {
		if (grass.size() * 2 < nbMonsters)
			/* Not large enough */
			return false;

		final List<Coord> availables = grass.getAll(false);
		int nbm = 0;

		final MKind mkind = MKind.SKELETON;
		final MoverKind movek = mkind.toMoverKind();

		int remaining = nbMonsters;
		/* Place monsters */
		nextMonster: while (0 < remaining) {
			for (Coord c : stable.getRandomStartIterable(availables)) {
				if (placeCorpse(null, movek, c, true)) {
					placeCorpse(hatchery.create(Team.MONSTERS, MKind.SKELETON, AIState.WANDERING), movek, c,
							false);
					/*
					 * No need to fill level#monsters, coz it's an engraved monster.
					 */
					remaining--;
					nbm++;
					continue nextMonster;
				}
			}
			/*
			 * Could not place the monster, there's no point trying the next ones
			 */
			break;
		}

		/*
		 * Now place tomb symbols. They are placed randomly, but we make sure that there
		 * are no two tombs adjacent.
		 */

		/* As many tombs as monsters */
		int nbTombs = nbMonsters == 0 ? /* We're at depth 1 */ 3 : (nbMonsters - remaining);

		final Set<Coord> tombs = new HashSet<Coord>(nbTombs);

		nextTomb: while (0 < nbTombs) {
			for (Coord c : stable.getRandomStartIterable(availables)) {
				/* 'true' or 'false' should not matter */
				if (Utils.isAdjacent(tombs, c.x, c.y, true) == null && placeTomb(c, true, true)) {
					final boolean done = placeTomb(c, true, false);
					assert done;
					tombs.add(c);
					nbTombs--;
					availables.remove(c);
					continue nextTomb;
				}
			}
			/* Could not place the requested number of tombs */
			break;
		}

		if (Global.DEBUG) {
			final int nbt = tombs.size();
			Global.infoLog(Tags.GENERATION, "Placed a cemetary with " + nbm + " monster" + (nbm == 1 ? "" : "s")
					+ " and " + nbt + " tomb" + (nbt == 1 ? "" : "s"));
		}

		/* No monsters were required, or monsters were placed */
		return nbMonsters == 0 || 0 < nbm;
	}
}
