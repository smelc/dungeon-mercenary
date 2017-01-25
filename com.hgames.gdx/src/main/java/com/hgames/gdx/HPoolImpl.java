package com.hgames.gdx;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.PriorityQueue;

import com.badlogic.gdx.utils.Pool;
import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils.CoordAndDistance;
import com.hgames.shared.attack.MonsterSpellTargetChooser;
import com.hgames.shared.color.IColor.MutableIColor;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.gridelement.IMapCell.Floor.FloorAttribute;
import com.hgames.shared.pool.HPool;
import com.hgames.shared.scheduling.MonsterTurnEvent.TargetAndDistance;
import com.hgames.shared.scheduling.Scheduler;
import com.hgames.shared.team.Team;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public class HPoolImpl implements HPool {

	private final Pool<CoordAndDistance> cadPool = new Pool<CoordAndDistance>() {
		@Override
		protected CoordAndDistance newObject() {
			if (Global.DEBUG)
				Global.infoLog(Tags.MEMORY, "Allocating a " + CoordAndDistance.class.getSimpleName());
			return new CoordAndDistance(null, 0);
		}
	};

	private final Pool<TargetAndDistance> tadPool = new Pool<TargetAndDistance>() {
		@Override
		protected TargetAndDistance newObject() {
			if (Global.DEBUG)
				Global.infoLog(Tags.MEMORY, "Allocating a " + TargetAndDistance.class.getSimpleName());
			return new TargetAndDistance(null, 0);
		}
	};

	private final ArrayListPool<Coord> alcPool = new ArrayListPool<Coord>(Coord.class);
	private final ArrayListPool<IAnimate> alaPool = new ArrayListPool<IAnimate>(IAnimate.class);
	private final HashSetPool<Coord> scPool = new HashSetPool<Coord>(Coord.class);
	private final HashSetPool<IAnimate> saePool = new HashSetPool<IAnimate>(IAnimate.class);
	private final EnumSetPool<FloorAttribute> sfaPool = new EnumSetPool<FloorAttribute>(FloorAttribute.class);
	private final EnumSetPool<Team> stPool = new EnumSetPool<Team>(Team.class);

	private final CollectionPool<PriorityQueue<CoordAndDistance>> pqcadPool = new CollectionPool<PriorityQueue<CoordAndDistance>>() {
		@Override
		protected PriorityQueue<CoordAndDistance> newObject() {
			if (Global.DEBUG)
				Global.infoLog(Tags.MEMORY, "Allocating a PriorityQueue<CoordAndDistance>");
			return new PriorityQueue<CoordAndDistance>(1, CoordAndDistance.COMP);
		}
	};

	private final Pool<Scheduler.Bucket> sbucketPool = new Pool<Scheduler.Bucket>() {
		@Override
		protected Scheduler.Bucket newObject() {
			if (Global.EXTRA_DEBUG)
				Global.infoLog(Tags.MEMORY, "Allocating a Scheduler.Bucket");
			return new Scheduler.Bucket();
		}
	};

	private final Pool<MonsterSpellTargetChooser> targetChooserPool = new Pool<MonsterSpellTargetChooser>() {
		@Override
		protected MonsterSpellTargetChooser newObject() {
			if (Global.DEBUG)
				Global.infoLog(Tags.MEMORY, "Allocating a TargetChooser");
			return new MonsterSpellTargetChooser();
		}
	};

	private final Pool<MutableIColor> mutableIColorPool = new Pool<MutableIColor>() {
		@Override
		protected MutableIColor newObject() {
			if (Global.DEBUG)
				Global.infoLog(Tags.MEMORY, "Allocating a MutableIColor");
			return MutableIColor.create();
		}
	};

	@Override
	public CoordAndDistance obtainCnD() {
		return cadPool.obtain();
	}

	@Override
	public TargetAndDistance obtainTnD() {
		return tadPool.obtain();
	}

	@Override
	public ArrayList<Coord> obtainALC() {
		final ArrayList<Coord> result = alcPool.obtain();
		assert result.isEmpty();
		return result;
	}

	@Override
	public ArrayList<IAnimate> obtainALA() {
		final ArrayList<IAnimate> result = alaPool.obtain();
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
	public HashSet<IAnimate> obtainSAE() {
		final HashSet<IAnimate> result = saePool.obtain();
		assert result.isEmpty();
		return result;
	}

	@Override
	public EnumSet<FloorAttribute> obtainSFA() {
		final EnumSet<FloorAttribute> result = sfaPool.obtain();
		assert result.isEmpty();
		return result;
	}

	@Override
	public EnumSet<Team> obtainST() {
		final EnumSet<Team> result = stPool.obtain();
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
	public Scheduler.Bucket obtainSchedulerBucket() {
		final Scheduler.Bucket result = sbucketPool.obtain();
		assert result.isEmpty();
		return result;
	}

	@Override
	public MonsterSpellTargetChooser obtainTargetChooser() {
		return targetChooserPool.obtain();
	}

	@Override
	public MutableIColor obtainMColor() {
		final MutableIColor result = mutableIColorPool.obtain();
		assert result.is(0, 0, 0, 0);
		return result;
	}

	@Override
	public void freeCnD(CoordAndDistance o) {
		o.c = null;
		o.distance = 0;
		cadPool.free(o);
	}

	@Override
	public void freeTnD(TargetAndDistance o) {
		o.target = null;
		o.distance = 0;
		tadPool.free(o);
	}

	@Override
	public void freeALC(ArrayList<Coord> o) {
		alcPool.free(o);
	}

	@Override
	public void freeALA(ArrayList<IAnimate> o) {
		alaPool.free(o);
	}

	@Override
	public void freeSC(HashSet<Coord> o) {
		scPool.free(o);
	}

	@Override
	public void freeSAE(HashSet<IAnimate> o) {
		saePool.free(o);
	}

	@Override
	public void freeSFA(EnumSet<FloorAttribute> o) {
		sfaPool.free(o);
	}

	@Override
	public void freeST(EnumSet<Team> o) {
		stPool.free(o);
	}

	@Override
	public void freePQCAD(PriorityQueue<CoordAndDistance> o) {
		pqcadPool.free(o);
	}

	@Override
	public void freeSchedulerBucket(Scheduler.Bucket o) {
		o.timestamp = -1;
		o.getEvents().clear();
		sbucketPool.free(o);
	}

	@Override
	public void freeTargetChooser(MonsterSpellTargetChooser o) {
		o.clear();
		targetChooserPool.free(o);
	}

	@Override
	public void freeMColor(MutableIColor c) {
		c.clear();
		mutableIColorPool.free(c);
	}

	/**
	 * @author smelC
	 * @param <T>
	 */
	private abstract class CollectionPool<T extends Collection<?>> extends Pool<T> {
		@Override
		public void free(T object) {
			object.clear();
			super.free(object);
		}
	}

	/**
	 * @author smelC
	 * @param <T>
	 */
	private class HashSetPool<T> extends CollectionPool<HashSet<T>> {

		private final Class<?> clazz;

		HashSetPool(Class<?> clazz) {
			this.clazz = clazz;
		}

		@Override
		protected HashSet<T> newObject() {
			if (Global.DEBUG)
				Global.infoLog(Tags.MEMORY, "Allocating a HashSet<" + clazz.getSimpleName() + ">");
			return new HashSet<T>();
		}

	}

	/**
	 * @author smelC
	 * @param <T>
	 */
	private class EnumSetPool<T extends Enum<T>> extends CollectionPool<EnumSet<T>> {

		private final Class<T> clazz;

		EnumSetPool(Class<T> clazz) {
			this.clazz = clazz;
		}

		@Override
		protected EnumSet<T> newObject() {
			if (Global.DEBUG)
				Global.infoLog(Tags.MEMORY, "Allocating a EnumSet<" + clazz.getSimpleName() + ">");
			return EnumSet.noneOf(clazz);
		}

	}

	/**
	 * @author smelC
	 * @param <T>
	 */
	private class ArrayListPool<T> extends CollectionPool<ArrayList<T>> {

		private final Class<?> clazz;

		ArrayListPool(Class<?> clazz) {
			this.clazz = clazz;
		}

		@Override
		protected ArrayList<T> newObject() {
			if (Global.DEBUG)
				Global.infoLog(Tags.MEMORY, "Allocating an ArrayList<" + clazz.getSimpleName() + ">");
			return new ArrayList<T>();
		}

	}

}
