package com.hgames.gdx.panel.itempanel;

import java.util.HashSet;
import java.util.Set;

import com.hgames.shared.Game;
import com.hgames.shared.GameExtras.ShortcutSuggestionKind;
import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.attack.ISpell;
import com.hgames.shared.attack.ISpell.BeamSpellKind;
import com.hgames.shared.attack.ISpellSolver;
import com.hgames.shared.attack.SpellPreview;
import com.hgames.shared.attack.SpellSolver;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.gridelement.IMapCell;
import com.hgames.shared.item.ThrowableItemSolver;
import com.hgames.shared.messages.IMessages;
import com.hgames.shared.technique.IAOE;
import com.hgames.shared.technique.IAOE.CoordNDouble;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 * @param <U>
 *            The type of colors
 */
public final class SpellCastingSolver<U> extends ThrowableItemSolver<U, ISpell> {

	/**
	 * @param game
	 * @param ae
	 * @param item
	 * @param shouldSuggestPanelShortcut
	 *            Whether the shortcut toggling the throw/quaff panel may be
	 *            suggested (i.e. give true if this panel is NOT used).
	 */
	public SpellCastingSolver(Game<U> game, IAnimate ae, ISpell item, boolean shouldSuggestPanelShortcut) {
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
			game.extras.maybeSuggestPossibleUseOfShortcut(ShortcutSuggestionKind.CAST);
		final ISpellSolver<U> solver = new SpellSolver<U>(game, ae, where, item, beam);
		solver.solve();
		game.resolve(solver, true);
	}

	@Override
	public final boolean mayAffect(IMapCell mc) {
		return SpellPreview.mayAffect(item, ae, mc);
	}

	@Override
	public final void solve() {
		assert false;
		Global.errLog(Tags.GAME, getClass().getSimpleName() + "::solve should not be called");
	}

	@Override
	public final boolean throwOrBeamIsOnlyStoppedByWalls() {
		final BeamSpellKind bsk = item.getSpellKind().toBeamSpellKind();
		/*
		 * If not a beam spell, it is stopped by usual things (animates,
		 * barrels)
		 */
		return bsk == null ? false : bsk.isBeamUnstoppable();
	}

	@Override
	public final /* @Nullable */ Direction[] getAffectedDirections() {
		return null;
	}

	@Override
	public Set<Coord> getAffectedArea(Coord impactPoint) {
		switch (item.getSpellKind()) {
		case DRAGON_BREATH: {
			final IAOE.BreathAOE aoe = new IAOE.BreathAOE(ae.toCoord(), impactPoint);
			final Set<CoordNDouble> area = aoe.effect();
			final Set<Coord> result = new HashSet<Coord>(area.size());
			for (CoordNDouble cnd : area)
				result.add(cnd.c);
			return result;
		}
		case BLOOD_LUST:
		case DRAGON_SLAYING:
		case FIREBOLT:
		case FORCE:
		case HEALTH:
		case LIGHTNING:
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
	public int getThrowDistance() {
		switch (item.getSpellKind()) {
		case DRAGON_BREATH:
			return item.getCastDistance(ae);
		case BLOOD_LUST:
		case DRAGON_SLAYING:
		case FIREBOLT:
		case FORCE:
		case HEALTH:
		case LIGHTNING:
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
			return ae.getRace().getThrowDistance();
		}
		throw Utils.newUnmatchedISE(item.getSpellKind());
	}

	@Override
	public final ThrowableOrSpellTarget getTargetKind() {
		return item.getSpellKind().getTargetKind();
	}

	@Override
	public String getCancelMessage(IMessages msgs) {
		return msgs.cancelCast(item.getSpellKind());
	}

	@Override
	public boolean requiresConfirmationWhenCastOrThrownAtItself() {
		switch (item.getSpellKind()) {
		case DRAGON_BREATH:
		case FIREBOLT:
		case DRAGON_SLAYING:
		case LIGHTNING:
		case ORC_N_GOBS_N_TROLLS_SLAYING:
		case PARALYSIS:
		case POISON:
		case QUIETUS:
		case UNDEAD_SLAYING:
		case VAMPIRISM:
			return true;
		case FORCE:
		case BLOOD_LUST:
		case HEALTH:
		case PROTECTION:
		case RAISE_SKELETON:
		case SLOWNESS:
		case TELEPORTATION:
			return false;
		}
		throw Utils.newUnmatchedISE(item.getSpellKind());
	}
}
