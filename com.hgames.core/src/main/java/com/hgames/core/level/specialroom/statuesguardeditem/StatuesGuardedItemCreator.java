package com.hgames.core.level.specialroom.statuesguardeditem;

import java.util.ArrayList;
import java.util.BitSet;
import java.util.EnumSet;
import java.util.List;

import com.hgames.core.Global;
import com.hgames.core.Utils;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.IMapCell.Floor.FloorAttribute;
import com.hgames.core.gridelement.floor.FloorTerrain;
import com.hgames.core.gridelement.npc.NPCKind;
import com.hgames.core.gridelement.wall.Statue;
import com.hgames.core.gridelement.wall.TextNote;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.IRunic.SlayingKind;
import com.hgames.core.item.Item;
import com.hgames.core.item.Item.ItemCategory;
import com.hgames.core.item.misc.Key;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.item.weapon.Weapons;
import com.hgames.core.level.IEventHandler;
import com.hgames.core.level.Level;
import com.hgames.core.level.LightLevelPlacement;
import com.hgames.core.level.QuestKind;
import com.hgames.core.level.placement.StatuePlacement;
import com.hgames.core.level.placement.TextNotePlacement;
import com.hgames.core.level.specialroom.AbstractSpecialRoomCreator;
import com.hgames.core.level.specialroom.SpecialRoomCreator;
import com.hgames.core.level.specialroom.SpecialRoomCreatorInput;
import com.hgames.core.level.specialroom.SpecialRoomCreatorResult;
import com.hgames.core.level.specialroom.SpecialRoomKind;
import com.hgames.core.monster.AI.AIState;
import com.hgames.core.monster.HMonstersGenerator;
import com.hgames.core.monster.MKind;
import com.hgames.core.monster.MonstersFactory;
import com.hgames.core.monster.MoverKind;
import com.hgames.core.team.Team;
import com.hgames.core.title.DMTitle;
import com.hgames.core.title.HTitle;
import com.hgames.core.title.OneManArmyTitle.OneManArmyLevelIdentifier;
import com.hgames.lib.Arrays;
import com.hgames.lib.Exceptions;
import com.hgames.lib.collection.list.Lists;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.generation.monsters.generator.IMonstersGenerator;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.level.IntegerLevelIdentifier;
import com.hgames.rhogue.zone.Rectangle;
import com.hgames.rhogue.zone.SingleCellZone;
import com.hgames.rhogue.zone.Zone;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
public final class StatuesGuardedItemCreator<I extends ILevelIdentifier, T> extends AbstractSpecialRoomCreator<I, T> {

	private final StatuesGuardedItemKind sgik;
	private /* @Nullable */ Statue[] statues;
	private /* @Nullable */ Item reward;
	private /* @Nullable */ BitSet filter;

	/**
	 * Monsters whose kind can be used by
	 * {@link StatuesGuardedItemKind#SLAYER_WEAPON}
	 */
	private static final MKind[] MONSTERS_TO_SLAY;

	static {
		final EnumSet<MKind> mts = EnumSet.noneOf(MKind.class);
		for (MKind mk : MKind.values()) {
			if (acceptableForSlayerWeapon(mk))
				mts.add(mk);
		}
		MONSTERS_TO_SLAY = mts.toArray(new MKind[mts.size()]);
		assert 0 < MONSTERS_TO_SLAY.length;
		assert !Arrays.anyNull(MONSTERS_TO_SLAY);
	}

	private StatuesGuardedItemCreator(StatuesGuardedItemKind sgik) {
		this.sgik = sgik;
	}

	public static <I extends ILevelIdentifier, T> StatuesGuardedItemCreator<I, T> createForGuardingKey(Key<I> key) {
		final StatuesGuardedItemCreator<I, T> result = new StatuesGuardedItemCreator<>(
				StatuesGuardedItemKind.KEY_TO_TREASURE_ROOM);
		result.reward = key;
		return result;
	}

