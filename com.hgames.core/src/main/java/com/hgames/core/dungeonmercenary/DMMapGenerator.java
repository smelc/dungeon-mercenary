package com.hgames.core.dungeonmercenary;

import com.hgames.core.color.ForestColors;
import com.hgames.core.color.MudColors;
import com.hgames.core.generation.SkeletalMapGenerator;
import com.hgames.core.title.HTitle;
import com.hgames.core.title.TitleKind;
import com.hgames.lib.choice.PriorityCell;
import com.hgames.lib.collection.pair.Pair;
import com.hgames.rhogue.generation.map.dungeon.DungeonGenerator;
import com.hgames.rhogue.generation.map.dungeon.DungeonGenerator.Complexity;
import com.hgames.rhogue.generation.map.rgenerator.DelegatingRoomGenerator;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.level.IntegerLevelIdentifier;
import com.hgames.rhogue.title.LinearTitle;

import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
public final class DMMapGenerator<I extends ILevelIdentifier> extends SkeletalMapGenerator<I> {

	protected final HTitle<I> title;
	protected static final PriorityCell<Pair<Coord, Coord>> PCELL2 = PriorityCell.createEmpty();

	public DMMapGenerator(HTitle<I> title) {
		this.title = title;
	}

	/** Constants used for identifiers of {@link DelegatingRoomGenerator} */
	static final int CHAOS_FAIRY_ROOM = 0;
	public static final int LOCKED_TREASURE_CHOICE_ROOM = CHAOS_FAIRY_ROOM + 1;
	public static final int LOCKED_PRISONER_ROOM = LOCKED_TREASURE_CHOICE_ROOM + 1;
	public static final int DEFENDED_REWARD_ROOM = LOCKED_PRISONER_ROOM + 1;

	@Override
	public DungeonGenerator getDungeonGenerator(IRNG stable, I depth) {
		assert title.getKind() == TitleKind.DM;
		final DungeonGenerator dg = buildDungeonGenerator(stable, depth);
		@SuppressWarnings("unchecked")
		final LinearTitle<I> linear = (LinearTitle<I>) title;
		final int depth_ = ((IntegerLevelIdentifier) depth).getDepth().intValue();
		if (linear.isFirst(depth))
			dg.setComplexity(Complexity.BABY);
		else if (depth_ == 2)
			dg.setComplexity(Complexity.KID);
		configureDungeonGenerator(stable, depth, dg);
		return dg;
	}

	@Override
	protected /* @Nullable */ int[] getChasms(IRNG stable, I depth) {
		assert title.getKind() == TitleKind.DM;
		final int depth_ = ((IntegerLevelIdentifier) depth).getDepth().intValue();
		if (depth_ == 1) {
			final int[] result = { 40 };
			return result;
		} else if (depth_ == 2) {
			// For the chaos fairy
			final int[] result = { 30 };
			return result;
		} else if (ForestColors.STARTING_DEPTH <= depth_ && depth_ <= ForestColors.END_DEPTH) {
			/* No chasm in the forest */
			return null;
		} else {
			if (stable.nextBoolean()) {
				final int[] result = new int[stable.nextInt(3) + 1];
				for (int i = 0; i < result.length; i++)
					result[i] = 10 + stable.nextInt(15);
				return result;
			} else {
				return null;
			}
		}
	}

	@Override
	protected int getDoorsPercentage(IRNG stable, I depth) {
		int result = 50;
		assert title.getKind() == TitleKind.DM;
		final int depth_ = ((IntegerLevelIdentifier) depth).getDepth().intValue();
		if (2 <= depth_ && depth_ <= 4)
			result -= (depth_ - 1) * 10;
		return result;
	}

	@Override
	protected int getGrassPercentage(IRNG stable, I depth) {
		int result = 15;
		assert title.getKind() == TitleKind.DM;
		final int depth_ = ((IntegerLevelIdentifier) depth).getDepth().intValue();
		if (2 <= depth_ && depth_ <= 4)
			result += (depth_ - 1) * 5;
		return result;
	}

	@Override
	protected int getLevelSize(IRNG stable, I depth_, boolean widthOrHeight) {
		final int depth = ((IntegerLevelIdentifier) depth_).getDepth().intValue();
		if (ForestColors.STARTING_DEPTH + 1 <= depth && depth <= ForestColors.END_DEPTH)
			return 40;
		else if (depth == 1)
			return widthOrHeight ? 40 : 25;
		else if (depth == 2)
			return widthOrHeight ? 45 : 25;
		else
			return widthOrHeight ? 50 : 25;
	}

	@Override
	protected int getWaterPercentage(IRNG stable, I depth) {
		assert title.getKind() == TitleKind.DM;
		@SuppressWarnings("unchecked")
		final LinearTitle<I> linear = (LinearTitle<I>) title;
		if (linear.isFirst(depth)) {
			/*
			 * There's always water at depth 1 to show how the rendering is so kewwwl
			 */
			return 10;
		} else if (MudColors.START_DEPTH == ((IntegerLevelIdentifier) depth).getDepth().intValue()) {
			/* Always water, because it looks kewwwwl */
			return 15;
		} else if (linear.isLast(depth))
			return 0;
		else {
			if (stable.nextInt(3) == 0)
				return 15 + stable.nextInt(10);
			else
				return 0;
		}
	}
}
