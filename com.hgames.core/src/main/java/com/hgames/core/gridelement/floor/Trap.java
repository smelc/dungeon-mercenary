package com.hgames.core.gridelement.floor;

import java.io.Serializable;

import com.hgames.core.color.IFGColorProvider;

public interface Trap extends IFGColorProvider, Serializable {

	public TrapKind getTrapKind();

	public boolean isKnown();

	public void setKnown();

	/** @return The ASCII character to draw */
	public char toDraw();

}
