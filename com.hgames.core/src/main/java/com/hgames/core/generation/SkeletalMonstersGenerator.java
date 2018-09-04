package com.hgames.core.generation;

import static com.hgames.core.monster.MKind.KNIGHT_BLUE;
import static com.hgames.core.monster.MKind.CHAOS_DWARF_HANDGUNNER;
import static com.hgames.core.monster.MKind.GOBLIN_ARCHER;
import static com.hgames.core.monster.MKind.GOBLIN_MECHANIC;
import static com.hgames.core.monster.MKind.GOBLIN_NECROMANCER;
import static com.hgames.core.monster.MKind.GOBLIN_NINJA;
import static com.hgames.core.monster.MKind.KNIGHT;
import static com.hgames.core.monster.MKind.OGRE;
import static com.hgames.core.monster.MKind.OGRE_ARTILLERYMAN;
import static com.hgames.core.monster.MKind.OGRE_SHAMAN;
import static com.hgames.core.monster.MKind.ORC_CROSSBOWMAN;
import static com.hgames.core.monster.MKind.ORC_SHAMAN;
import static com.hgames.core.monster.MKind.ORC_WITCH;
import static com.hgames.core.monster.MKind.ORC_WARRIOR;
import static com.hgames.rhogue.generation.monsters.group.MGGBuilder.and;
import static com.hgames.rhogue.generation.monsters.group.MGGBuilder.or;
import static com.hgames.rhogue.generation.monsters.group.MGGBuilder.roulette3;

import java.util.EnumSet;
import java.util.List;

import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.monster.HMonstersGenerator;
import com.hgames.core.monster.MKind;
import com.hgames.core.monster.mkinds.DragonColor;
import com.hgames.core.monster.mkinds.SpiderKind;
import com.hgames.core.monster.mkinds.TotemKind;
import com.hgames.core.title.HTitle;
import com.hgames.lib.Exceptions;
import com.hgames.lib.collection.list.Lists;
import com.hgames.rhogue.generation.monsters.group.IMonstersGroupGenerator;
import com.hgames.rhogue.generation.monsters.group.MGGBuilder;
import com.hgames.rhogue.level.ILevelIdentifier;

/**
 * @author smelC
 *
 * @param <I>
 */
public abstract class SkeletalMonstersGenerator<I extends ILevelIdentifier> implements HMonstersGenerator<I> {

	protected transient HTitle<I> title;
	protected static final IMonstersGroupGenerator<MKind, IAnimate> ADULT_DRAGONS;
	protected static final IMonstersGroupGenerator<MKind, IAnimate> BABY_DRAGONS;
	protected static final IMonstersGroupGenerator.Or<MKind, IAnimate> GOBLINS_SPICING = or(GOBLIN_ARCHER, GOBLIN_NINJA,
			GOBLIN_NECROMANCER);
	protected static final IMonstersGroupGenerator<MKind, IAnimate> GOBLINS_HOT_SPICING = GOBLINS_SPICING
			.disjunct(GOBLIN_MECHANIC, 1);
	protected static final IMonstersGroupGenerator<MKind, IAnimate> KNIGHT_N_SUPPORT = and(KNIGHT,
			CHAOS_DWARF_HANDGUNNER, CHAOS_DWARF_HANDGUNNER);
	protected static final IMonstersGroupGenerator<MKind, IAnimate> BLUE_KNIGHT_N_SUPPORT = and(KNIGHT_BLUE,
			CHAOS_DWARF_HANDGUNNER, CHAOS_DWARF_HANDGUNNER);
	protected static final IMonstersGroupGenerator<MKind, IAnimate> ORCS_SPICING = or(ORC_CROSSBOWMAN, ORC_SHAMAN,
			ORC_WITCH);
	protected static final IMonstersGroupGenerator<MKind, IAnimate> ORCS_HOT_SPICING = or(ORC_CROSSBOWMAN, ORC_SHAMAN,
			ORC_WITCH, OGRE, ORC_WARRIOR);
	private static final IMonstersGroupGenerator<MKind, IAnimate> OGRE_SPICING = or(OGRE_ARTILLERYMAN, OGRE_SHAMAN);
	protected static final IMonstersGroupGenerator<MKind, IAnimate> OGRE_ROULETTE = roulette3(OGRE, OGRE_SPICING);
	protected static final IMonstersGroupGenerator<MKind, IAnimate> SMALL_SPIDERS;
	/** The disjunction of all possible totems */
	protected static final IMonstersGroupGenerator<MKind, IAnimate> TOTEMS;

	private static final long serialVersionUID = -5525695133701748241L;

	static {
		{
			final List<IMonstersGroupGenerator<MKind, IAnimate>> individualAdultDragons = Lists
					.newArrayListWithExpectedSize(DragonColor.values().length);
			for (DragonColor dc : DragonColor.values()) {
				final MKind mk = dc.toMKind(false);
				if (mk != null)
					individualAdultDragons.add(mk);
			}
			ADULT_DRAGONS = MGGBuilder.or(individualAdultDragons);
		}

		{
			final List<IMonstersGroupGenerator<MKind, IAnimate>> individualBabyDragons = Lists
					.newArrayListWithExpectedSize(2);
			for (DragonColor dc : DragonColor.values()) {
				final MKind mk = dc.toMKind(true);
				if (mk != null)
					individualBabyDragons.add(mk);
			}
			BABY_DRAGONS = MGGBuilder.or(individualBabyDragons);
		}

		final List<IMonstersGroupGenerator<MKind, IAnimate>> individualTotems = Lists
				.newArrayListWithExpectedSize(TotemKind.values().length);
		for (TotemKind tk : TotemKind.values())
			individualTotems.add(tk.toMKind());
		TOTEMS = MGGBuilder.or(individualTotems);

		final EnumSet<MKind> smallSpiders = EnumSet.noneOf(MKind.class);
		for (SpiderKind sk : SpiderKind.values()) {
			switch (sk) {
			case BLACK:
			case GREEN:
			case PINK:
			case WHITE:
				smallSpiders.add(sk.toMKind());
				continue;
			case EGG:
			case MOTHER:
				continue;
			}
			throw Exceptions.newUnmatchedISE(sk);
		}
		SMALL_SPIDERS = or(smallSpiders.toArray(new MKind[smallSpiders.size()]));
	}

}
