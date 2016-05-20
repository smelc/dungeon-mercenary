package com.hgames.shared.level;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import com.hgames.shared.Global;
import com.hgames.shared.Utils;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.gridelement.IStackedGridElements;
import com.hgames.shared.gridelement.LiquidOrPlant;
import com.hgames.shared.group.IGroup;
import com.hgames.shared.item.IItemGenerator;
import com.hgames.shared.item.Item;
import com.hgames.shared.level.IQuest.QuestKind;
import com.hgames.shared.level.IQuest.QuestUtil;
import com.hgames.shared.level.MapGenerator.GeneratedMap;
import com.hgames.shared.monster.MKind;
import com.hgames.shared.monster.MonsterAIState;

import squidpony.SquidTags;
import squidpony.squidgrid.iterator.SquidIterators;
import squidpony.squidgrid.mapping.DungeonUtility;
import squidpony.squidgrid.mapping.Rectangle;
import squidpony.squidmath.Coord;
import squidpony.squidmath.RNG;

/**
 * Placement in instances of {@link Level}
 * 
 * @author smelC
 */
public class LevelPlacement {

	protected final Level<?> level;

	protected final RNG stable;
	protected final RNG detail;

	protected final int width;
	protected final int height;

	LevelPlacement(Level<?> level, RNG stable, RNG detail) {
		this.level = level;

		this.stable = stable;
		this.detail = detail;

		this.width = level.grid.map.length;
		this.height = width == 0 ? 0 : level.grid.map[0].length;
	}

	/**
	 * @param p
	 * @param nb
	 *            The group's size.
	 * @return Whether a group can be placed around {@code p}.
	 */
	private boolean canPlaceGroupAround(Coord p, int nb, boolean waterborn) {
		final int width = level.rawMap.length;
		final int height = width == 0 ? 0 : level.rawMap[0].length;
		final Iterator<Coord> gi = new SquidIterators.AroundCounterClockWise(width, height, p);
		int remains = nb;
		final IStackedGridElements[][] map = level.grid.map;
		while (gi.hasNext() && 0 < remains) {
			final Coord q = gi.next();
			if (map[q.x][q.y].canPutWalker(waterborn))
				remains--;
		}
		return remains == 0;
	}

	private boolean canPutFire(List<Coord> cs) {
		final int sz = cs.size();
		for (int i = 0; i < sz; i++) {
			final Coord c = cs.get(i);
			if (canPutFire(c.x, c.y))
				return true;
		}
		return false;
	}

	private boolean canPutFire(int x, int y) {
		final IStackedGridElements[][] map = level.grid.map;
		if (!DungeonUtility.inLevel(map, x, y))
			return false;
		final IStackedGridElements sge = map[x][y];
		switch (sge.getKind()) {
		case STACKABLE:
			final IStackedGridElements.Stackable stack = (IStackedGridElements.Stackable) sge;
			if (stack.getDoorStatus().isDoor())
				return false;
			if (stack.getWalker() != null)
				return false;
			if (stack.getRider() != null)
				return false;
			if (stack.getOnFloor() != null)
				return false;
			final LiquidOrPlant lop = stack.getLiquidOrPlant();
			if (lop != null) {
				switch (lop.kind) {
				case LAVA:
				case SHALLOW_WATER:
				case WATER:
					return false;
				case GRASS:
				case GRAVAS:
				case MUD:
					break;
				}
			}
			return stack.getFireStatus() == null;
		case WALL:
			return false;
		}
		throw Utils.newUnmatchedISE(sge.getKind());
	}

	private boolean placeFire(Coord desired, List<Coord> fallback) {
		if (placeFire(desired.x, desired.y))
			return true;
		final int sz = fallback.size();
		for (int i = 0; i < sz; i++) {
			final Coord c = fallback.get(i);
			if (placeFire(c.x, c.y))
				return true;
		}
		return false;
	}

	private boolean placeFire(int x, int y) {
		if (canPutFire(x, y)) {
			final IStackedGridElements sge = level.grid.map[x][y];
			final IStackedGridElements.Stackable stack = (IStackedGridElements.Stackable) sge;
			stack.turnFire(true);
			return true;
		} else
			return false;
	}

