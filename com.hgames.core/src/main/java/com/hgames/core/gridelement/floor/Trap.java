package com.hgames.core.gridelement.floor;

import java.io.Serializable;

import com.hgames.core.attack.attacker.IAttacker;
import com.hgames.core.color.IFGColorProvider;

public interface Trap extends IAttacker, IFGColorProvider, Serializable {

	public TrapKind getTrapKind();

	public boolean isKnown();

	public void setKnown(boolean value);

	/** @return The ASCII character to draw */
	public char toDraw();

}
