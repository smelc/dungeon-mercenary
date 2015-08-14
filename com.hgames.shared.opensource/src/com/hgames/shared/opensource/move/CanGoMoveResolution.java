package com.hgames.shared.opensource.move;

import org.eclipse.jdt.annotation.Nullable;

/**
 * @author Clément Hurlin
 */
public class CanGoMoveResolution implements IMoveResolution {

	/**
	 * The {@link String} to display to the user.
	 */
	protected final @Nullable String toShow;

	/**
	 * @param toShow
	 */
	public CanGoMoveResolution(@Nullable String toShow) {
		this.toShow = toShow;
	}

	@Override
	public final Kind getKind() {
		return Kind.CAN_GO;
	}

}
