package com.hgames.core.dungeonmercenary;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.monster.MKind;
import com.hgames.core.monster.MonsterFaction;
import com.hgames.core.monster.TotemKind;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.rhogue.generation.monsters.generator.IMonstersGenerator;
import com.hgames.rhogue.generation.monsters.generator.MonstersGenerator;
import com.hgames.rhogue.generation.monsters.group.IMonstersFactory;
import com.hgames.rhogue.generation.monsters.group.IMonstersGroupGenerator;
import com.hgames.rhogue.generation.monsters.group.MGGBuilder;
import com.hgames.rhogue.rng.ProbabilityTable;

import squidpony.squidmath.RNG;

/**
 * The implementations of {@link IMonstersGenerator} used in Dungeon Mercenary.
 * 
 * @author smelC
 * @see DMMonsterGenerator The old implementation
 */
public class DMNewMonsterGenerator implements IMonstersGenerator<MKind, IAnimate> {

	private static final MonsterFaction GOBLINS = new MonsterFaction(
			MGGBuilder.<MKind, IAnimate>list(MKind.GOBLIN, 2, 3), MGGBuilder.<MKind, IAnimate>list(MKind.GOBLIN, 3, 5),
			MGGBuilder.or(MKind.GOBLIN_LEADER, MKind.GOBLIN_NINJA, MKind.GOBLIN_NECROMANCER));

	private static final MonsterFaction KOBOLDS = new MonsterFaction(
			MGGBuilder.<MKind, IAnimate>list(MKind.KOBOLD, 2, 3), MGGBuilder.<MKind, IAnimate>list(MKind.KOBOLD, 3, 5),
			MKind.KOBOLD_WIZARD);

	private static final MonsterFaction ORCS = new MonsterFaction(MGGBuilder.<MKind, IAnimate>list(MKind.ORC, 2, 3),
			MGGBuilder.<MKind, IAnimate>list(MKind.ORC, 3, 5),
			MGGBuilder.or(MKind.ORC_SHAMAN, MKind.ORC_WITCH, MKind.OGRE));

	private static final MonsterFaction RATS = new MonsterFaction(MGGBuilder.<MKind, IAnimate>list(MKind.RAT, 3, 5),
			MGGBuilder.<MKind, IAnimate>list(MKind.RAT, 4, 7), MKind.RAT_LEADER);

	private static final MonsterFaction SKELETONS = new MonsterFaction(
			MGGBuilder.<MKind, IAnimate>list(MKind.SKELETON, 3, 4),
			MGGBuilder.<MKind, IAnimate>list(MKind.SKELETON, 4, 7), null);

	/** The disjunction of all possible totems */
	private static final IMonstersGroupGenerator<MKind, IAnimate> TOTEMS;

	private static final IMonstersGenerator<MKind, IAnimate> DEPTH_1;

	static {
		final List<IMonstersGroupGenerator<MKind, IAnimate>> individualTotems = new ArrayList<IMonstersGroupGenerator<MKind, IAnimate>>(
				TotemKind.values().length);
		for (TotemKind tk : TotemKind.values())
			individualTotems.add(tk.toMKind());
		TOTEMS = MGGBuilder.or(individualTotems);

		final EnumMultiset<MKind> depth1 = EnumMultiset.noneOf(MKind.class);
		depth1.multiAdd(MKind.RAT, 4);
		depth1.add(MKind.RAT_LEADER);
		depth1.multiAdd(MKind.KOBOLD, 2);
		depth1.add(MKind.GOBLIN); // FIXME Make me sleepy
		depth1.add(MKind.WHITE_GHOST);
		DEPTH_1 = MGGBuilder.list(depth1);
	}

	protected final int depth;

	public DMNewMonsterGenerator(int depth) {
		this.depth = depth;
	}

	@Override
	public void generate(IMonstersFactory<MKind, IAnimate> factory, RNG rng, Collection<IAnimate> acc, int size) {
		getGenerator().generate(factory, rng, acc, size);
	}

	private IMonstersGenerator<MKind, IAnimate> getGenerator() {
		if (depth == 1)
			return DEPTH_1;
		else if (depth == 2) {
			final IMonstersGroupGenerator<MKind, IAnimate> must = MKind.CHAOS_FAIRY;
			final ProbabilityTable<IMonstersGroupGenerator<MKind, IAnimate>> table = ProbabilityTable.create(5);
			table.add(MKind.CHAOS_DOG, 1);
			table.add(KOBOLDS.getBand(), 2);
			table.add(GOBLINS.getBand(), 1);
			table.add(MGGBuilder.and(GOBLINS.getBand(), MKind.GOBLIN_LEADER), 1);
			table.add(RATS.getBand(), 4);
			return new MonstersGenerator<MKind, IAnimate>(must, MGGBuilder.or(table));
		} else if (depth == 3) {
			final IMonstersGroupGenerator<MKind, IAnimate> must = TOTEMS;
			final ProbabilityTable<IMonstersGroupGenerator<MKind, IAnimate>> table = ProbabilityTable.create(5);
			table.add(MKind.CHAOS_DOG, 2);
			table.add(KOBOLDS.getBand(), 2);
			table.add(GOBLINS.getBand(), 1);
			table.add(MGGBuilder.and(GOBLINS.getBand(), MGGBuilder.or(MKind.GOBLIN_LEADER, MKind.GOBLIN_NINJA)), 1);
			table.add(RATS.getBand(), 1);
			return new MonstersGenerator<MKind, IAnimate>(must, MGGBuilder.or(table));
		} else if (depth == 4) {
			final ProbabilityTable<IMonstersGroupGenerator<MKind, IAnimate>> table = ProbabilityTable.create(5);
			table.add(MGGBuilder.and(MKind.CHAOS_DOG, MKind.CHAOS_DOG), 2);
			table.add(MKind.CHAOS_FAIRY, 1);
			table.add(KOBOLDS.getBand(), 2);
			table.add(GOBLINS.getVerySpicedBand(), 2);
			table.add(ORCS.getBand(), 2);
			return new MonstersGenerator<MKind, IAnimate>(null, MGGBuilder.or(table));
		} else
			return null;
	}

}