	/**
	 * @return Whether the monster could be placed
	 */
	boolean placeDangerousMonster(IItemGenerator iig, GeneratedMap gmap, ZOIComputer zoi,
			IAnimateElement dangerous) {
		final MKind mkind = dangerous.getMonsterKind();
		final boolean waterborn = mkind.isWaterborn();
		/* Place in a room that isn't on the mandatory path */
		int inspected = 0;
		for (Rectangle rectangle : stable.getRandomStartIterable(gmap.getRectangleRooms(level.grid.config))) {
			inspected++;
			if (Rectangle.Utils.containsAny(rectangle, gmap.pathBetweenStairs))
				/* Room is on mandatory path. Skip it. */
				continue;
			if (!canPlaceWalkersIn(1, Rectangle.Utils.cellsList(rectangle), waterborn))
				continue;
			/* Let's do it */
			final Collection<IAnimateElement> monsters = new ArrayList<>(1);
			monsters.add(dangerous);
			placeWalkersIn(monsters, rectangle, null);
			level.putRedCarpet(zoi, detail, rectangle);
			level.redCarpetRooms.add(gmap.getIndex(rectangle));
			/* Book the room */
			gmap.removeRectangleRoom(rectangle);
			/* Put a reward in the room */
			placeItem(iig.getReward(stable), Rectangle.Utils.cells(rectangle));
			return true;
		}
		Global.logIfDebug(SquidTags.GENERATION, "Could not place dangerous monster: " + dangerous + " ("
				+ inspected + " room" + (inspected == 1 ? " was" : "s were") + " inspected)");
		return false;
	}

	/**
	 * @param lg
	 * @param gmap
	 * @param monster
	 * @param group_
	 * @param candidate
	 *            Where to place the group
	 * @param result
	 *            Where to add monsters that have been placed
	 * @return Whether the whole group could be placed
	 */
	boolean placeMonstersGroup(LevelGenerator lg, GeneratedMap gmap, IAnimateElement monster, IGroup group_,
			Coord candidate, Collection<IAnimateElement> result) {
		final Set<IAnimateElement> members = group_.getMembers();
		final int nbMonsters = members.size();
		final MKind mkind = monster.getMonsterKind();
		final boolean waterborn = mkind.isWaterborn();

		final boolean bustCampQuest;
		{
			if (QuestUtil.acceptedGroupKindForBustCampQuest(mkind.getGroupKind())) {
				if (lg.forceOneQuest(level.depth, QuestKind.BUST_CAMP))
					bustCampQuest = true;
				else {
					final int probaBound = lg.questProbability(level.depth, QuestKind.BUST_CAMP);
					bustCampQuest = 0 < probaBound && (stable.nextInt(probaBound) == 0);
				}
			} else
				bustCampQuest = false;
		}

		if (bustCampQuest) {
			/* Let's do a camp */
			for (Rectangle rectangle : stable
					.getRandomStartIterable(gmap.getRectangleRooms(level.grid.config))) {
				/* *2 to be able to place monsters not packed */
				final int rsz = Rectangle.Utils.size(rectangle);
				if (rsz < nbMonsters * 2)
					/* Too small */
					continue;
				final List<Coord> cells = Rectangle.Utils.cellsList(rectangle);
				if (!canPlaceWalkersIn(nbMonsters, cells, waterborn) || !canPutFire(cells))
					continue;
				final List<Coord> shuffle = stable.shuffle(cells);
				final Coord center = Rectangle.Utils.center(rectangle);
				placeFire(center, shuffle);
				placeWalkersIn(members, shuffle.iterator(), result);
				/* Half of the monsters of a camp are sleeping */
				for (IAnimateElement member : members) {
					if (stable.nextBoolean())
						((MonsterAIState) member.getAIState()).setSleeping();
				}
				/* Book the room */
				gmap.removeRectangleRoom(rectangle);
				Global.logIfDebug(SquidTags.GENERATION, "Placed a fire camp with " + members.size()
						+ " members around " + center.x + "," + center.y);
				return true;
			}
			Global.logIfDebug(SquidTags.GENERATION,
					"Could not honer request for " + QuestKind.BUST_CAMP + " quest");
		}

		if (canPlaceGroupAround(candidate, members.size(), waterborn)) {
			level.setWalker(level.grid, candidate, monster);
			result.add(monster);
			final Iterator<Coord> gi = new SquidIterators.AroundCounterClockWise(width, height, candidate);
			final Iterator<IAnimateElement> mit = members.iterator();
			while (gi.hasNext() && mit.hasNext()) {
				final Coord q = gi.next();
				if (level.grid.map[q.x][q.y].canPutWalker(waterborn)) {
					final IAnimateElement member = mit.next();
					level.setWalker(level.grid, q, member);
					result.add(member);
				}
			}
			return true;
		}

		return false;
	}

