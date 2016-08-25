package com.hgames.shared.gridelement;

import com.hgames.shared.InRightPartElement;
import com.hgames.shared.gridelement.IInanimateElement.ChestState;

/**
 * @author smelC
 */
public interface AltarOrChestOrForge extends InRightPartElement {

	public ACFKind getACFKind();

	public static enum ACFKind {
		/** The kind identifying {@link Altar}. */
		ALTAR,
		/** The kind identifying {@link ChestState}. */
		CHEST,
		/** The kind identifying {@link Forge}. */
		FORGE
	}

}
