package com.hgames.shared.messages;

import com.hgames.shared.attack.ISpell.BeamSpellKind;
import com.hgames.shared.gridelement.IAnimate;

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
