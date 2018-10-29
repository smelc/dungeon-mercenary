package com.hgames.core.dungeonmercenary;

import static com.hgames.core.monster.MKind.BOUNTY_HUNTRESS;
import static com.hgames.core.monster.MKind.CERBERUS;
import static com.hgames.core.monster.MKind.CHAOS_DANCER;
import static com.hgames.core.monster.MKind.CHAOS_DOG;
import static com.hgames.core.monster.MKind.CHAOS_DWARF_HANDGUNNER;
import static com.hgames.core.monster.MKind.CHAOS_FAIRY;
import static com.hgames.core.monster.MKind.DEATH_MAGE;
import static com.hgames.core.monster.MKind.GHOUL;
import static com.hgames.core.monster.MKind.GOBLIN;
import static com.hgames.core.monster.MKind.GOBLIN_ARCHER;
import static com.hgames.core.monster.MKind.GOBLIN_ASSASSIN;
import static com.hgames.core.monster.MKind.GOBLIN_NINJA;
import static com.hgames.core.monster.MKind.KNIGHT;
import static com.hgames.core.monster.MKind.KNIGHT_BLUE;
import static com.hgames.core.monster.MKind.KOBOLD;
import static com.hgames.core.monster.MKind.KOBOLD_WIZARD;
import static com.hgames.core.monster.MKind.LICH;
import static com.hgames.core.monster.MKind.MOUNTAIN_TROLL;
import static com.hgames.core.monster.MKind.MUD_GOLEM;
import static com.hgames.core.monster.MKind.OGRE;
import static com.hgames.core.monster.MKind.ORC;
import static com.hgames.core.monster.MKind.ORC_CROSSBOWMAN;
import static com.hgames.core.monster.MKind.ORC_SHAMAN;
import static com.hgames.core.monster.MKind.ORC_WARRIOR;
import static com.hgames.core.monster.MKind.POISON_WORM;
import static com.hgames.core.monster.MKind.RAT;
import static com.hgames.core.monster.MKind.SKELETON;
import static com.hgames.core.monster.MKind.SPIDER_BLACK;
import static com.hgames.core.monster.MKind.SPIDER_GREEN;
import static com.hgames.core.monster.MKind.SPIDER_MOTHER;
import static com.hgames.core.monster.MKind.SPIDER_PINK;
import static com.hgames.core.monster.MKind.SPIDER_WHITE;
import static com.hgames.core.monster.MKind.TROLL;
import static com.hgames.core.monster.MKind.WHITE_GHOST;
import static com.hgames.rhogue.generation.monsters.group.MGGBuilder.and;
import static com.hgames.rhogue.generation.monsters.group.MGGBuilder.maybe;
import static com.hgames.rhogue.generation.monsters.group.MGGBuilder.or;
import static com.hgames.rhogue.generation.monsters.group.MGGBuilder.roulette;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.hgames.core.Global;
import com.hgames.core.color.GreyCastleGridColors;
import com.hgames.core.generation.SkeletalMapGenerator;
import com.hgames.core.generation.SkeletalMonstersGenerator;
import com.hgames.core.gridelement.Animates;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.group.IGroup;
import com.hgames.core.item.IItemGenerator;
import com.hgames.core.level.DungeonPrepper;
import com.hgames.core.level.Level;
import com.hgames.core.level.specialroom.prisoner.PrisonerRoomCreator;
import com.hgames.core.monster.MKind;
import com.hgames.core.monster.mkinds.DragonColor;
import com.hgames.core.team.Team;
import com.hgames.core.title.DMTitle;
import com.hgames.core.title.HTitle;
import com.hgames.core.title.TitleKind;
import com.hgames.lib.Exceptions;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.generation.map.dungeon.Dungeon;
import com.hgames.rhogue.generation.map.dungeon.DungeonGenerator;
import com.hgames.rhogue.generation.map.lifetime.OneShot;
import com.hgames.rhogue.generation.map.rgenerator.CircularRoomGenerator;
import com.hgames.rhogue.generation.map.rgenerator.DelegatingRoomGenerator;
import com.hgames.rhogue.generation.map.rgenerator.IRoomGenerator;
import com.hgames.rhogue.generation.map.rgenerator.ShallowRoomGenerator;
import com.hgames.rhogue.generation.monsters.generator.DelegatingMG;
import com.hgames.rhogue.generation.monsters.generator.IMonstersGenerator;
import com.hgames.rhogue.generation.monsters.generator.MonstersGenerator;
import com.hgames.rhogue.generation.monsters.group.DelegatingMGG;
import com.hgames.rhogue.generation.monsters.group.IMonstersGroupGenerator;
import com.hgames.rhogue.generation.monsters.group.MGGBuilder;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.level.IntegerLevelIdentifier;
import com.hgames.rhogue.rng.ProbabilityTable;
import com.hgames.rhogue.zone.SingleCellZone;
import com.hgames.rhogue.zone.Zone;

