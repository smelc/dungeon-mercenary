package com.hgames.shared.attack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.eclipse.jdt.annotation.Nullable;

import com.hgames.shared.AIState;
import com.hgames.shared.Global;
import com.hgames.shared.IAnimation;
import com.hgames.shared.IRace.Intelligence;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.monster.MonsterAIState;

import squidpony.panel.IColoredString;
import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

/**
 * How to resolve an attack.
 * 
 * @author Clément Hurlin
 * 
 * @param <T>
 *            The type of colors
 */
public interface IAttackSolver<T> {

	public IAnimateElement getAttacker();

	/**
	 * Resolves the attack.
	 */
	public void solve();

	/**
	 * This method MUST be called after {@link #solve()}.
	 * 
	 * @return The amount of blood spattered by this attack.
	 */
	public List<Spatter> getBloodSpatter();

	/**
	 * This method MUST be called after {@link #solve()}.
	 * 
	 * @return The animations that must be done.
	 */
	public List<IAnimation> getAnimations();

	/**
	 * This method MUST be called after {@link #solve()}.
	 * 
	 * @return What to write on the info panel.
	 */
	public List<IColoredString<T>> getInfos();

	/**
	 * This method MUST be called after {@link #solve()}.
	 * 
	 * @return Elements killed during {@link #solve()}.
	 */
	public List<IAnimateElement> getKills();

	public boolean tellKill(IAnimateElement ae);

	/**
	 * @author Clément Hurlin
	 */
	public static abstract class Skeleton<T> implements IAttackSolver<T> {

		protected final Global global;

		protected final IAnimateElement attacker;

		/**
		 * Elements killed by the call to {@link #solve()}. Lazily allocated.
		 */
		private @Nullable List<IAnimateElement> killeds;

		/** Lazily allocated */
		private @Nullable List<IAnimation> animations;

		/** Lazily allocated */
		private @Nullable List<IColoredString<T>> infos;

		/** The amount of blood spatter that this attack causes */
		private @Nullable List<Spatter> bloodSpatter;

		protected final Set<IAnimateElement> doNotTellKill = new HashSet<IAnimateElement>();

		protected Skeleton(Global global, IAnimateElement attacker) {
			this.global = global;
			this.attacker = attacker;
		}

		@Override
		public IAnimateElement getAttacker() {
			return attacker;
		}

		@Override
		public List<IAnimation> getAnimations() {
			if (animations == null)
				return Collections.emptyList();
			else
				return Collections.unmodifiableList(animations);
		}

		@Override
		public List<IColoredString<T>> getInfos() {
			if (infos == null)
				return Collections.emptyList();
			else
				return Collections.unmodifiableList(infos);
		}

		@Override
		public List<IAnimateElement> getKills() {
			if (killeds == null)
				return Collections.emptyList();
			else
				return Collections.unmodifiableList(killeds);
		}

		public void doDamages(IAnimateElement attacker, IAnimateElement wounded, int damage,
				boolean spatter) {
			if (wounded.isDead())
				/* Nothing to do */
				return;
			final int before = wounded.getHealth();
			final int after = before - damage;
			wounded.setHealth(after);
			final Coord c = wounded.toCoord();
			if (spatter)
				contributeBloodSpatter(c, damage, Direction.toGoTo(attacker.toCoord(), c));
			if (wounded.isDead())
				addKill(wounded);
			else {
				final AIState aiState = wounded.getAIState();
				if (aiState instanceof MonsterAIState) {
					final MonsterAIState mas = (MonsterAIState) aiState;
					final boolean sleeping = mas.getState() == MonsterAIState.State.SLEEPING;
					if (sleeping) {
						/* Monster wakes up */
						addInfo(global.messages.wakesUp(wounded), null);
					}
					/*
					 * Hitting a guarding monster can make him non-guarding (if
					 * non SMART). In any case, it'll hunt the attacker.
					 */
					mas.setHunting(attacker,
							sleeping || wounded.getRace().getIntelligence() != Intelligence.SMART);
				}
			}
		}

		@Override
		public List<IAttackSolver.Spatter> getBloodSpatter() {
			if (bloodSpatter == null)
				return Collections.emptyList();
			else
				return Collections.unmodifiableList(bloodSpatter);
		}

		@Override
		public boolean tellKill(IAnimateElement ae) {
			return !doNotTellKill.contains(ae);
		}

		protected void addAnimation(IAnimation a) {
			if (animations == null)
				animations = new ArrayList<IAnimation>();
			animations.add(a);
		}

		protected void addInfo(IColoredString<T> info) {
			if (infos == null)
				infos = new ArrayList<IColoredString<T>>();
			infos.add(info);
		}

		protected void addInfo(String info, T c) {
			if (infos == null)
				infos = new ArrayList<IColoredString<T>>();
			infos.add(IColoredString.Impl.create(info, c));
		}

		protected void addKill(IAnimateElement ae) {
			if (killeds == null)
				killeds = new ArrayList<IAnimateElement>(1);
			killeds.add(ae);
		}

		/**
		 * Contributes to blood spatter.
		 * 
		 * @param damages
		 *            The damages done.
		 */
		protected void contributeBloodSpatter(Coord where, int damages, @Nullable Direction d) {
			addSpatter(new Spatter(where, damages < 7 ? 1 : (damages / 7), d));
		}

		private void addSpatter(Spatter spatter) {
			if (bloodSpatter == null)
				bloodSpatter = new ArrayList<Spatter>();
			bloodSpatter.add(spatter);
		}

	}

	/**
	 * @author Clément Hurlin
	 */
	public static class Spatter {

		public final Coord where;
		/** {@code null} means the direction must be chosen randomly */
		public final Direction d;
		public final int quantity;

		public Spatter(Coord where, int quantity, @Nullable Direction d) {
			this.where = where;
			this.quantity = quantity;
			this.d = d;
		}

	}
}
