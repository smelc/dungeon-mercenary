package com.hgames.gdx.closed.panel.itempanel;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import com.hgames.core.Global;
import com.hgames.core.PathChoosingSolver;
import com.hgames.core.Utils;
import com.hgames.core.animations.AOEs;
import com.hgames.core.animations.CoordNDouble;
import com.hgames.core.attack.ISpellSolver;
import com.hgames.core.attack.SpellPreview;
import com.hgames.core.attack.SpellSolver;
import com.hgames.core.game.Game;
import com.hgames.core.game.GameExtras.ShortcutSuggestionKind;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell;
import com.hgames.core.item.ThrowableItemSolver;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.spell.Spell.SpellKind;
import com.hgames.core.level.Level;
import com.hgames.core.messages.IMessages;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 * @param <U>
 *            The type of colors
 */
public final class SpellCastingSolver<I extends ILevelIdentifier, U> extends ThrowableItemSolver<I, U, Spell> {

	/**
	 * @param game
	 * @param ae
	 * @param item
	 * @param shouldSuggestPanelShortcut
	 *            Whether the shortcut toggling the throw/quaff panel may be
	 *            suggested (i.e. give true if this panel is NOT used).
	 */
	public SpellCastingSolver(Game<I, U> game, IAnimate ae, Spell item, boolean shouldSuggestPanelShortcut) {
		super(game, ae, item, shouldSuggestPanelShortcut);
	}

	/**
	 * {@inheritDoc}
	 * 
	 * The player can change level in this call!
	 */
	@Override
	public final void doThrow(Coord[] beam, Coord where) {
		if (shouldSuggestPanelShortcut)
			game.getExtras().maybeSuggestPossibleUseOfShortcut(ShortcutSuggestionKind.CAST, item);
		final ISpellSolver<U> solver = new SpellSolver<I, U>(game, ae, where, item, beam);
		solver.solve();
		if (solver.wasCast())
			setConsumeTurn();
		game.resolve(solver, true);
	}

	@Override
	public final boolean mayAffect(IMapCell mc, Coord c) {
		return SpellPreview.mayAffect(item, ae, mc);
	}

	@Override
	public final void solve() {
		assert false;
		Global.errLog(Tags.GAME, getClass().getSimpleName() + "::solve should not be called");
	}

	@Override
	public final boolean rayIsOnlyStoppedByWalls() {
		final SpellKind sk = item.getSpellKind();
		return sk.isRayUnstoppable();
	}

	@Override
	public final /* @Nullable */ Direction[] getAffectedDirections() {
		return null;
	}

	@Override
	public Set<Coord> getAffectedArea(Coord impactPoint) {
		if (item.isBlank()) {
			Global.errLog(Tags.GAME, "A blank spell should not be cast");
			return Collections.emptySet();
		}

		switch (item.getSpellKind()) {
		case DRAGON_BREATH: {
			final Set<CoordNDouble> area = AOEs.breath(ae.toCoord(), impactPoint);
			final Set<Coord> result = new HashSet<Coord>(area.size());
			final Level<?, ?> level = ae.getLevel();
			for (CoordNDouble cnd : area) {
				if (level != null) {
					final IMapCell mc = level.getMapCellAt(cnd.c);
					if (mc == null)
						continue;
					switch (mc.getMapCellKind()) {
					case WALL:
						continue;
					case CHASM:
					case FLOOR:
						break;
					}
				} else
					assert false;
				result.add(cnd.c);
			}
			return result;
		}
		case BLOOD_LUST:
		case CRUMBLE_WALL:
		case DRAGON_SLAYING:
		case FINGER_OF_DEATH:
		case FIREBOLT:
		case FORCE:
		case HEALTH:
		case DARK_INVOCATION:
		case LAY_EGG:
		case LIGHTNING:
		case MAGIC_DRAIN:
		case ORC_N_GOBS_N_TROLLS_SLAYING:
		case PARALYSIS:
		case POISON:
		case PROTECTION:
		case QUIETUS:
		case RAISE_SKELETON:
		case SLOWNESS:
		case TELEPORTATION:
		case UNDEAD_SLAYING:
		case VAMPIRISM:
			return null;
		}
		throw Utils.newUnmatchedISE(item.getSpellKind());
	}

	@Override
	public int getMaxDistance() {
		if (item.isBlank()) {
			Global.errLog(Tags.GAME, "A blank spell should not be cast");
			return 0;
		}

		switch (item.getSpellKind()) {
		case DRAGON_BREATH:
		case FINGER_OF_DEATH:
		case LAY_EGG:
			return item.getCastDistance(ae);
		case BLOOD_LUST:
		case CRUMBLE_WALL:
		case DRAGON_SLAYING:
		case FIREBOLT:
		case FORCE:
		case HEALTH:
		case DARK_INVOCATION:
		case LIGHTNING:
		case MAGIC_DRAIN:
		case ORC_N_GOBS_N_TROLLS_SLAYING:
		case PARALYSIS:
		case POISON:
		case PROTECTION:
		case QUIETUS:
		case RAISE_SKELETON:
		case SLOWNESS:
		case TELEPORTATION:
		case UNDEAD_SLAYING:
		case VAMPIRISM:
			return ae.getThrowCastDistance();
		}
		throw Utils.newUnmatchedISE(item.getSpellKind());
	}

	@Override
	public final PathChoosingSolver.ThrowableOrSpellTarget getTargetKind() {
		return item.getSpellKind().getTargetKind();
	}

	@Override
	public String getCancelMessage(IMessages msgs) {
		return msgs.cancelCast(item.getSpellKind());
	}

	@Override
	public boolean requiresConfirmationWhenAppliedAt(IAnimate animate) {
		switch (item.getSpellKind()) {
		case DRAGON_BREATH:
		case FINGER_OF_DEATH:
		case FIREBOLT:
		case DRAGON_SLAYING:
		case LIGHTNING:
		case MAGIC_DRAIN:
		case ORC_N_GOBS_N_TROLLS_SLAYING:
		case PARALYSIS:
		case POISON:
		case QUIETUS:
		case SLOWNESS:
		case UNDEAD_SLAYING:
			/* Because it is negative */
			return animate.getTeam().allies(ae.getTeam(), true);
		case HEALTH:
		case PROTECTION:
			/* Because it is positive */
			return animate.getTeam().adversaries(ae.getTeam());
		case BLOOD_LUST:
		case CRUMBLE_WALL:
		case FORCE:
		case DARK_INVOCATION:
		case LAY_EGG:
		case RAISE_SKELETON:
		case TELEPORTATION:
		case VAMPIRISM:
			/* Because it is ambiguous */
			return false;
		}
		throw Utils.newUnmatchedISE(item.getSpellKind());
	}

	@Override
	public PathChoosingSolverKind getPathChoosingSolverKind() {
		return PathChoosingSolverKind.SPELL_CASTING;
	}

}