	/**
	 * @param qk
	 *            The quest to honor
	 */
	public static <I extends ILevelIdentifier, T> /* @Nullable */ StatuesGuardedItemCreator<I, T> create(QuestKind qk) {
		if (qk == null) {
			assert false;
			return null;
		} else {
			for (StatuesGuardedItemKind sgik : StatuesGuardedItemKind.values()) {
				if (qk.equals(sgik.toQuestKind()))
					return new StatuesGuardedItemCreator<I, T>(sgik);
			}
			return null;
		}
	}

	@Override
	public QuestKind getQuestKind() {
		return sgik.toQuestKind();
	}

	@Override
	public SpecialRoomKind getSpecialRoomKind() {
		return SpecialRoomKind.STATUES_GUARDED_WEAPON;
	}

	@Override
	public boolean usesRoomsOrCorridors() {
		return true;
	}

	@Override
	public int priority() {
		return Integer.MAX_VALUE;
	}

	@Override
	public int getRoomGeneratorIdentifier(I depth) {
		return -1;
	}

	@Override
	public boolean fallbackToWatermarkLessRooms() {
		return false;
	}

	@Override
	public int minRoomSize() {
		/**
		 * (WIDE)
		 * 
		 * <pre>
		 * ..†.. <- optional, 1 of the 2 anyway
		 * B...B
		 * ..→..
		 * B...B
		 * ..†.. <- optional, 1 of the 2 anyway
		 * </pre>
		 *
		 * or (TALL)
		 * 
		 * <pre>
		 * .B.B.
		 * .....
		 * †.→.† (tomb is optional)
		 * .....
		 * .B.B.
		 * </pre>
		 */
		return 5 * 3;
	}

	@Override
	public int maxRoomSize() {
		return Integer.MAX_VALUE;
	}

	@Override
	public /* @Nullable */ SpecialRoomCreatorResult<I, T> create(SpecialRoomCreatorInput<I> input, Zone candidate,
			int callIdx) {
		assert callIdx == 0 || (callIdx == 1 && sgik == StatuesGuardedItemKind.KEY_TO_TREASURE_ROOM);
		final Coord center = candidate.getCenter();
		if (!acceptableCenter(input, center))
			return null;
		final int width = candidate.getWidth();
		final int height = candidate.getHeight();
		final int zw, zh;
		final Coord bl;
		final Direction tombDir;
		if (width <= height) {
			/* Try a vertical room. See (TALL) above. */
			zw = 3;
			zh = sgik == StatuesGuardedItemKind.KEY_TO_TREASURE_ROOM ? 3 : 5;
			bl = center.translate(Direction.DOWN).translate(Direction.DOWN_LEFT);
			tombDir = Direction.RIGHT;
		} else {
			assert height < width;
			/* Try an horizontal room. See (WIDE) above. */
			zw = sgik == StatuesGuardedItemKind.KEY_TO_TREASURE_ROOM ? 3 : 5;
			zh = 3;
			bl = center.translate(Direction.DOWN_LEFT).translate(Direction.LEFT);
			tombDir = Direction.UP;
		}
		if (width < zw || height < zh)
			return null;
		{
			Rectangle zone = null;
			switch (sgik) {
			case KEY_TO_TREASURE_ROOM:
				/* Items will be around the item */
				break;
			case SLAYER_WEAPON:
			case VAMPIRE_WEAPON:
				/*
				 * The zone whose corners will contain the statues, and the center will contains
				 * the item
				 */
				zone = new Rectangle.Impl(bl, zw, zh);
				break;
			}
			assert zone == null || zone.contains(center);
			if (zone != null && !candidate.contains(zone))
				return null;
			/* Create the statues, i.e. fill #statues (sets their coordinate too) */
			final boolean sdone = createStatues(input, zone, center);
			if (!sdone)
				return null;
		}
		if (!placeStatues(input, null, true))
			/* Cannot place all statues */
			return null;

		final LightLevelPlacement<I> placement = input.getPlacement();

		final Item item = getReward(input);
		if (item == null)
			return null;
		if (!placement.placeItem(center, item, true))
			/* Cannot place reward */
			return null;

		/* Nothing can stop us now */
		/* Place statues */
		final boolean pdone = placeStatues(input, null, false);
		assert pdone;
		if (!pdone)
			return null;
		/* Place reward */
		final boolean idone = placement.placeItem(center, item, false);
		assert idone;
		if (!idone)
			return null;

		if (sgik.toNPCKind() != null)
			placeTombAndCo(input, candidate, center, tombDir);

		final List<Statue> slist = new ArrayList<Statue>(statues.length);
		for (int i = 0; i < statues.length; i++)
			slist.add(statues[i]);

		final IEventHandler<I, T> handler = new StatuesGuardedItemEventHandler<I, T>(slist, center, item);
		final SpecialRoomCreatorResult<I, T> result = new SpecialRoomCreatorResult<I, T>(candidate, true, false,
				handler, null);
		result.addRedCarpetZone(new SingleCellZone(center));
		return result;
	}