	private boolean canPlaceWalkersIn(int nb, List<Coord> cells, boolean waterborn) {
		final int csz = cells.size();
		if (csz < nb)
			/* Allocation less quick check */
			return false;
		final IStackedGridElements[][] map = level.grid.map;
		int remains = nb;
		for (int i = 0; i < csz && 0 < remains; i++) {
			final Coord next = cells.get(i);
			if (!DungeonUtility.inLevel(level.rawMap, next))
				continue;
			if (map[next.x][next.y].canPutWalker(waterborn))
				remains--;
		}
		return remains == 0;
	}

	/**
	 * This method must only be called when {@code group} can be placed in
	 * {@code rectangle}. It is the caller's responsibility to book the room and
	 * put red carpet.
	 * 
	 * @param acc
	 *            Where to record monsters that have been placed.
	 */
	private void placeWalkersIn(Collection<IAnimateElement> group, Rectangle rectangle,
			/* @Nullable */
			Collection<IAnimateElement> acc) {
		final Iterator<Coord> places = stable.shuffle(Rectangle.Utils.cellsList(rectangle)).iterator();
		final boolean allPut = placeWalkersIn(group, places, acc);
		if (!allPut)
			Global.log(SquidTags.GENERATION,
					"Could not place all monsters of a Group into a Rectangle. This is a harmless bug.");
	}

	private boolean placeWalkersIn(Collection<IAnimateElement> group, Iterator<Coord> possibles,
			/* @Nullable */ Collection<IAnimateElement> acc) {
		final Iterator<IAnimateElement> monsters = group.iterator();
		while (monsters.hasNext() && possibles.hasNext()) {
			final IAnimateElement monster = monsters.next();
			final boolean waterborn = monster.getMonsterKind().isWaterborn();
			final Coord c = possibles.next();
			if (level.grid.map[c.x][c.y].canPutWalker(waterborn)) {
				level.setWalker(level.grid, c, monster);
				if (acc != null)
					acc.add(monster);
			}
		}
		if (monsters.hasNext()) {
			Global.log(SquidTags.GENERATION,
					"Could not place all monsters into the given area. This is a harmless bug.");
			return false;
		} else
			return true;
	}

	/**
	 * @param item
	 * @param possibilities
	 *            Where {@code item} can be placed.
	 * @return Whether the item could be placed.
	 */
	private boolean placeItem(Item item, Iterator<Coord> possibilities) {
		if (item == null)
			return false;
		while (possibilities.hasNext()) {
			if (placeItem(possibilities.next(), item))
				return true;
		}
		return false;
	}

	/**
	 * @param items
	 * @return The items that have been placed
	 */
	List<Item> placeItems(Collection<? extends Item> items) {
		final List<Item> result = new ArrayList<>(items.size());

		final Iterator<? extends Item> it = items.iterator();
		nextItem: while (it.hasNext()) {
			final Item item = it.next();
			if (item == null)
				continue;
			int frustration = 0;
			while (frustration < 32) {
				final boolean placed = placeItem(stable.getRandomElement(level.monstersWalkables), item);
				if (placed) {
					result.add(item);
					continue nextItem;
				} else
					frustration++;
			}
		}

		return result;
	}

	/**
	 * @return Whether the item could be placed.
	 */
	private boolean placeItem(Coord c, Item item) {
		final IStackedGridElements[][] map = level.grid.map;
		final IStackedGridElements sge = map[c.x][c.y];
		switch (sge.getTerrainKind()) {
		case ALTAR:
		case CHEST:
		case DOOR:
		case SHALLOW_WATER:
		case STAIR_DOWN:
		case STAIR_UP:
		case WALL:
		case WATER:
			return false;
		case EMPTY:
		case GRASS:
			final IStackedGridElements.Stackable stack = (IStackedGridElements.Stackable) sge;
			if (stack.getOnFloor() == null) {
				final IStackedGridElements.Stackable novel = stack.add(null, null, null, item, null);
				level.grid.set(c.x, c.y, novel);
				Global.logIfDebug(SquidTags.GENERATION, "Placed a " + item + " at " + c);
				return true;
			} else {
				return false;
			}
		}
		throw Utils.newUnmatchedISE(sge.getTerrainKind());
	}

}
