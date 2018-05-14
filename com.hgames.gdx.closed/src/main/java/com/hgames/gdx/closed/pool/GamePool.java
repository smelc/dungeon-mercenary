package com.hgames.gdx.closed.pool;

import java.util.ArrayList;

import com.hgames.core.game.IGamePool;
import com.hgames.core.level.Level;
import com.hgames.rhogue.level.ILevelIdentifier;

/**
 * @author smelC
 *
 * @param <I>
 * @param <T>
 *            The type of colors
 */
public class GamePool<I extends ILevelIdentifier, T> implements IGamePool<I, T> {

	private ArrayListPool<I> levelIDsPool = null;
	private ArrayListPool<Level<I, T>> levelsPool = null;

	@Override
	public void freeLevelIDList(ArrayList<I> o) {
		levelIDsPool.free(o);
	}

	@Override
	public void freeLevelList(ArrayList<Level<I, T>> o) {
		levelsPool.free(o);
	}

	@Override
	public ArrayList<I> obtainLevelIDList() {
		if (levelIDsPool == null)
			levelIDsPool = new ArrayListPool<I>(null);
		final ArrayList<I> result = levelIDsPool.obtain();
		assert result.isEmpty();
		return result;
	}

	@Override
	public ArrayList<Level<I, T>> obtainLevelList() {
		if (levelsPool == null)
			levelsPool = new ArrayListPool<>(null);
		final ArrayList<Level<I, T>> result = levelsPool.obtain();
		assert result.isEmpty();
		return result;
	}

}