	/**
	 * Place a tomb, if possible; and a parchment explaining it.
	 * 
	 * @param input
	 * @param zone
	 *            The zone being used.
	 * @param center
	 * @param tombDir
	 */
	private void placeTombAndCo(SpecialRoomCreatorInput<I> input, Zone zone, Coord center, Direction tombDir) {
		final LightLevelPlacement<I> placement = input.getPlacement();
		Coord tomb = center.translate(tombDir).translate(tombDir);
		boolean placeTomb = zone.contains(tomb) && placement.placeTomb(tomb, false, false);
		if (!placeTomb) {
			tomb = center.translate(tombDir.opposite()).translate(tombDir.opposite());
			placeTomb = zone.contains(tomb) && placement.placeTomb(tomb, false, false);
		}
		if (!placeTomb)
			/* Do not place corpse and parchment */
			return;
		final MKind mkind = MKind.SKELETON;
		final MoverKind movek = mkind.toMoverKind();
		final boolean corpse = placement.placeCorpse(null, movek, tomb, true);
		if (!corpse)
			/* Do not place parchment either */
			return;
		final MonstersFactory mf = input.getMonstersFactory();
		final IAnimate skeleton = mf.create(Team.MONSTERS, MKind.SKELETON, AIState.WANDERING);
		final boolean done = placement.placeCorpse(skeleton, movek, tomb, false);
		assert done;

		/* Place parchment now */
		final NPCKind npcKind = sgik.toNPCKind();
		assert npcKind != null;
		final TextNote tn = TextNote.create(input.getStableRNG(), new TextNote.EntombedNPCTextNote(npcKind), null);
		final TextNotePlacement<I> textNotes = placement.getTextNotes();
		final List<Coord> candidates = textNotes.withinZone(zone);
		/*
		 * First, try cells that are adjacent to other zones; i.e. that are on doorways.
		 */
		{
			if (filter == null)
				filter = new BitSet();
			else
				filter.clear();
			final int nbc = candidates.size();
			for (int i = 0; i < nbc; i++) {
				final Coord candidate = candidates.get(i);
				if (!placement.adjacentToAnotherZone(zone, candidate, Direction.CARDINALS))
					filter.set(i);
			}
			final boolean tnp = textNotes.placeInList(candidates, filter, tn, false);
			if (tnp)
				return;
		}
		/* Retry all coordinates */
		textNotes.placeInList(candidates, null, tn, false);
	}

	@Override
	public boolean handleSuccessorFailure(SpecialRoomCreatorResult<I, T> result,
			SpecialRoomCreator<I, T> failingSuccessor) {
		return false;
	}

