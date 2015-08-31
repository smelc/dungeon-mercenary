package com.hgames.shared.move;

import org.eclipse.jdt.annotation.Nullable;

/**
 * @author Clément Hurlin
 */
public class BumpInanimateMoveResolution implements IMoveResolution {

	/**
	 * The {@link String} to display to the user.
	 */
	protected final @Nullable String toShow;

	/**
	 * @param toShow
	 *            The {@link String} to display to the user.
	 */
	public BumpInanimateMoveResolution(@Nullable String toShow) {
		this.toShow = toShow;
	}

	/**
	 * @return The message to show, if any.
	 */
	public @Nullable String getMessage() {
		return toShow;
	}

	@Override
	public final Kind getKind() {
		return Kind.BUMP_INANIMATE;
	}

}
