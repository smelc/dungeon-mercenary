package com.hgames.core.dungeonmercenary;

import java.util.ArrayList;
import java.util.List;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.item.IItemGenerator;
import com.hgames.core.item.IRunic;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.IRunics;
import com.hgames.core.item.Item;
import com.hgames.core.item.Item.ItemCategory;
import com.hgames.core.item.Item.ItemKind;
import com.hgames.core.item.bomb.Bomb;
import com.hgames.core.item.bomb.Bomb.BombKind;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.item.spell.SpellImpl;
import com.hgames.core.level.LevelGenerator;
import com.hgames.core.level.specialroom.SpecialRoomCreator;
import com.hgames.core.title.DMTitle;
import com.hgames.core.title.HTitle;
import com.hgames.core.title.TitleKind;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.level.IntegerLevelIdentifier;
import com.hgames.rhogue.rng.DefaultRNG;
import com.hgames.rhogue.title.LinearTitle;

import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
final class DMItemGenerator<I extends ILevelIdentifier> extends IItemGenerator.Skeleton<I> {

	protected transient HTitle<I> title;

	protected final EnumFloatMap<ItemKind> counts = EnumFloatMap.noneOf(ItemKind.class);
	/**
	 * Counts runics that are flexible (on the ground, on things that are meltable)
	 */
	protected final EnumFloatMap<RunicKind> rcounts = EnumFloatMap.noneOf(RunicKind.class);

	/** Do not update directly, use {@link #getDistribution(int)} */
	private transient ItemKind[] distribution;

	private static final long serialVersionUID = 5431980914744645907L;

	public DMItemGenerator(HTitle<I> title) {
		super(title.getFoundry());
		assert title.getKind() == TitleKind.DM;
		this.title = title;
	}

	@Override
	public void reinit(HTitle<I> titre) {
		super.reinit(titre);
		assert titre.getKind() == TitleKind.DM;
		this.title = titre;
	}

	@Override
	public List<Item> getItemsForLevel(IRNG stable, I depth) {
		final List<Item> result = new ArrayList<Item>(16);

		@SuppressWarnings("unchecked")
		final LinearTitle<I> ltitle = ((LinearTitle<I>) title);
		final I first = ltitle.getFirst();
		final boolean second = title.areConnected(first, depth);

		/*
		 * There's always a potion of life at level 1, 33% chance at level 2, then 25%
		 * chance
		 */
		if (depth.equals(first) || (second && stable.nextInt(3) == 0) || stable.nextInt(4) == 0) {
			result.add(Potion.LIFE);
		}

		/* There's a potion of health in every level */
		result.add(Potion.HEALTH);

		if (depth.equals(first)) {
			/*
			 * There'a always a dynamite bomb at level 1, because bombs are so kewwwwlll
			 */
			result.add(Bomb.Impl.unplantedBomb(BombKind.DYNAMITE));

			/* The same goes for telepathyyyyyyyyyy */
			result.add(Potion.TELEPATHY);

			/* There's always a fancy (i.e. non boost) runic at level 1 */
			result.add(new IRunic.Impl(1, stable.getRandomElement(IRunic.Util.NON_VANILLAS)));
			/* There's always a boost runic at level 1 */
			result.add(new IRunic.Impl(1, RunicKind.VANILLA));
		}

		if (second) {
			/* There's always a blank spell at level 2 */
			result.add(SpellImpl.newSpellForItemPlacement(null));
		}

		switch (title.getKind()) {
		case DM:
			final IntegerLevelIdentifier levelID = (IntegerLevelIdentifier) depth;
			if (levelID.getDepth().intValue() == 9) {
				/*
				 * The first depth before ogre shamans. Give a potion of negation. Otherwise
				 * it's quite difficult to handle them.
				 */
				result.add(Potion.NEGATION);
			}
			break;
		case RVE:
			break;
		}

		/* -2/+2 variation */
		final int off = stable.nextInt(3);
		/* nb items: 5 + [-2,+2] */
		final int nbItems = stable.nextInt(5 + (stable.nextBoolean() ? -off : off));

		for (int i = 0; i < nbItems; i++) {
			/* super call: avoid counting twice */
			final Item next = super.getRandom(stable, depth);
			if (next != null)
				result.add(next);
		}

		/* Add a consumable 33% */
		if (stable.nextInt(3) == 0)
			result.add(stable.nextInt(3) == 0 ? getPotion(stable, depth) : getBomb(stable));

		countConjunction(result);

		return result;
	}

	@Override
	public List<Item> getItemsForRack(IRNG stable, I depth, int nb) {
		final List<Item> result = new ArrayList<Item>(nb);
		for (int i = 0; i < nb; i++) {
			final Item additional;
			switch (stable.nextInt(4)) {
			case 0:
			case 1:
				additional = getWeapon(stable, depth);
				break;
			case 2:
				/* armor */
				additional = getArmor(stable, depth);
				break;
			case 3:
				/* shield */
				additional = getShield(stable, depth);
				break;
			default:
				Global.errLog(Tags.GENERATION, "Unexpected state in " + getClass().getSimpleName() + "#getItemForRack");
				continue;
			}
			if (additional != null)
				result.add(additional);
		}
		countConjunction(result);
		return result;
	}