	private boolean acceptableCenter(SpecialRoomCreatorInput<I> input, Coord center) {
		final Level<?, ?> level = input.getLevel();
		final IMapCell mc = level.getMapCellAt(center);
		if (mc == null)
			return false;
		switch (mc.getMapCellKind()) {
		case FLOOR:
			final IMapCell.Floor floor = (IMapCell.Floor) mc;
			for (FloorAttribute fa : FloorAttribute.values()) {
				if (floor.hasAttribute(fa)) {
					switch (fa) {
					case BARREL:
					case DOOR:
					case ITEM:
					case ON_FIRE:
					case PASSIVE_TRAP:
					case TRAP:
						/* Not a valid center */
						return false;
					}
				}
			}
			final FloorTerrain terrain = floor.getLiquidOrPlant();
			if (terrain != null) {
				switch (terrain.kind) {
				case CHASM_NEIGHBOR:
				case GRASS:
				case GRAVAS:
				case HIGH_GRASS:
					/* Those are okay */
					break;
				case BENCH:
				case DEEP_WATER:
				case LAVA:
				case MUD:
				case SHALLOW_WATER:
				case TOMB:
					/* Not a valid center */
					return false;
				}
			}
			return true;
		case CHASM:
		case WALL:
			return false;
		}
		throw Utils.newUnmatchedMapCellKind(mc);
	}

	/**
	 * This method sets the Coord within the {@link IAnimate} within the statues.
	 * 
	 * @param input
	 * @param zone
	 *            The zone in whose corners the statues must be placed, or null if
	 *            the statues must be placed around {@code center}.
	 * @param center
	 */
	private boolean createStatues(SpecialRoomCreatorInput<I> input, /* @Nullable */ Rectangle zone, Coord center) {
		if (statues == null) {
			statues = new Statue[4];
			final MonstersFactory mf = input.getMonstersFactory();
			final IRNG stable = input.getStableRNG();
			switch (sgik) {
			case KEY_TO_TREASURE_ROOM: {
				assert zone == null;
				final boolean done = buildStatuesForKey(input);
				assert done;
				break;
			}
			case SLAYER_WEAPON: {
				assert zone != null;
				final boolean done = buildStatuesForSlaying(input);
				if (!done) {
					if (Global.DEBUG)
						Global.infoLog(Tags.QUESTS, "Cannot honor " + getQuestKind()
								+ " quest, because monsters to slay cannot be obtained. This may not be a bug.");
					/*
					 * Useless, but to ensure that statues is either null, or doesn't contain any
					 * null.
					 */
					statues = null;
					shouldBeRemoved = true;
					return false;
				}
				break;
			}
			case VAMPIRE_WEAPON:
				assert zone != null;
				for (int i = 0; i < statues.length; i++) {
					final IAnimate animate = mf.create(Team.MONSTERS, MKind.YOUNG_VAMPIRE, AIState.WANDERING);
					statues[i] = Statue.createStableStatue(stable, animate);
				}
				break;
			}
			assert !Arrays.anyNull(statues);
		}
		assert statues != null;
		/*
		 * We should set the statues' locations, no matter if we created them now or
		 * before. If it was before, it was for a different zone.
		 */
		int i = 0;
		for (Direction dir : Direction.DIAGONALS) {
			final Coord coord = zone == null ? center.translate(dir) : Rectangle.Utils.getCorner(zone, dir);
			assert i < statues.length;
			statues[i++].getAnimate().setCoord(coord);
		}
		assert statues != null && !Arrays.anyNull(statues);
		return true;
	}

	/**
	 * @param input
	 * @param scoords
	 *            Where to add the statues' coordinates
	 * @param dry
	 * @return Whether the statues could be placed.
	 */
	private boolean placeStatues(SpecialRoomCreatorInput<I> input, /* @Nullable */ List<Coord> scoords, boolean dry) {
		final StatuePlacement<I> splacement = input.getPlacement().getStatues();
		for (int i = 0; i < statues.length; i++) {
			final Statue statue = statues[i];
			final Coord coord = statues[i].toCoord();
			final boolean placed = splacement.place(coord, statue, dry);
			if (!placed)
				/* Statue cannot be placed */
				return false;
			if (scoords != null)
				scoords.add(coord);
		}
		return true;
	}

