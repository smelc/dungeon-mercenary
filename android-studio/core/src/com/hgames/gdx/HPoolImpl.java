package com.hgames.gdx;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.PriorityQueue;

import com.badlogic.gdx.utils.Pool;
import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils.CoordAndDistance;
import com.hgames.shared.pool.HPool;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class HPoolImpl implements HPool {

	private final Pool<CoordAndDistance> cadPool = new Pool<CoordAndDistance>() {
		@Override
		protected CoordAndDistance newObject() {
			if (Global.DEBUG)
				Global.infoLog(Tags.MEMORY, "Allocating a CoordAndDistance");
			return new CoordAndDistance(null, 0);
		}
	};

	private final Pool<ArrayList<Coord>> alcPool = new Pool<ArrayList<Coord>>() {
		@Override
		protected ArrayList<Coord> newObject() {
			if (Global.DEBUG)
				Global.infoLog(Tags.MEMORY, "Allocating an ArrayList<Coord>");
			return new ArrayList<Coord>();
		}
	};

	private final Pool<HashSet<Coord>> scPool = new Pool<HashSet<Coord>>() {
		@Override
		protected HashSet<Coord> newObject() {
			if (Global.DEBUG)
				Global.infoLog(Tags.MEMORY, "Allocating an HashSet<Coord>");
			return new HashSet<Coord>();
		}
	};

	private final Pool<PriorityQueue<CoordAndDistance>> pqcadPool = new Pool<PriorityQueue<CoordAndDistance>>() {
		@Override
		protected PriorityQueue<CoordAndDistance> newObject() {
			if (Global.DEBUG)
				Global.infoLog(Tags.MEMORY, "Allocating a PriorityQueue<CoordAndDistance>");
			return new PriorityQueue<CoordAndDistance>(1, CoordAndDistance.COMP);
		}
	};

	@Override
	public CoordAndDistance obtainCnD() {
		return cadPool.obtain();
	}

	@Override
	public ArrayList<Coord> obtainALC() {
		final ArrayList<Coord> result = alcPool.obtain();
		assert result.isEmpty();
		return result;
	}

	@Override
	public HashSet<Coord> obtainSC() {
		final HashSet<Coord> result = scPool.obtain();
		assert result.isEmpty();
		return result;
	}

	@Override
	public PriorityQueue<CoordAndDistance> obtainPQCAD() {
		final PriorityQueue<CoordAndDistance> result = pqcadPool.obtain();
		assert result.isEmpty();
		return result;
	}

	@Override
	public void freeCnD(CoordAndDistance o) {
		o.c = null;
		o.distance = 0;
		cadPool.free(o);
	}

	@Override
	public void freeALC(ArrayList<Coord> o) {
		o.clear();
		alcPool.free(o);
	}

	@Override
	public void freeSC(HashSet<Coord> o) {
		o.clear();
		scPool.free(o);
	}

	@Override
	public void freePQCAD(PriorityQueue<CoordAndDistance> o) {
		o.clear();
		pqcadPool.free(o);
	}

}