	@Override
	public List<Item> getBookshelfInGoblinThroneRoom(IRNG stable, I depth, int nb) {
		final List<Item> result = new ArrayList<Item>(nb);
		int i = 0;
		while (i < nb) {
			i++;
			final int idx = stable.nextInt(4);
			switch (idx) {
			case 0:
				result.add(getPotion(stable, depth));
				break;
			case 1:
				result.add(getBomb(stable));
				break;
			case 2:
				result.add(getSingleRunic(stable));
				break;
			case 3:
				result.add(getRing(stable, depth));
				break;
			default:
				Global.errLog(Tags.GENERATION, "Unexpected index in " + getClass().getSimpleName()
						+ "::getBookshelfInGoblinThroneRoom: " + idx);
			}
		}
		return result;
	}

	@Override
	/* Rewards are not counted, since they are hard to obtain */
	public Item getReward(IRNG stable, I depth) {
		final int i = stable.nextInt(5);
		switch (i) {
		case 0:
			return getWeapon(stable, depth);
		case 1:
			return getShield(stable, depth);
		case 2:
			return getArmor(stable, depth);
		case 3:
		case 4:
			return getSingleRunic(stable);
		}
		Global.errLog(Tags.GENERATION, "Unmatched index in " + getClass().getSimpleName() + "::getReward");
		return null;
	}

	@Override
	public Item getRandom(IRNG stable, I depth) {
		final Item result = super.getRandom(stable, depth);
		if (result != null)
			count(result, 1);
		return result;
	}

	@Override
	public List<Item> getTreasureRooms(IRNG stable, int nb, I depth) {
		final List<Item> result = super.getTreasureRooms(stable, nb, depth);
		countChoice(result);
		return result;
	}

	@Override
	protected ItemKind getNextItemKind(IRNG stable, I depth) {
		final ItemKind[] distri = getDistribution(depth);
		if (Global.DEBUG) {
			final StringBuilder print = new StringBuilder();
			print.append("[");
			for (int i = 0; i < distri.length; i++) {
				if (0 < i)
					print.append(" ");
				print.append(distri[i].toString());
			}
			print.append("]");
			Global.infoLog(Tags.GENERATION, print.toString());
		}
		return stable.getRandomElement(distri);
	}

	@Override
	protected RunicKind getRunicKind(IRNG stable) {
		return stable.nextBoolean() ? RunicKind.VANILLA : stable.getRandomElement(IRunic.Util.NON_VANILLAS);
	}

	@Override
	protected int getNbRunics(IRNG stable, I depth, int itemRunicLikeliness) {
		int ceil = 101;
		int i = 0;
		// if (Global.DEBUG)
		// Global.log(SquidTags.GENERATION, "Chance to have a runic: " +
		// likeliness + "/" + ceil);
		int roll = stable.nextInt(ceil);
		// if (Global.DEBUG)
		// Global.log(SquidTags.GENERATION, "Roll: " + roll);
		while (roll <= itemRunicLikeliness) {
			ceil *= 2;
			i++;
			// if (Global.DEBUG)
			// Global.log(SquidTags.GENERATION, "Chance to have a runic: " +
			// likeliness + "/" + ceil);
			roll = stable.nextInt(ceil);
			// if (Global.DEBUG)
			// Global.log(SquidTags.GENERATION, "Roll: " + roll);
		}
		return i;
	}

	@Override
	protected int getProbability(I depth_, ItemCategory category) {
		final int depth = ((IntegerLevelIdentifier) depth_).getDepth().intValue();
		switch (category) {
		case HEAVY:
			/* So that at the end it's 30% */
			return 2 * depth;
		case LIGHT:
			/* So that at the middle it's 30% */
			return 5 * depth;
		case MIDDLE:
			return Math.max(0,
					100 - (getProbability(depth_, ItemCategory.HEAVY) + getProbability(depth_, ItemCategory.MIDDLE)));
		}
		throw Utils.newUnmatchedISE(category);
	}

	private ItemKind[] getDistribution(I depth) {
		final ItemKind[] ikinds = ItemKind.values();

		int size = 0;

		for (ItemKind ikind : ikinds)
			size += likeliness(ikind, depth);

		if (distribution == null || size != distribution.length)
			distribution = new ItemKind[size];

		int i = 0;
		for (ItemKind ikind : ikinds) {
			final int chance = likeliness(ikind, depth);
			for (int j = 0; j < chance; j++) {
				distribution[i] = ikind;
				i++;
			}
		}

		assert !Utils.hasNull(distribution);
		return distribution;
	}