	private boolean buildStatuesForKey(SpecialRoomCreatorInput<I> input) {
		assert statues != null;
		assert Arrays.allNull(statues);
		final IRNG stable = input.getStableRNG();
		final MKind[] mkinds;
		{
			final I levelDepth = input.getLevel().getIdentifier();
			final HMonstersGenerator<I> hmg = input.getMonstersGenerator();
			final IMonstersGenerator<MKind, IAnimate> generator = hmg.getDepthSpecificGenerator(levelDepth, true);

			final EnumSet<MKind> possibleMKinds = EnumSet.noneOf(MKind.class);
			generator.addMay(possibleMKinds);
			if (possibleMKinds.isEmpty())
				return false;
			/* Nothing can stop us now */
			mkinds = possibleMKinds.toArray(new MKind[possibleMKinds.size()]);
		}
		final MonstersFactory mf = input.getMonstersFactory();
		outer: for (int i = 0; i < statues.length; i++) {
			final MKind mk = stable.getRandomElement(mkinds);
			final IAnimate animate = mf.create(Team.MONSTERS, mk, AIState.WANDERING);
			assert animate.getAI().getState() == AIState.WANDERING;
			statues[i] = Statue.createStableStatue(stable, animate);
		}
		return true;
	}

	/** @return Whether the statues could be built */
	private boolean buildStatuesForSlaying(SpecialRoomCreatorInput<I> input) {
		assert statues != null;
		assert Arrays.allNull(statues);
		final IRNG stable = input.getStableRNG();
		List<IMonstersGenerator<MKind, IAnimate>> generators = null;
		{
			final HTitle<I> title = input.getTitle();
			final HMonstersGenerator<I> hmg = input.getMonstersGenerator();
			final boolean exotic = true;
			switch (title.getKind()) {
			case DM: {
				final int levelDepth = ((IntegerLevelIdentifier) input.getLevel().getIdentifier()).getDepth()
						.intValue();
				/* Monsters are picked from depth+2..depth+4; if possible */
				final int minDepth = Math.min(levelDepth + 2, DMTitle.MAX_DEPTH);
				final int maxDepth = Math.min(levelDepth + 4, DMTitle.MAX_DEPTH);
				assert minDepth <= maxDepth;
				generators = Lists.newArrayListWithExpectedSize((maxDepth - minDepth) + 1);
				for (int depth = minDepth; depth <= maxDepth; depth++) {
					final IntegerLevelIdentifier levelID = IntegerLevelIdentifier.get(Integer.valueOf(depth));
					@SuppressWarnings("unchecked")
					final I iLevelID = (I) levelID;
					generators.add(hmg.getDepthSpecificGenerator(iLevelID, exotic));
				}
				break;
			}
			case OMA:
				final OneManArmyLevelIdentifier levelDepth = (OneManArmyLevelIdentifier) input.getLevel()
						.getIdentifier();
				final OneManArmyLevelIdentifier moreDifficult = levelDepth.getMoreDifficult();
				@SuppressWarnings("unchecked")
				final I moreDifficult_ = (I) moreDifficult;
				generators = Lists.newSingletonArrayList(hmg.getDepthSpecificGenerator(moreDifficult_, exotic));
				break;
			}
			if (generators == null)
				throw Utils.newUnmatchedTitle(title);
		}
		stable.shuffleInPlace(MONSTERS_TO_SLAY);
		int sidx = 0;
		final MonstersFactory mf = input.getMonstersFactory();
		final int nbg = generators.size();
		outer: for (MKind mk : MONSTERS_TO_SLAY) {
			for (int i = 0; i < nbg; i++) {
				final IMonstersGenerator<MKind, IAnimate> img = generators.get(i);
				if (!img.may(mk))
					continue;
				final IAnimate animate = mf.create(Team.MONSTERS, mk, AIState.WANDERING);
				assert animate.getAI().getState() == AIState.WANDERING;
				statues[sidx] = Statue.createStableStatue(stable, animate);
				sidx++;
				assert sidx <= statues.length;
				if (statues.length == sidx)
					break outer;
				continue outer;
			}
		}
		return sidx == statues.length;
	}

