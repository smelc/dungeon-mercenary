package com.hgames.core.messages;

import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.spell.Spell.BeamSpellKind;

/**
 * Helper skeletal implementation of {@link IMessages}.
 * 
 * @author smelC
 */
public abstract class MessagesSkeleton implements IMessages {

	@Override
	public final String theFooIsAffectedOrNotByTheBeamFiredBy(IAnimate hit, BeamSpellKind bsk,
			IAnimate caster, boolean affected) {
		if (affected)
			return theFooIsAffectedByTheBeamFiredBy(hit, bsk, caster);
		else
			return theFooIsUnaffectedByTheBeamFiredBy(hit, bsk, caster);
	}

}