import squidpony.squidmath.Coord;
import squidpony.squidmath.IRNG;

/**
 * The monsters generator used in Dungeon Mercenary.
 * 
 * @author smelC
 */
public class DMMonstersGenerator<I extends ILevelIdentifier> extends SkeletalMonstersGenerator<I>
		implements Serializable {

	/**
	 * Uniques monsters should NOT be generated when exotic holds. In the past,
	 * {@link PrisonerRoomCreator} was breaking uniqueness because it was ultimately
	 * yielding a Level whose {@link Level#getMonsters()} had duplicate unique
	 * monsters, because it was generated once with {@code exotic=false} here
	 * (normal Level building process) and once with {@code exotic=true} in
	 * {@link PrisonerRoomCreator}. Despite that this class was correct, uniqueness
	 * was broken.
	 */
	private static final EnumSet<MKind> UNIQUES;

	static {
		UNIQUES = EnumSet.noneOf(MKind.class);
		UNIQUES.add(MKind.DEATH_MAGE);
		UNIQUES.add(MKind.MASTER_OF_RATS);
	}

	protected final EnumMultiset<MKind> generateds;
	/**
	 * A set used by {@link Interceptor} to set monster sleeping. Reset before every
	 * call to {@link #generate(int)}.
	 */
	protected transient EnumMultiset<MKind> sleepers;
	/**
	 * A set used by {@link Interceptor} to set the team. Reset before every call to
	 * {@link #generate(int)}.
	 */
	protected transient EnumMap<MKind, Team> teams;

	private final boolean masterOfRats;

	private static final long serialVersionUID = -2192333840171035791L;

	public DMMonstersGenerator(HTitle<I> title, IRNG stable) {
		assert title.getKind() == TitleKind.DM;
		this.title = title;
		this.generateds = EnumMultiset.noneOf(MKind.class);
		this.sleepers = EnumMultiset.noneOf(MKind.class);
		this.teams = new EnumMap<MKind, Team>(MKind.class);
		/* 1/4 chance to have a master of rats */
		this.masterOfRats = stable.nextInt(4) == 0;
	}

	/**
	 * To call after deserialization
	 * 
	 * @param titre
	 */
	public void reinit(HTitle<I> titre) {
		assert titre.getKind() == TitleKind.DM;
		this.title = titre;
	}

	@Override
	public IMonstersGenerator<MKind, IAnimate> getDepthSpecificGenerator(
			IItemGenerator<I> ig, IRNG stable, I depth, boolean exotic) {
		if (sleepers == null) {
			/* this has been deserialized */
			sleepers = EnumMultiset.noneOf(MKind.class);
		} else
			sleepers.clear();
		if (teams == null) {
			/* this has been deserialized */
			teams = new EnumMap<MKind, Team>(MKind.class);
		} else
			teams.clear();

		final IMonstersGenerator<MKind, IAnimate> base = generate(depth, exotic);
		assert base != null;
		return exotic ? base : new Interceptor(base);
	}

	@Override
	public Set<MKind> getUniques() {
		return UNIQUES;
	}

	@Override
	public void configure(List<IAnimate> monsters, I depth_, DungeonGenerator dgen) {
		assert title.getKind() == TitleKind.DM;
		final int depth = ((IntegerLevelIdentifier) depth_).getDepth().intValue();
		if (depth == 2 && contains(monsters, MKind.CHAOS_FAIRY, 1)) {
			// See other #configure method too
			final IRoomGenerator croom = new ShallowRoomGenerator(new CircularRoomGenerator(), true);
			if (Global.DEBUG)
				Global.infoLog(Tags.GENERATION, "Installing room generator with watermark "
						+ SkeletalMapGenerator.CHAOS_FAIRY_ROOM + " for chaos fairies");
			dgen.installRoomGenerator(new DelegatingRoomGenerator(croom, SkeletalMapGenerator.CHAOS_FAIRY_ROOM), 100,
					new OneShot());
		}
		return;
	}

	@Override
	public /* @Nullable */ Map<IAnimate, Zone> configure(IRNG stable, ArrayList<IAnimate> monsters, I depth_,
			DungeonGenerator dgen, DungeonPrepper prepper) {
		Map<IAnimate, Zone> result = null;
		final Dungeon dungeon = prepper.getDungeon();
		assert title.getKind() == TitleKind.DM;
		final int depth = ((IntegerLevelIdentifier) depth_).getDepth().intValue();
		if (depth == 2) {
			// See other #configure method too
			final List<Zone> rooms = dungeon.getRooms();
			final int nbr = rooms.size();
			for (int i = 0; i < nbr; i++) {
				final Zone room = rooms.get(i);
				final IRoomGenerator rg = dgen.getRoomGenerator(room);
				if (rg == null) {
					Global.errLog(Tags.GENERATION, "No room generator for room: " + room);
					continue;
				}
				if (!(rg instanceof DelegatingRoomGenerator))
					continue;
				final DelegatingRoomGenerator drg = (DelegatingRoomGenerator) rg;
				if (drg.getIdentifier() != SkeletalMapGenerator.CHAOS_FAIRY_ROOM)
					continue;
				/* We have our guy */
				final Coord center = room.getCenter();
				if (center == null) {
					assert false;
					continue;
				}
				final IAnimate fairy = findUnbooked(monsters, MKind.CHAOS_FAIRY,
						result == null ? null : result.keySet());
				if (fairy == null) {
					assert false;
					continue;
				}
				if (result == null)
					result = new HashMap<IAnimate, Zone>();
				/* Record that the fairy should be put in the zone's center */
				result.put(fairy, new SingleCellZone(center));
			}
		}

		result = specifyTotemPlacement(stable, monsters, prepper, result);

		return result;
	}

	/**
	 * Call to do when a monster was generated externally (special room/quest).
	 * 
	 * @param mkind
	 */
	public void markGenerated(MKind mkind) {
		generateds.add(mkind);
	}

	private IMonstersGenerator<MKind, IAnimate> generate(I depth, boolean exotic) {
		assert sleepers.isEmpty();
		assert teams.isEmpty();
		final IMonstersGenerator<MKind, IAnimate> generator = getGenerator(
				((IntegerLevelIdentifier) depth).getDepth().intValue(), exotic);
		if (generator == null) {
			Global.errLog(Tags.GENERATION, "No monster generator for depth " + depth);
			final IntegerLevelIdentifier correction = ((DMTitle) title).getFirst();
			Global.errLog(Tags.GENERATION, "Instead using generator for depth " + correction);
			return getGenerator(correction.getDepth().intValue(), exotic);
		} else {
			return generator;
		}
	}

	/*
	 * Resist the tentation to check that a monster hasn't been generated already.
	 * It gets harmelessly broken when skipping an unbuilbdable level.
	 */
	/** @return The generator, or null if the depth is unrecognized. */
	private /* @Nullable */ IMonstersGenerator<MKind, IAnimate> getGenerator(int depth, boolean exotic) {
		if (depth == 1) { // Do not use Level.STARTING_DEPTH: handier when changing it for testing
			final EnumMultiset<MKind> mset = EnumMultiset.noneOf(MKind.class);
			mset.multiAdd(RAT, 5);
			mset.multiAdd(KOBOLD, 2);
			mset.add(GOBLIN);
			sleepers.add(GOBLIN);
			mset.add(WHITE_GHOST);
			teams.put(WHITE_GHOST, Team.NEUTRAL);
			return MGGBuilder.list(mset);
		} else if (depth == 2) {
			final ProbabilityTable<IMonstersGroupGenerator<MKind, IAnimate>> table = ProbabilityTable.create(5);
			table.add(CHAOS_DOG, 1);
			table.add(KOBOLD, 3);
			table.add(roulette(GOBLIN, GOBLIN_ARCHER), 3);
			table.add(RAT, 6);
			IMonstersGroupGenerator<MKind, IAnimate> must = CHAOS_FAIRY;
			sleepers.add(CHAOS_FAIRY); // see #configure methods too
			if (masterOfRats)
				must = and(must, Grouper.create(MGGBuilder.<MKind, IAnimate>list(RAT, 4, 4)));
			return MonstersGenerator.create(must, or(table));
		} else if (depth == 3) {
			final ProbabilityTable<IMonstersGroupGenerator<MKind, IAnimate>> table = ProbabilityTable.create(5);
			table.add(CHAOS_DOG, 2);
			table.add(KOBOLD, 3);
			table.add(roulette(GOBLIN, or(GOBLIN_ARCHER, GOBLIN_NINJA)), 3);
			table.add(RAT, 3);
			table.add(POISON_WORM, 1);
			/* TOTEMS without adorators: to show them to the player */
			IMonstersGroupGenerator<MKind, IAnimate> must = and(BABY_DRAGONS, TOTEMS);
			// Baby dragon is sleeping
			for (DragonColor dcolor : DragonColor.values()) {
				final MKind mk = dcolor.toMKind(true);
				if (mk != null)
					sleepers.add(mk);
			}
			if (masterOfRats)
				must = and(must, Grouper.create(MGGBuilder.<MKind, IAnimate>list(RAT, 5, 5)));
			final IMonstersGroupGenerator.Or<MKind, IAnimate> ort = or(table);
			ort.markOneShot(POISON_WORM);
			return MonstersGenerator.create(must, ort);
		} else if (depth == 4) {
			final ProbabilityTable<IMonstersGroupGenerator<MKind, IAnimate>> table = ProbabilityTable.create(5);
			table.add(CHAOS_DANCER, 1);
			table.add(CHAOS_DOG, 3);
			table.add(CHAOS_FAIRY, 1);
			table.add(GHOUL, 1);
			table.add(roulette(GOBLIN, GOBLINS_SPICING), 3);
			table.add(KOBOLD, 2);
			table.add(ORC, 1);
			table.add(SKELETON, 1);
			table.add(POISON_WORM, 1);
			final IMonstersGroupGenerator<MKind, IAnimate> must;
			final IMonstersGroupGenerator<MKind, IAnimate> totemg = or(getTotemGroup(TotemAdorators.KOBOLDS),
					getTotemGroup(TotemAdorators.GOBLINS));
			if (masterOfRats && !exotic) {
				assert depth == GreyCastleGridColors.GREY_CASTLE_END_DEPTH;
				final EnumMultiset<MKind> ratsNFriend = EnumMultiset.noneOf(MKind.class);
				ratsNFriend.add(MKind.MASTER_OF_RATS);
				ratsNFriend.multiAdd(MKind.RAT, 6);
				must = MGGBuilder.and(totemg, Grouper.create(MGGBuilder.<MKind, IAnimate>list(ratsNFriend)));
			} else
				must = totemg;
			final IMonstersGroupGenerator.Or<MKind, IAnimate> ort = or(table);
			ort.markOneShot(GHOUL);
			ort.markOneShot(POISON_WORM);
			return MonstersGenerator.create(must, ort);
		} else if (depth == 5) {
			final ProbabilityTable<IMonstersGroupGenerator<MKind, IAnimate>> table = ProbabilityTable.create(5);
			table.add(CHAOS_DANCER, 1);
			table.add(CHAOS_DOG, 2);
			table.add(CHAOS_DWARF_HANDGUNNER, 1);
			table.add(CHAOS_FAIRY, 1);
			/* Ghouls are always in group if more than 1 */
			final IMonstersGroupGenerator<MKind, IAnimate> ghouls = Grouper
					.create(MGGBuilder.<MKind, IAnimate>list(GHOUL, 2, 3));
			table.add(ghouls, 1);
			table.add(roulette(GOBLIN, GOBLINS_SPICING), 3);
			table.add(KNIGHT, 1);
			table.add(KOBOLD, 1);
			table.add(BOUNTY_HUNTRESS, 1);
			table.add(roulette(ORC, or(ORC_CROSSBOWMAN, ORC_SHAMAN)), 3);
			table.add(POISON_WORM, 1);
			table.add(SKELETON, 1);
			final IMonstersGroupGenerator<MKind, IAnimate> totemg = or(getTotemGroup(TotemAdorators.KOBOLDS),
					getTotemGroup(TotemAdorators.GOBLINS));
			final IMonstersGroupGenerator.Or<MKind, IAnimate> ort = or(table);
			ort.markOneShot(BOUNTY_HUNTRESS);
			ort.markOneShot(ghouls);
			ort.markOneShot(POISON_WORM);
			return MonstersGenerator.create(maybe(totemg, 3), ort);
		} else if (depth == 6) {
			final ProbabilityTable<IMonstersGroupGenerator<MKind, IAnimate>> table = ProbabilityTable.create(5);
			table.add(CHAOS_DANCER, 1);
			table.add(CHAOS_DOG, 1);
			table.add(CHAOS_DWARF_HANDGUNNER, 1);
			table.add(CHAOS_FAIRY, 1);
			/* Ghouls are always in group if more than 1 */
			final IMonstersGroupGenerator<MKind, IAnimate> ghouls = Grouper
					.create(MGGBuilder.<MKind, IAnimate>list(GHOUL, 2, 4));
			table.add(ghouls, 2);
			table.add(roulette(GOBLIN, GOBLINS_HOT_SPICING), 1);
			table.add(KNIGHT, 1);
			if (generateds.count(BOUNTY_HUNTRESS) < 2)
				table.add(BOUNTY_HUNTRESS, 1);
			table.add(roulette(ORC, ORCS_SPICING), 2);
			table.add(SKELETON, 1);
			/* Baby dragons are still dangerous as this level, hence optional */
			table.add(or(BABY_DRAGONS, SPIDER_WHITE), 1);
			final IMonstersGroupGenerator.Or<MKind, IAnimate> ort = or(table);
			if (table.getDomain().contains(BOUNTY_HUNTRESS))
				ort.markOneShot(BOUNTY_HUNTRESS);
			ort.markOneShot(ghouls);
			ort.markOneShot(SKELETON);
			return MonstersGenerator.create(ort);
		} else if (depth == 7) {
			final ProbabilityTable<IMonstersGroupGenerator<MKind, IAnimate>> table = ProbabilityTable.create(5);
			table.add(CHAOS_DWARF_HANDGUNNER, 1);
			table.add(CHAOS_FAIRY, 1);
			if (!exotic)
				table.add(DEATH_MAGE, 1);
			/* Ghouls are always in group if more than 1 */
			final IMonstersGroupGenerator<MKind, IAnimate> ghouls = Grouper
					.create(MGGBuilder.<MKind, IAnimate>list(GHOUL, 2, 4));
			table.add(ghouls, 2);
			table.add(or(GOBLIN, GOBLINS_HOT_SPICING), 1);
			table.add(or(KNIGHT_BLUE, KNIGHT), 1);
			if (generateds.count(BOUNTY_HUNTRESS) < 2)
				table.add(BOUNTY_HUNTRESS, 1);
			table.add(roulette(ORC, ORCS_HOT_SPICING), 3);
			table.add(or(SPIDER_BLACK, SPIDER_WHITE), 1);
			final IMonstersGroupGenerator.Or<MKind, IAnimate> ort = or(table);
			if (!exotic)
				ort.markOneShot(DEATH_MAGE);
			ort.markOneShot(ghouls);
			if (table.getDomain().contains(BOUNTY_HUNTRESS))
				ort.markOneShot(BOUNTY_HUNTRESS);
			return MonstersGenerator.create(ort);
		} else if (depth == 8) {
			final ProbabilityTable<IMonstersGroupGenerator<MKind, IAnimate>> table = ProbabilityTable.create(5);
			table.add(CHAOS_DWARF_HANDGUNNER, 1);
			table.add(CHAOS_FAIRY, 1);
			if (!generatedAlready(DEATH_MAGE) && !exotic)
				table.add(DEATH_MAGE, 1);
			table.add(roulette(GOBLIN, or(GOBLIN_NINJA, GOBLIN_ASSASSIN)), 1);
			table.add(KNIGHT_BLUE, 1);
			if (generateds.count(BOUNTY_HUNTRESS) < 2)
				table.add(BOUNTY_HUNTRESS, 1);
			table.add(MUD_GOLEM, 2);
			table.add(roulette(ORC, ORC_WARRIOR), 4);
			table.add(SMALL_SPIDERS, 1);
			table.add(BABY_DRAGONS, 1);
			final IMonstersGroupGenerator<MKind, IAnimate> totemg = getTotemGroup(TotemAdorators.ORCS);
			final IMonstersGroupGenerator.Or<MKind, IAnimate> ort = or(table);
			if (!generatedAlready(DEATH_MAGE) && !exotic)
				ort.markOneShot(DEATH_MAGE);
			if (table.getDomain().contains(BOUNTY_HUNTRESS))
				ort.markOneShot(BOUNTY_HUNTRESS);
			return MonstersGenerator.create(maybe(totemg, 3), ort);
		} else if (depth == 9) {
			final ProbabilityTable<IMonstersGroupGenerator<MKind, IAnimate>> table = ProbabilityTable.create(5);
			table.add(BABY_DRAGONS, 1);
			table.add(CHAOS_FAIRY, 1);
			if (!generatedAlready(DEATH_MAGE) && !exotic)
				table.add(DEATH_MAGE, 1);
			table.add(KNIGHT_N_SUPPORT, 1);
			table.add(MUD_GOLEM, 2);
			table.add(roulette(ORC, or(OGRE, ORC_WARRIOR)), 4);
			table.add(SMALL_SPIDERS, 1);
			final IMonstersGroupGenerator<MKind, IAnimate> totemg = getTotemGroup(TotemAdorators.ORCS);
			final IMonstersGroupGenerator.Or<MKind, IAnimate> ort = or(table);
			if (!generatedAlready(DEATH_MAGE) && !exotic)
				ort.markOneShot(DEATH_MAGE);
			ort.markOneShot(KNIGHT_N_SUPPORT);
			return MonstersGenerator.create(maybe(totemg, 3), ort);
		} else if (depth == 10) {
			final ProbabilityTable<IMonstersGroupGenerator<MKind, IAnimate>> table = ProbabilityTable.create(5);
			table.add(BABY_DRAGONS, 1);
			final boolean dm = !generatedAlready(DEATH_MAGE) && !exotic;
			if (dm)
				table.add(DEATH_MAGE, 1);
			final IMonstersGroupGenerator<MKind, IAnimate> kns = or(KNIGHT_N_SUPPORT, BLUE_KNIGHT_N_SUPPORT);
			table.add(kns, 1);
			table.add(MUD_GOLEM, 2);
			table.add(ORC, 2);
			/* First depth with OGRE_SHAMAN, used in DMItemGenerator */
			table.add(OGRE_ROULETTE, 3);
			table.add(or(SPIDER_GREEN, SPIDER_PINK), 1);
			table.add(ORC_WARRIOR, 2);
			final IMonstersGroupGenerator.Or<MKind, IAnimate> ort = or(table);
			if (dm)
				ort.markOneShot(DEATH_MAGE);
			ort.markOneShot(kns);
			return MonstersGenerator.create(ort);
		} else if (depth == 11) {
			final ProbabilityTable<IMonstersGroupGenerator<MKind, IAnimate>> table = ProbabilityTable.create(5);
			table.add(BABY_DRAGONS, 1);
			table.add(BLUE_KNIGHT_N_SUPPORT, 1);
			table.add(MUD_GOLEM, 1);
			table.add(ORC, 2);
			table.add(OGRE_ROULETTE, 4);
			table.add(TROLL, 1);
			table.add(ORC_WARRIOR, 2);
			final IMonstersGroupGenerator.Or<MKind, IAnimate> ort = or(table);
			ort.markOneShot(BLUE_KNIGHT_N_SUPPORT);
			return MonstersGenerator.create(ort);
		} else if (depth == 12) {
			final ProbabilityTable<IMonstersGroupGenerator<MKind, IAnimate>> table = ProbabilityTable.create(5);
			table.add(MUD_GOLEM, 1);
			table.add(ORC, 1);
			table.add(OGRE_ROULETTE, 3);
			table.add(TROLL, 1);
			table.add(ORC_WARRIOR, 1);
			return MonstersGenerator.create(or(KOBOLD_WIZARD, TROLL), or(table));
		} else if (depth == 13) {
			final ProbabilityTable<IMonstersGroupGenerator<MKind, IAnimate>> table = ProbabilityTable.create(5);
			table.add(SPIDER_BLACK, 1);
			table.add(ADULT_DRAGONS, 1);
			table.add(CERBERUS, 1);
			sleepers.add(CERBERUS);
			table.add(LICH, 1);
			table.add(MUD_GOLEM, 1);
			table.add(SPIDER_MOTHER, 1);
			table.add(OGRE_ROULETTE, 2);
			table.add(TROLL, 2);
			table.add(MOUNTAIN_TROLL, 2);
			table.add(ORC_WARRIOR, 1);
			final IMonstersGroupGenerator.Or<MKind, IAnimate> ort = or(table);
			ort.markOneShot(ADULT_DRAGONS);
			ort.markOneShot(CERBERUS);
			ort.markOneShot(LICH);
			ort.markOneShot(SPIDER_MOTHER);
			return MonstersGenerator.create(or(KOBOLD_WIZARD, TROLL), ort);
		} else if (depth == DMTitle.MAX_DEPTH) {
			final ProbabilityTable<IMonstersGroupGenerator<MKind, IAnimate>> table = ProbabilityTable.create(5);
			table.add(SPIDER_BLACK, 1);
			final boolean cerberus = !generatedAlready(CERBERUS) && !exotic;
			if (cerberus)
				table.add(CERBERUS, 1);
			table.add(LICH, 1);
			table.add(MUD_GOLEM, 1);
			final boolean mos = !generatedAlready(SPIDER_MOTHER);
			if (mos)
				table.add(SPIDER_MOTHER, 1);
			table.add(OGRE_ROULETTE, 2);
			table.add(TROLL, 2);
			table.add(MOUNTAIN_TROLL, 2);
			table.add(ORC_WARRIOR, 1);
			final IMonstersGroupGenerator.Or<MKind, IAnimate> ort = or(table);
			if (mos)
				ort.markOneShot(SPIDER_MOTHER);
			if (cerberus)
				ort.markOneShot(CERBERUS);
			ort.markOneShot(LICH);
			return MonstersGenerator.create(ADULT_DRAGONS, ort);
		} else
			return null;
	}

	private boolean generatedAlready(MKind mk) {
		return 1 <= generateds.count(mk);
	}

	/**
	 * @param stable
	 * @param monsters
	 *            Monsters generated by {@code this}.
	 * @param dgen
	 *            The dungeon generator
	 * @param result_
	 *            The base result
	 * @return result_ augmented, or null
	 */
	private /* @Nullable */ Map<IAnimate, Zone> specifyTotemPlacement(IRNG stable, ArrayList<IAnimate> monsters,
			DungeonPrepper prepper, /* @Nullable */ Map<IAnimate, Zone> result_) {
		Map<IAnimate, Zone> result = result_;
		final int nbm = monsters.size();
		for (int i = 0; i < nbm; i++) {
			final IAnimate totem = monsters.get(i);
			final MKind mk = totem.getMonsterKind();
			if (mk.toTotemKind() == null)
				continue;
			final /* @Nullable */ IGroup group = totem.getGroup();
			final /* @Nullable */ Set<IAnimate> members = group == null ? null : group.getMembers();
			final int minsz = members == null ? 1 : (members.size() * 3);
			final Zone room = prepper.findAvailableRoomBySize(-1, stable, minsz, 3, 3, true);
			if (room == null) {
				if (Global.DEBUG)
					Global.infoLog(Tags.GENERATION, "Cannot find large enough room to place totem group: " + members);
				if (members == null)
					monsters.remove(totem);
				else
					monsters.removeAll(members);
				/* Cannot continue loop, because it content was muted, 'i' is invalid */
				return specifyTotemPlacement(stable, monsters, prepper, result);
			}
			final Coord center = room.getCenter();
			if (center == null) {
				assert false;
				continue;
			}
			/*
			 * We found a room. Let's put the totem in the center, and assign the room to
			 * the members.
			 */
			if (result == null)
				result = new HashMap<IAnimate, Zone>();
			for (int j = 0; j < nbm; j++) {
				final IAnimate monster = monsters.get(j);
				if (monster == totem)
					/* Put totem in center of room, be it in a group or not */
					result.put(monster, new SingleCellZone(center));
				else if (members != null && members.contains(monster)) {
					/* So that monster starts in this room */
					result.put(monster, room);
					/* So that monster stays in this room */
					monster.getAI().setZone(room);
				}
			}
			prepper.getAvailables().book(room);
			if (Global.DEBUG)
				Global.infoLog(Tags.GENERATION, "Placed totem group in room: " + room + ": " + group);
		}
		return result;
	}

	/**
	 * @author smelC
	 */
	private static enum TotemAdorators {
		GOBLINS, KOBOLDS, ORCS
	}

	/**
	 * @param ta
	 * @return A generator that generates a group containing a single totem and a
	 *         group of adorators.
	 */
	private static IMonstersGroupGenerator<MKind, IAnimate> getTotemGroup(TotemAdorators ta) {
		IMonstersGroupGenerator<MKind, IAnimate> adorators = null;
		switch (ta) {
		case GOBLINS: {
			final IMonstersGroupGenerator<MKind, IAnimate> roulette = MGGBuilder.roulette(MKind.GOBLIN,
					GOBLINS_SPICING);
			adorators = MGGBuilder.repeater(roulette, 4, 6);
			break;
		}
		case KOBOLDS:
			adorators = MGGBuilder.list(MKind.KOBOLD, 4, 7);
			break;
		case ORCS: {
			final IMonstersGroupGenerator<MKind, IAnimate> roulette = MGGBuilder.roulette(MKind.ORC, ORCS_SPICING);
			adorators = MGGBuilder.repeater(roulette, 4, 6);
			break;
		}
		}
		if (adorators == null)
			throw Exceptions.newUnmatchedISE(ta);
		return Grouper.create(and(TOTEMS, adorators));
	}

	/**
	 * @param monsters
	 * @param searched
	 * @param bookeds
	 * @return The first member of {@code monsters} that isn't in {@code bookeds}
	 *         and whose kind is {@code searched}.
	 */
	private static IAnimate findUnbooked(List<IAnimate> monsters, MKind searched,
			/* @Nullable */ Set<IAnimate> bookeds) {
		final int sz = monsters.size();
		for (int i = 0; i < sz; i++) {
			final IAnimate monster = monsters.get(i);
			if (monster.getMonsterKind() == searched && (bookeds == null || !bookeds.contains(monster)))
				return monster;
		}
		return null;
	}

	/**
	 * @param monsters
	 * @param mk
	 * @param count
	 * @return whether {@code monsters} contains {@code mk} at least {@code count}
	 *         times.
	 */
	private static boolean contains(List<IAnimate> monsters, MKind mk, int count) {
		int objective = count;
		final int sz = monsters.size();
		for (int i = 0; i < sz; i++) {
			if (monsters.get(i).getMonsterKind() == mk) {
				objective--;
				if (objective == 0)
					return true;
			}
		}
		return false;
	}

	/**
	 * The filler of {@link DMMonstersGenerator#generateds} and
	 * {@link DMMonstersGenerator#sleepers}.
	 * 
	 * @author smelC
	 */
	private final class Interceptor extends DelegatingMG<MKind, IAnimate> {

		protected Interceptor(IMonstersGenerator<MKind, IAnimate> delegate) {
			super(delegate);
		}

		@Override
		protected void intercept(List<IAnimate> generateds_) {
			final int sz = generateds_.size();
			final EnumMultiset<MKind> sleeperz = DMMonstersGenerator.this.sleepers;
			final EnumMap<MKind, Team> teamz = DMMonstersGenerator.this.teams;
			assert sleeperz != null;
			for (int i = 0; i < sz; i++) {
				final IAnimate generated = generateds_.get(i);
				final MKind mkind = generated.getMonsterKind();
				if (1 <= sleepers.count(mkind)) {
					Animates.setSleeping(generated);
					final boolean rmed = sleepers.removeOne(mkind);
					assert rmed;
				}
				if (teamz.containsKey(mkind)) {
					generated.setTeam(teams.get(mkind));
				}
				DMMonstersGenerator.this.generateds.add(mkind);
				/*
				 * No doesn't hold when some level fails with the UnbuildableLevel exception and
				 * a level at some depth gets recreated twice or more. To enhance that we would
				 * need to track generation for each depth separately and reset a depth when the
				 * exception is raised in LevelGeneratorTest.
				 */
				// assert !getUniques().contains(mkind)
				// || DMNewNewMonsterGenerator.this.generateds.count(mkind) <= 1 : mkind
				// + "'s uniqueness is broken";
			}
		}

	}

	/**
	 * @author smelC
	 */
	private static final class Grouper extends DelegatingMGG<MKind, IAnimate> {

		protected Grouper(IMonstersGroupGenerator<MKind, IAnimate> delegate) {
			super(delegate);
		}

		protected static Grouper create(IMonstersGroupGenerator<MKind, IAnimate> delegate) {
			return new Grouper(delegate);
		}

		@Override
		protected void intercept(List<IAnimate> animates) {
			final int sz = animates.size();
			HashSet<IAnimate> set = new HashSet<IAnimate>(animates);
			final IGroup group = new IGroup.Impl(set);
			for (int i = 0; i < sz; i++) {
				final IAnimate animate = animates.get(i);
				final IGroup gr = animate.getGroup();
				if (gr == null) {
					set.add(animate);
					animate.setGroup(group);
				} else
					Global.errLog(Tags.GAME, "Not changing group of " + animate);
			}
		}

	}
}