	private /* @Nullable */ Item getReward(SpecialRoomCreatorInput<I> input) {
		if (reward == null) {
			final IRNG stable = input.getStableRNG();
			final ItemCategory category = stable.nextBoolean() ? ItemCategory.LIGHT : ItemCategory.MIDDLE;
			Weapon result = Weapons.getRandomForPlayer(stable, category);
			switch (sgik) {
			case KEY_TO_TREASURE_ROOM:
				assert false : "#reward should have been set at creation time";
				break;
			case SLAYER_WEAPON:
				for (SlayingKind sk : SlayingKind.values())
					result = result.addToRunicKindLevel(sk.toRunicKind(), 1);
				break;
			case VAMPIRE_WEAPON:
				result = result.addToRunicKindLevel(RunicKind.VAMPIRISM, 3);
				break;
			}
			reward = result;
		}
		return reward;
	}

	private static boolean acceptableForSlayerWeapon(MKind mk) {
		switch (mk) {
		case CERBERUS:
		case CHAOS_DWARF_HANDGUNNER:
		case BLACK_DRAGON:
		case BLUE_BABY_DRAGON:
		case BLUE_DRAGON:
		case GOBLIN_ASSASSIN:
		case GOLD_DRAGON:
		case GREEN_BABY_DRAGON:
		case GREEN_DRAGON:
		case KNIGHT:
		case BLUE_KNIGHT:
		case KOBOLD_WIZARD:
		case MOUNTAIN_TROLL:
		case BOUNTY_HUNTRESS:
		case LICH:
		case MUD_GOLEM:
		case OGRE:
		case OGRE_ARTILLERYMAN:
		case OGRE_SHAMAN:
		case ORC:
		case ORC_CROSSBOWMAN:
		case ORC_SHAMAN:
		case ORC_WITCH:
		case RED_DRAGON:
		case TROLL:
		case URUK_HAI:
		case YOUNG_VAMPIRE:
			return true;
		case PINK_ARCHER:
		case CHAOS_DANCER:
		case CHAOS_DOG:
		case CHAOS_FAIRY:
		case DEATH_MAGE:
		case FAIRY:
		case GARGOYLE:
		case GHOUL:
		case GOBLIN:
		case GOBLIN_ARCHER:
		case GOBLIN_KING:
		case GOBLIN_MECHANIC:
		case GOBLIN_NECROMANCER:
		case GOBLIN_NINJA:
		case GOBLIN_QUEEN:
		case KOBOLD:
		case MASTER_OF_RATS:
		case PLAYER:
		case RAT:
		case TOTEM_FURY:
		case TOTEM_HASTE:
		case TOTEM_REGENERATION:
		case TOTEM_SLOWNESS:
		case TOTEM_TOUGHNESS:
		case SKELETON:
		case BLACK_SPIDER:
		case GREEN_SPIDER:
		case SPIDER_EGG:
		case MOTHER_OF_SPIDERS:
		case PINK_SPIDER:
		case WHITE_SPIDER:
		case UNICORN:
		case WHITE_GHOST:
		case POISON_WORM:
			return false;
		}
		throw Exceptions.newUnmatchedISE(mk);
	}

	/**
	 * @author smelC
	 */
	private static enum StatuesGuardedItemKind {
		KEY_TO_TREASURE_ROOM, SLAYER_WEAPON, VAMPIRE_WEAPON;

		protected /* @Nullable */ QuestKind toQuestKind() {
			switch (this) {
			case KEY_TO_TREASURE_ROOM:
				return null;
			case SLAYER_WEAPON:
				return QuestKind.SLAYER_WEAPON;
			case VAMPIRE_WEAPON:
				return QuestKind.VAMPIRE_WEAPON;
			}
			throw Exceptions.newUnmatchedISE(this);
		}

		protected /* @Nullable */ NPCKind toNPCKind() {
			switch (this) {
			case KEY_TO_TREASURE_ROOM:
				return null;
			case SLAYER_WEAPON:
				return NPCKind.DRUMRIL;
			case VAMPIRE_WEAPON:
				return NPCKind.KOROF;
			}
			throw Exceptions.newUnmatchedISE(this);
		}
	}
}
