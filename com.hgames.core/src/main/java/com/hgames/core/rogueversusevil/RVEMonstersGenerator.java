package com.hgames.core.rogueversusevil;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.hgames.core.Global;
import com.hgames.core.generation.SkeletalMonstersGenerator;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.IItemGenerator;
import com.hgames.core.level.DungeonPrepper;
import com.hgames.core.monster.MKind;
import com.hgames.core.monster.Monsters;
import com.hgames.core.title.RVETitle.RVELevelIdentifier;
import com.hgames.lib.collection.list.Lists;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.lib.collection.set.Sets;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.generation.map.dungeon.DungeonGenerator;
import com.hgames.rhogue.generation.monsters.generator.IMonstersGenerator;
import com.hgames.rhogue.generation.monsters.generator.MonstersGenerator;
import com.hgames.rhogue.generation.monsters.group.IMonstersFactory;
import com.hgames.rhogue.generation.monsters.group.IMonstersGroupGenerator;
import com.hgames.rhogue.generation.monsters.group.MGGBuilder;
import com.hgames.rhogue.rng.ProbabilityTable;
import com.hgames.rhogue.zone.Zone;

import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
public class RVEMonstersGenerator extends SkeletalMonstersGenerator<RVELevelIdentifier> {

	private static final EnumSet<MKind> UNIQUES;

	static {
		UNIQUES = EnumSet.noneOf(MKind.class);
		UNIQUES.add(MKind.MASTER_OF_RATS);
	}

	private static final long serialVersionUID = -5680549991855270142L;

	@Override
	public IMonstersGenerator<MKind, IAnimate> getDepthSpecificGenerator(
			final IItemGenerator<RVELevelIdentifier> ig,
			final IRNG stable,
			final RVELevelIdentifier depth,
			boolean exotic) {
		switch (depth) {
		case KOBOLDS1: {
			final ProbabilityTable<IMonstersGroupGenerator<MKind, IAnimate>> table = ProbabilityTable.create();
			table.add(MKind.CHAOS_DANCER, 1);
			table.add(MKind.CHAOS_DOG, 1);
			table.add(MKind.KOBOLD, 8);
			table.add(MKind.RAT, 1);
			table.add(MKind.SKELETON, 1);
			return MonstersGenerator.create(null, MGGBuilder.or(table));
		}
		case KOBOLDS2: {
			final ProbabilityTable<IMonstersGroupGenerator<MKind, IAnimate>> table = ProbabilityTable.create();
			table.add(MKind.CHAOS_DANCER, 1);
			table.add(MKind.CHAOS_DOG, 1);
			table.add(MKind.KOBOLD, 8);
			table.add(MKind.KOBOLD_SPEARMAN, 2);
			table.add(MKind.RAT, 1);
			table.add(MKind.SKELETON, 1);
			return MonstersGenerator.create(null, MGGBuilder.or(table));
		}
		case KOBOLDS3: {
			final ProbabilityTable<IMonstersGroupGenerator<MKind, IAnimate>> table = ProbabilityTable.create();
			table.add(MKind.CHAOS_DANCER, 1);
			table.add(MKind.CHAOS_DOG, 1);
			table.add(MKind.GOBLIN, 1);
			table.add(MKind.KOBOLD, 6);
			table.add(MKind.KOBOLD_SPEARMAN, 2);
			table.add(MKind.KOBOLD_WINGED, 2);
			table.add(MKind.RAT, 1);
			table.add(MKind.SKELETON, 1);
			return MonstersGenerator.create(null, MGGBuilder.or(table));
		}
		case EVIL1:
		case EVIL2:
		case EVIL3:
		case EVIL4:
		case GOBLINS1:
		case GOBLINS2:
		case OGRES_N_TROLLS1:
		case OGRES_N_TROLLS2:
		case OGRES_N_TROLLS3:
		case ORCS1:
		case ORCS2:
			break;
		case RATS1: {
			final EnumMultiset<MKind> idents = EnumMultiset.noneOf(MKind.class);
			idents.multiAdd(MKind.RAT, 12);
			idents.add(MKind.SKELETON);
			final IMonstersGenerator<MKind, IAnimate> base = MGGBuilder.list(idents);
			return new Interceptor(base) {
				@Override
				protected void intercept(IAnimate animate) {
					if (animate.getMonsterKind() == MKind.SKELETON && ig != null)
						animate.setDrop(ig.getReward(stable, depth));
				}
			};
		}
		case UNDEAD_EASY1:{
			final ProbabilityTable<IMonstersGroupGenerator<MKind, IAnimate>> table = ProbabilityTable.create();
			table.add(MKind.BAT, 2);
			table.add(MKind.GHOUL, 1);
			table.add(MKind.RAT, 1);
			table.add(MKind.SKELETON, 6);
			table.add(MKind.SKELETON_ARCHER, 3);
			table.add(MKind.SKELETON_SOLDIER, 1);

			final IMonstersGenerator<MKind, IAnimate> base =
					MonstersGenerator.create(null, MGGBuilder.or(table));
			final EnumSet<MKind> skeletons = EnumSet.noneOf(MKind.class);
			for (MKind mkind : MKind.values()) {
				if (mkind.name().startsWith("SKELETON_"))
					skeletons.add(mkind);
			}
			final Interceptor grouper1 = new Grouper(base, skeletons) {
				@Override
				protected boolean group(Set<IAnimate> animates) {
					return animates.size() == 3 && stable.nextBoolean() ||
						   animates.size() > 3;
				}
			};
			final Interceptor grouper2 = new Grouper(grouper1, EnumSet.of(MKind.BAT));
			return grouper2;
		}
		case UNDEAD_EASY2:
		case UNDEAD_HARD1:
		case UNDEAD_HARD2:
		case UNDEAD_HARD3:
		case UNDEAD_HARD4:
		case UNDEAD_HARD5:
		case UNDEAD_HARD6:
		case UNDEAD_HARD7:
		case UNDEAD_HARD8:
			break;
		}
		Global.errLog(Tags.GAME, "No monsters generator for dungeon " + depth + "!");
		return MGGBuilder.list(EnumMultiset.noneOf(MKind.class));
	}