	private int likeliness(ItemKind ik, I depth) {
		switch (ik) {
		case MISC:
			return 0;
		case BOMB:
		case POTION:
		case RING:
		case SPELL:
			return 1;
		/* For ARMOR, SHIELD, WEAPON; we expect at least one every 4 depths */
		case ARMOR:
		case SHIELD:
		case WEAPON:
			return likeliness(counts.get(ik), depth, 4);
		case RUNIC:
			/* One at least every 2 levels */
			return likeliness(counts.get(ik), depth, 2);
		}
		throw Utils.newUnmatchedISE(ik);
	}

	private int likeliness(float count, I depth_, int oneEveryManyLevel) {
		if (!(depth_ instanceof IntegerLevelIdentifier)) {
			// (UNSAFE-LID)
			Utils.logUnexpectedType(Tags.GENERATION, depth_, IntegerLevelIdentifier.class);
			return 0;
		}
		final int depth = ((IntegerLevelIdentifier) depth_).getDepth().intValue();
		final float minimum = depth / (float) oneEveryManyLevel;
		if (minimum < count)
			/* No bias */
			return 1;
		final float result = minimum - count;
		assert 0 <= result;
		/* Maybe some bias */
		return Math.round(result);
	}

	private void countConjunction(/* @Nullable */ List<Item> items) {
		/* Every item weights 1 */
		countList(items, 1);
	}

	private void countChoice(/* @Nullable */ List<Item> items) {
		if (items != null)
			/* Every item weights 1/items.size() */
			countList(items, items.size());
	}

	private void countList(/* @Nullable */ List<Item> items, int divisor) {
		if (items == null)
			return;
		final int nb = items.size();
		for (int i = 0; i < nb; i++)
			count(items.get(i), divisor);
	}

	private void count(Item item, int divisor) {
		if (item == null)
			return;
		final float toAdd = 1f / divisor;
		counts.add(item.getItemKind(), toAdd);
		/*
		 * We do not count unmeltable objects' runics, as they cannot be used freely
		 */
		if (item.isMeltable() || item.getItemKind() == ItemKind.RUNIC) {
			final IRunics runics = item.getRunics();
			if (runics != null) {
				for (RunicKind rk : RunicKind.values()) {
					final int level = runics.getLevel(rk);
					if (0 < level)
						rcounts.add(rk, toAdd * level);
				}
			}
		}
	}

	public static void main(String[] args) {
		final HTitle<IntegerLevelIdentifier> dm = new DMTitle(true);
		final List<IntegerLevelIdentifier> allLevelIDs = dm.getAllLevelIDs();
		System.out.println("About to generate items until depth " + allLevelIDs.get(allLevelIDs.size() - 1));
		final DMItemGenerator<IntegerLevelIdentifier> igen = new DMItemGenerator<IntegerLevelIdentifier>(dm);
		final IRNG stable = new DefaultRNG();
		final EnumMultiset<com.hgames.core.player.Class> classes = EnumMultiset
				.noneOf(com.hgames.core.player.Class.class);
		classes.add(com.hgames.core.player.Class.MAGE_WANNABE);
		classes.add(com.hgames.core.player.Class.ELEMENTS_CONJUROR);
		final LevelGenerator<IntegerLevelIdentifier, IColor> lgen = new DMLevelGenerator<IntegerLevelIdentifier, IColor>(
				dm, null, stable, true);
		for (IntegerLevelIdentifier i : allLevelIDs) {
			System.out.println("At depth " + i + ":");
			for (Item item : igen.getItemsForLevel(stable, i))
				System.out.println("  " + item.toString());
			final List<? extends SpecialRoomCreator<?, ?>> creators = lgen.getSpecialRoomCreators(stable, i);
			if (creators != null) {
				for (SpecialRoomCreator<?, ?> creator : creators) {
					switch (creator.getSpecialRoomKind()) {
					case ASSASSIN_CORRIDOR:
					case CLOSING_ROOM_TRAP:
					case CRACKING_STATUE:
					case DEFENDED_REWARD:
					case INVOKE_EVIL_CELL:
					case PRISONER_ROOM:
					case STATUES_GUARDED_WEAPON:
					case VAMPIRE_CROSS:
						continue;
					case TREASURE_CHOICE_ROOM:
						for (Item item : igen.getTreasureRooms(stable, 2 + stable.nextInt(2), i))
							System.out.println("  (" + item.toString() + ")");
						continue;
					}
					throw Utils.newUnmatchedISE(creator.getSpecialRoomKind());
				}
			}
			float rtotal = 0;
			for (RunicKind rk : RunicKind.values()) {
				final float count = igen.rcounts.get(rk);
				if (0 < count) {
					rtotal += count;
					// System.out.println(" " + rk + ":" + count);
				}
			}
			if (0 < rtotal)
				System.out.println("  Total flexible runics so far: " + rtotal);
			for (ItemKind ik : ItemKind.values()) {
				final float count = igen.counts.get(ik);
				if (0 < count)
					System.out.println("  " + count + " " + ik + (count == 1 ? "" : "s") + " so far");
			}
		}
	}
}