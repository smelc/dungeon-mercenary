package com.hgames.shared.move;

import org.eclipse.jdt.annotation.Nullable;

import com.hgames.shared.ItemOrTrap;

/**
 * @author Clément Hurlin
 */
public class CanGoMoveResolution implements IMoveResolution {

	/** The item at the destination (if any) */
	public final @Nullable ItemOrTrap iot;

	/**
	 * @param iot
	 */
	public CanGoMoveResolution(@Nullable ItemOrTrap iot) {
		this.iot = iot;
	}

	@Override
	public final Kind getKind() {
		return Kind.CAN_GO;
	}

}
