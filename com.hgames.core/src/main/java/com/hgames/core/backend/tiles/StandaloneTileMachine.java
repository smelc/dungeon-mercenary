package com.hgames.core.backend.tiles;

/**
 * @author smelC
 */
// FIXME CH Pool me
public class StandaloneTileMachine extends TileMachine {

	private final TileStack stack;

	public StandaloneTileMachine() {
		this.stack = new TileStack.Impl();
		setCurrentStack(stack);
	}

	public void clear() {
		stack.clear();
	}

	public /* @Nullable */ Tile getLast() {
		return stack.getLast();
	}

	public TileStack getStack() {
		return stack;
	}

	public static StandaloneTileMachine create(Tile tile) {
		final StandaloneTileMachine result = new StandaloneTileMachine();
		result.push(tile);
		return result;
	}
}
