package com.hgames.gdx.closed.pool;

import java.util.ArrayList;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Pool;
import com.hgames.core.game.IGamePool;
import com.hgames.core.level.Level;
import com.hgames.gdx.closed.color.Vector2AndColor;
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
	private final Pool<Vector2AndColor> vector2AndColorPool = new Pool<Vector2AndColor>() {
		@Override
		protected Vector2AndColor newObject() {
			return new Vector2AndColor();
		}
	};
	private final Pool<Vector2> vector2Pool = new Pool<Vector2>() {
		@Override
		protected Vector2 newObject() {
			return new Vector2();
		}
	};

	@Override
	public void freeLevelIDList(ArrayList<I> o) {
		levelIDsPool.free(o);
	}

	@Override
	public void freeLevelList(ArrayList<Level<I, T>> o) {
		levelsPool.free(o);
	}

	public void freeVector2(Vector2 o) {
		o.x = 0f;
		o.y = 0f;
		vector2Pool.free(o);
	}

	public void freeVector2AndColor(Vector2AndColor o) {
		/* Vector2AndColor is Poolable hence the Pool will reset it */
		vector2AndColorPool.free(o);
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

	public Vector2 obtainVector2() {
		final Vector2 result = vector2Pool.obtain();
		assert result.x == 0f;
		assert result.y == 0f;
		return result;
	}

	public Vector2AndColor obtainVector2AndColor() {
		final Vector2AndColor result = vector2AndColorPool.obtain();
		assert result.x == 0f;
		assert result.y == 0f;
		assert result.getColor() == null;
		return result;
	}

}
