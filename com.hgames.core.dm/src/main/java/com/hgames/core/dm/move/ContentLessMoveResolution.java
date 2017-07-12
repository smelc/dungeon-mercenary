package com.hgames.core.dm.move;

/**
 * @author smelC
 */
public class ContentLessMoveResolution implements IMoveResolution {

	private final IMoveResolution.Kind kind;

	public static final IMoveResolution DIVE_INTO_DEPTHS_QUESTION = new ContentLessMoveResolution(
			IMoveResolution.Kind.DIVE_INTO_DEPTHS_QUESTION);
	public static final IMoveResolution BUMP_CLOSED_DOOR = new ContentLessMoveResolution(
			IMoveResolution.Kind.BUMP_CLOSED_DOOR);

	/** Avoid using for the player */
	public static final IMoveResolution CANNOT_GO = new ContentLessMoveResolution(IMoveResolution.Kind.CANNOT_GO);

	private ContentLessMoveResolution(IMoveResolution.Kind kind) {
		this.kind = kind;
	}

	@Override
	public IMoveResolution.Kind getKind() {
		return kind;
	}

}
