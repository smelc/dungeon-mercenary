package com.hgames.core.dungeonmercenary;

import static com.hgames.core.monster.MKind.CHAOS_DOG;
import static com.hgames.core.monster.MKind.CHAOS_FAIRY;
import static com.hgames.core.monster.MKind.GOBLIN;
import static com.hgames.core.monster.MKind.GOBLIN_LEADER;
import static com.hgames.core.monster.MKind.GOBLIN_NECROMANCER;
import static com.hgames.core.monster.MKind.GOBLIN_NINJA;
import static com.hgames.core.monster.MKind.KOBOLD;
import static com.hgames.core.monster.MKind.OGRE;
import static com.hgames.core.monster.MKind.ORC;
import static com.hgames.core.monster.MKind.ORC_SHAMAN;
import static com.hgames.core.monster.MKind.ORC_WITCH;
import static com.hgames.core.monster.MKind.RAT;
import static com.hgames.core.monster.MKind.URUK_HAI;
import static com.hgames.core.monster.MKind.WHITE_SPIDER;
import static com.hgames.rhogue.generation.monsters.group.MGGBuilder.or;
import static com.hgames.rhogue.generation.monsters.group.MGGBuilder.roulette;

import java.util.Collection;
import java.util.List;

import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.monster.DragonColor;
import com.hgames.core.monster.MKind;
import com.hgames.core.monster.MonsterFaction;
import com.hgames.core.monster.TotemKind;
import com.hgames.lib.collection.list.Lists;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.rhogue.generation.monsters.generator.IMonstersGenerator;
import com.hgames.rhogue.generation.monsters.generator.MonstersGenerator;
import com.hgames.rhogue.generation.monsters.group.IMonstersFactory;
import com.hgames.rhogue.generation.monsters.group.IMonstersGroupGenerator;
import com.hgames.rhogue.generation.monsters.group.MGGBuilder;
import com.hgames.rhogue.rng.ProbabilityTable;

import squidpony.squidmath.RNG;

/**
 * @author smelC
 */
public class DMNewNewMonsterGenerator implements IMonstersGenerator<MKind, IAnimate> {

	private static final IMonstersGroupGenerator<MKind, IAnimate> BABY_DRAGONS;

	private static final IMonstersGroupGenerator<MKind, IAnimate> GOBLINS_SPICING = or(GOBLIN_LEADER, GOBLIN_NINJA,
			GOBLIN_NECROMANCER);

	private static final MonsterFaction KOBOLDS = new MonsterFaction(
			MGGBuilder.<MKind, IAnimate>list(MKind.KOBOLD, 2, 3), MGGBuilder.<MKind, IAnimate>list(MKind.KOBOLD, 3, 5),
			MKind.KOBOLD_WIZARD);

	private static final IMonstersGroupGenerator<MKind, IAnimate> ORCS_SPICING = or(ORC_SHAMAN, ORC_WITCH);
	private static final IMonstersGroupGenerator<MKind, IAnimate> ORCS_HOT_SPICING = or(ORC_SHAMAN, ORC_WITCH, OGRE,
			URUK_HAI);

	private static final MonsterFaction RATS = new MonsterFaction(MGGBuilder.<MKind, IAnimate>list(MKind.RAT, 3, 5),
			MGGBuilder.<MKind, IAnimate>list(MKind.RAT, 4, 7), MKind.RAT_LEADER);

	private static final MonsterFaction SKELETONS = new MonsterFaction(
			MGGBuilder.<MKind, IAnimate>list(MKind.SKELETON, 3, 4),
			MGGBuilder.<MKind, IAnimate>list(MKind.SKELETON, 4, 7), null);

	/** The disjunction of all possible totems */
	private static final IMonstersGroupGenerator<MKind, IAnimate> TOTEMS;

	private static final IMonstersGenerator<MKind, IAnimate> DEPTH_1;

	static {
		final List<IMonstersGroupGenerator<MKind, IAnimate>> individualBabyDragons = Lists
				.newArrayListWithExpectedSize(2);
		for (DragonColor dc : DragonColor.values()) {
			final MKind mk = dc.toMKind(true);
			if (mk != null)
				individualBabyDragons.add(mk);
		}
		BABY_DRAGONS = MGGBuilder.or(individualBabyDragons);

		final List<IMonstersGroupGenerator<MKind, IAnimate>> individualTotems = Lists
				.newArrayListWithExpectedSize(TotemKind.values().length);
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

	public DMNewNewMonsterGenerator(int depth) {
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
			final ProbabilityTable<IMonstersGroupGenerator<MKind, IAnimate>> table = ProbabilityTable.create(5);
			table.add(CHAOS_DOG, 1);
			table.add(KOBOLD, 3);
			table.add(roulette(GOBLIN, GOBLIN_LEADER), 3);
			table.add(RAT, 6);
			// FIXME CH. Should be made sleeping
			final IMonstersGroupGenerator<MKind, IAnimate> must = CHAOS_FAIRY;
			return MonstersGenerator.create(must, or(table));
		} else if (depth == 3) {
			final ProbabilityTable<IMonstersGroupGenerator<MKind, IAnimate>> table = ProbabilityTable.create(5);
			table.add(CHAOS_DOG, 2);
			table.add(KOBOLD, 3);
			table.add(roulette(GOBLIN, or(GOBLIN_LEADER, GOBLIN_NINJA)), 3);
			table.add(RAT, 4);
			final IMonstersGroupGenerator<MKind, IAnimate> must = MGGBuilder.and(BABY_DRAGONS, TOTEMS);
			return MonstersGenerator.create(must, or(table));
		} else if (depth == 4) {
			final ProbabilityTable<IMonstersGroupGenerator<MKind, IAnimate>> table = ProbabilityTable.create(5);
			table.add(KOBOLD, 2);
			table.add(CHAOS_DOG, 3);
			table.add(CHAOS_FAIRY, 1);
			table.add(roulette(GOBLIN, GOBLINS_SPICING), 4);
			table.add(ORC, 2);
			return MonstersGenerator.create(or(table));
		} else if (depth == 5) {
			final ProbabilityTable<IMonstersGroupGenerator<MKind, IAnimate>> table = ProbabilityTable.create(5);
			table.add(KOBOLD, 1);
			table.add(CHAOS_DOG, 2);
			table.add(CHAOS_FAIRY, 1);
			table.add(roulette(GOBLIN, GOBLINS_SPICING), 3);
			table.add(roulette(ORC, ORC_SHAMAN), 4);
			return MonstersGenerator.create(or(table));
		} else if (depth == 6) {
			final ProbabilityTable<IMonstersGroupGenerator<MKind, IAnimate>> table = ProbabilityTable.create(5);
			table.add(CHAOS_DOG, 1);
			table.add(CHAOS_FAIRY, 1);
			table.add(roulette(GOBLIN, GOBLINS_SPICING), 1);
			table.add(roulette(ORC, ORCS_SPICING), 4);
			/* Baby dragons are still dangerous as this level, hence optional */
			table.add(or(BABY_DRAGONS, WHITE_SPIDER), 1);
			return MonstersGenerator.create(or(table));
		} else if (depth == 7) {
			final ProbabilityTable<IMonstersGroupGenerator<MKind, IAnimate>> table = ProbabilityTable.create(5);
			table.add(CHAOS_DOG, 1);
			table.add(CHAOS_FAIRY, 1);
			table.add(roulette(GOBLIN, GOBLINS_SPICING), 1);
			table.add(roulette(ORC, ORCS_HOT_SPICING), 4);
			table.add(WHITE_SPIDER, 1);
			return MonstersGenerator.create(or(table));
		} else
			return null;
	}

}
