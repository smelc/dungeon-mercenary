package com.hgames.core.game;

import java.util.List;

import com.hgames.core.SkeletalSolver;
import com.hgames.core.animations.IAnimation;
import com.hgames.core.attack.FireboltOrSlayingOrBreathAnimateHitSpellSolver;
import com.hgames.core.attack.attacker.IAttacker;
import com.hgames.core.backend.tiles.StandaloneTileMachine;
import com.hgames.core.effect.EffectKind;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.gridelement.IMapCellAffector;
import com.hgames.core.gridelement.UnsafeMapCell;
import com.hgames.core.gridelement.floor.Trap;
import com.hgames.core.gridelement.floor.TrapKind;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.spell.Spell.ProjectileSpellKind;
import com.hgames.core.item.spell.Spell.SpellKind;
import com.hgames.core.item.spell.SpellImpl;
import com.hgames.core.level.Level;
import com.hgames.core.title.HTitle;
import com.hgames.lib.Exceptions;
import com.hgames.lib.collection.list.Lists;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.game.IMessageService;
import com.hgames.rhogue.level.ILevelIdentifier;
import com.hgames.rhogue.zone.ListZone;
import com.hgames.rhogue.zone.NineOrTenCellsZone;
import com.hgames.rhogue.zone.SingleCellZone;
import com.hgames.rhogue.zone.Zone;

import squidpony.squidmath.Coord;

/**
 * Solver for traps
 */
public final class TrapSolver<I extends ILevelIdentifier, T> extends SkeletalSolver<I, T> {

	private final IAnimate animate;
	private final Trap trap;
	private final Coord where;

	private static final int TRAP_LEVEL = 4;

	/**
	 * @param game
	 * @param animate
	 * 			The animate triggering {@code trap}
	 * @param trap
	 * 			The trap being triggered
	 * @param where
	 * 			Where {@code trap} is
	 */
	public TrapSolver(Game<I, T> game, IAnimate animate, Trap trap, Coord where) {
		super(game, false);
		this.animate = animate;
		this.trap = trap;
		this.where = where;
	}

	public void solve() {
		if (!animate.hasLevel()) return;

		final List<IAnimation> squares = Lists.newArrayListWithExpectedSize(3);
		Zone prev = null;
		for (int i = 0; i < 3; i++) {
			final Zone zone;
			if (i == 0)
				zone = new SingleCellZone(where);
			else if (i == 1)
				zone = new NineOrTenCellsZone(where, false);
			else if (i == 2) {
				final List<Coord> all = prev.extend().getAll(true);
				all.removeAll(prev.getAll(false));
				all.remove(where);
				zone = new ListZone(all);
			}
			else { assert false; break; }
			assert prev == null || !prev.intersectsWith(zone);
			assert prev == null || zone.size() > prev.size();
			prev = zone;

			final IAnimation anim = toAnimation(zone);
			squares.add(anim);
		}
		game.getAnimationsPerformer().enqueueAnimation(IAnimation.Sequence.create(squares));
	}

	private IAnimation toAnimation(Zone zone) {
		final Level<?, ?> level = animate.getLevel();
		assert level != null;
		final float duration = -1f;
		final HTitle<?> title = game.getTitle();
		final TrapKind trapKind = trap.getTrapKind();
		final IColor color = trapKind.getIColor();
		final Boolean filterWalls = Boolean.TRUE;
		final boolean asciiOrPixels = game.isBackendAsciiOrPixels();

		Spell spell = null;

		switch (trapKind) {
		case FIREBALL: spell = new SpellImpl(TRAP_LEVEL, SpellKind.FIREBOLT, false); break;
		case PARALYSIS: case POISON: break;
		}
		
		final MapCellAffector affector = new MapCellAffector(level, spell);

		final List<IAnimation> tints = Lists.newArrayListWithExpectedSize(zone.size());
		for (Coord coord : zone) {
			final StandaloneTileMachine machine = asciiOrPixels ? null
					: StandaloneTileMachine.create(title, trapKind.getTile());
			final IAnimation.Tint tint = new IAnimation.Tint(level, duration, coord, color, machine, filterWalls);
			tint.affector = affector;
			tints.add(tint);
		}
		return IAnimation.Parallel.create(tints);
	}

	private /*non-static*/ class MapCellAffector implements IMapCellAffector {

		protected final Level<?, ?> level;
		protected final /*@Nullable*/ Spell spell;

		protected MapCellAffector(Level<?, ?> level, Spell spell) {
			this.level = level;
			this.spell = spell;
		}

		@Override
		public void affect(Coord c, IMapCell mc, boolean dry) {
			if (mc == null) return;
			assert !dry;
			final TrapKind trapKind = trap.getTrapKind();
			final IAnimate walker = UnsafeMapCell.getWalker(mc);
			final boolean writeAsap = true;
			switch (trapKind) {
			case FIREBALL:
				if (walker == null)
					return;
				new FireboltOrSlayingOrBreathAnimateHitSpellSolver<I, T, IAttacker>(game, trap, spell, walker, null,
						ProjectileSpellKind.FIREBOLT).solve();
				return;
			case PARALYSIS:
				if (walker == null || walker.isImmuneTo(RunicKind.PARALYSIS, true))
					return;
				/* Do it */
				walker.getAttributes().addTemporaryEffect(EffectKind.PARALYSIS, TRAP_LEVEL);
				if (level.getFovService().visibleByPlayersFOV(c)) {
					/* Tell the player */
					final IMessageService ms = game.getMessageService();
					ms.write(game.getMessages().theFooIsParalysed(walker));
				}
				return;
			case POISON:
				poison(TRAP_LEVEL, walker, 100, null, trap, true, writeAsap);
				return;
			}
			throw Exceptions.newUnmatchedISE(trapKind);
		}

		@Override
		public boolean requiresRealtime() {
			assert false;
			return true;
		}
		
	}

}
