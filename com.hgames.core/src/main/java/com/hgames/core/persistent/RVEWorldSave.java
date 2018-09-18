package com.hgames.core.persistent;

import java.io.Serializable;
import java.util.EnumSet;
import java.util.Set;

import com.hgames.core.title.RVETitle.RVEDungeonKind;

/**
 * @author smelC
 */
public class RVEWorldSave implements Serializable {

	/** Dungeons that have been beaten */
	private /* @Nullable */ Set<RVEDungeonKind> vanquisheds;

	private static final long serialVersionUID = 1603096299893475788L;

	public RVEWorldSave() {
		/* Nothing done */
	}

	public void addVanquished(RVEDungeonKind kind) {
		if (vanquisheds == null)
			vanquisheds = EnumSet.noneOf(RVEDungeonKind.class);
		vanquisheds.add(kind);
	}

	public boolean isVanquished(RVEDungeonKind kind) {
		return vanquisheds != null && vanquisheds.contains(kind);
	}

	@Override
	public String toString() {
		return "vanquisheds: " + vanquisheds;
	}

}
