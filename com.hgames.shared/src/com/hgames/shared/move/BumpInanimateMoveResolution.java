package com.hgames.shared.move;

import org.eclipse.jdt.annotation.Nullable;

import com.hgames.shared.gridelement.IStackedGridElements;

/**
 * @author Clément Hurlin
 */
public class BumpInanimateMoveResolution implements IMoveResolution {

	/** The wall bumped into, if any. Can be {@code null}. */
	public final IStackedGridElements.Wall w;

	/** The {@link String} to display to the user. */
	public final @Nullable String message;

	/**
	 * @param w
	 *            The wall bumped into, if any. Otherwise {@code null}.
	 * @param toShow
	 *            The {@link String} to display to the user.
	 */
	public BumpInanimateMoveResolution(IStackedGridElements.Wall w, @Nullable String toShow) {
		this.w = w;
		this.message = toShow;
	}

	@Override
	public final Kind getKind() {
		return Kind.BUMP_INANIMATE;
	}

}
