package com.hgames.core.backend.tiles;

import com.hgames.core.title.HTitle;

/**
 * @author smelC
 */
public final class StandaloneTileMachine extends TileMachine {

	private final TileStack stack;

	public StandaloneTileMachine(HTitle<?> title) {
		super(title);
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

	public StandaloneTileMachine copyWith(Tile tile) {
		final StandaloneTileMachine result = new StandaloneTileMachine(title);
		result.rotation = this.rotation;
		result.push(tile, false);
		return result;
	}

	public static StandaloneTileMachine create(HTitle<?> title, Tile tile) {
		final StandaloneTileMachine result = new StandaloneTileMachine(title);
		result.push(tile, false);
		return result;
	}

	public static StandaloneTileMachine forVampirised(HTitle<?> title, boolean affected) {
		final StandaloneTileMachine result = new StandaloneTileMachine(title);
		result.push(Tile.SKILL_BLOOD, false);
		if (!affected)
			result.push(Tile.SKILL_X_RED, false);
		return result;
	}

	public static StandaloneTileMachine forVampiriser(HTitle<?> title) {
		return create(title, Tile.SKILL_BLOOD_RED);
	}
}