	@Override
	public Set<MKind> getUniques() {
		return UNIQUES;
	}

	@Override
	public void configure(List<IAnimate> monsters, RVELevelIdentifier depth, DungeonGenerator dgen) {
		/* Nothing done for now */

	}

	@Override
	public Map<IAnimate, Zone> configure(IRNG stable, ArrayList<IAnimate> monsters, RVELevelIdentifier depth,
			DungeonGenerator dgen, DungeonPrepper prepper) {
		/* Nothing done for now */
		return null;
	}

	protected static abstract class Interceptor implements IMonstersGenerator<MKind, IAnimate> {

		private final IMonstersGenerator<MKind, IAnimate> delegate;

		protected Interceptor(IMonstersGenerator<MKind, IAnimate> delegate) {
			this.delegate = delegate;
		}

		@Override
		public void generate(IMonstersFactory<MKind, IAnimate> factory, IRNG rng, Collection<IAnimate> acc, int size) {
			final List<IAnimate> buf = Lists.newArrayList();
			delegate.generate(factory, rng, buf, size);
			intercept(buf);
			acc.addAll(buf);
		}

		@Override
		public void addMay(Collection<MKind> acc) {
			delegate.addMay(acc);
		}

		@Override
		public boolean may(MKind u) {
			return delegate.may(u);
		}

		protected void finish() { /* Nothing done by default */ }

		protected void intercept(List<IAnimate> buf) {
			final int sz = buf.size();
			for (int i = 0; i < sz; i++) intercept(buf.get(i));
			finish();
		}

		protected abstract void intercept(IAnimate animate);
		
	}

	/**
	 * An interceptor that puts monsters in group
	 * 
	 * @author smelC
	 */
	private static class Grouper extends Interceptor {

		private final EnumSet<MKind> group;

		private final Set<IAnimate> growing = Sets.newHashSet();

		protected Grouper(IMonstersGenerator<MKind, IAnimate> delegate,
				EnumSet<MKind> group) {
			super(delegate);
			this.group = group;
		}

		/* Subclasses may override */
		protected boolean group(Set<IAnimate> animates) {
			return animates.size() >= 3;
		}

		@Override
		protected final void intercept(IAnimate animate) {
			if (!group.contains(animate.getMonsterKind())) return;
			growing.add(animate);
			if (group(growing)) {
				Monsters.groupify(growing);
				growing.clear();
			}
		}
		
		/* Not checking #group(Set) intentionally */
		@Override protected final void finish() { Monsters.groupify(growing); }

		
	}
}
