package com.hgames.gdx.closed;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.PriorityQueue;

import com.badlogic.gdx.utils.Pool;
import com.hgames.core.Global;
import com.hgames.core.InRightPartElement;
import com.hgames.core.Utils.CoordAndDistance;
import com.hgames.core.attack.MonsterSpellTargetChooser;
import com.hgames.core.backend.tiles.StandaloneTileMachine;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.IMapCell.Floor.FloorAttribute;
import com.hgames.core.item.Item;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.lighting.HLightSource;
import com.hgames.core.pool.HPool;
import com.hgames.core.scheduling.Scheduler;
import com.hgames.core.team.Team;
import com.hgames.gdx.closed.pool.ArrayListPool;
import com.hgames.gdx.closed.pool.CollectionPool;
import com.hgames.lib.choice.DoublePriorityCell;
import com.hgames.lib.choice.PriorityCell;
import com.hgames.rhogue.Tags;
import com.hgames.rhogue.zone.Zone;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
// FIXME Rename into 'Pool'
public class HPoolImpl implements HPool {

	private final ArrayListPool<IAnimate> alaPool = new ArrayListPool<IAnimate>(IAnimate.class);
	private final ArrayListPool<Coord> alcPool = new ArrayListPool<Coord>(Coord.class);
	private ArrayListPool<Item> aliPool = new ArrayListPool<Item>(Item.class);
	private final ArrayListPool<HLightSource> allsPool = new ArrayListPool<HLightSource>(HLightSource.class);
	private final ArrayListPool<InRightPartElement> alRpePool = new ArrayListPool<InRightPartElement>(IAnimate.class);
	private ArrayListPool<Spell> alspPool;
	private ArrayListPool<Weapon> alwpPool;
	private final ArrayListPool<Zone> alzPool = new ArrayListPool<Zone>(Zone.class);
	private final Pool<CoordAndDistance> cadPool = new Pool<CoordAndDistance>() {
		@Override
		protected CoordAndDistance newObject() {
			if (Global.DEBUG)
				Global.infoLog(Tags.MEMORY, "Allocating a " + CoordAndDistance.class.getSimpleName());
			return new CoordAndDistance(null, 0);
		}
	};
	private final DoublePriorityCellPool<IAnimate> dpcaPool = new DoublePriorityCellPool<IAnimate>();
	private final DoublePriorityCellPool<Coord> dpccPool = new DoublePriorityCellPool<Coord>();
	private final EnumSetPool<Direction> esdPool = new EnumSetPool<Direction>(Direction.class);
	private final LinkedHashSetPool<Coord> lscPool = new LinkedHashSetPool<Coord>(Coord.class);
	private final PriorityCellPool<Coord> pccPool = new PriorityCellPool<Coord>();
	private final CollectionPool<PriorityQueue<CoordAndDistance>> pqcadPool = new CollectionPool<PriorityQueue<CoordAndDistance>>() {
		@Override
		protected PriorityQueue<CoordAndDistance> newObject() {
			if (Global.DEBUG)
				Global.infoLog(Tags.MEMORY, "Allocating a PriorityQueue<CoordAndDistance>");
			return new PriorityQueue<CoordAndDistance>(1, CoordAndDistance.COMP);
		}
	};
	private final HashSetPool<IAnimate> saePool = new HashSetPool<IAnimate>(IAnimate.class);
	private final Pool<Scheduler.Bucket> sbucketPool = new Pool<Scheduler.Bucket>() {
		@Override
		protected Scheduler.Bucket newObject() {
			if (Global.EXTRA_DEBUG)
				Global.infoLog(Tags.MEMORY, "Allocating a Scheduler.Bucket");
			return new Scheduler.Bucket();
		}
	};
	private final HashSetPool<Coord> scPool = new HashSetPool<Coord>(Coord.class);
	private final EnumSetPool<FloorAttribute> sfaPool = new EnumSetPool<FloorAttribute>(FloorAttribute.class);

	private final Pool<StandaloneTileMachine> stmPool = new Pool<StandaloneTileMachine>() {
		@Override
		protected StandaloneTileMachine newObject() {
			if (Global.DEBUG)
				Global.infoLog(Tags.MEMORY, "Allocating a " + StandaloneTileMachine.class.getSimpleName());
			final StandaloneTileMachine result = new StandaloneTileMachine();
			assert result.getStack().isEmpty();
			return result;
		}
	};

	private final EnumSetPool<Team> stPool = new EnumSetPool<Team>(Team.class);

	private final Pool<MonsterSpellTargetChooser> targetChooserPool = new Pool<MonsterSpellTargetChooser>() {
		@Override
		protected MonsterSpellTargetChooser newObject() {
			if (Global.DEBUG)
				Global.infoLog(Tags.MEMORY, "Allocating a TargetChooser");
			return new MonsterSpellTargetChooser();
		}
	};

	@Override
	public void freeALA(ArrayList<IAnimate> o) {
		alaPool.free(o);
	}

	@Override
	public void freeALC(ArrayList<Coord> o) {
		alcPool.free(o);
	}

	@Override
	public void freeALI(ArrayList<Item> o) {
		if (aliPool == null) {
			assert false;
			return;
		}
		aliPool.free(o);
	}

	@Override
	public void freeALLS(ArrayList<HLightSource> o) {
		allsPool.free(o);
	}

	@Override
	public void freeALRPE(ArrayList<InRightPartElement> o) {
		alRpePool.free(o);
	}

	@Override
	public void freeALSP(ArrayList<Spell> o) {
		if (alspPool == null) {
			assert false;
			return;
		}
		alspPool.free(o);
	}

	@Override
	public void freeALWP(ArrayList<Weapon> o) {
		if (alwpPool == null) {
			assert false;
			return;
		}
		alwpPool.free(o);
	}

	@Override
	public void freeALZ(ArrayList<Zone> o) {
		alzPool.free(o);
	}

	@Override
	public void freeCnD(CoordAndDistance o) {
		o.c = null;
		o.distance = 0;
		cadPool.free(o);
	}

	@Override
	public void freeDPCA(DoublePriorityCell<IAnimate> o) {
		dpcaPool.free(o);
	}

	@Override
	public void freeDPCC(DoublePriorityCell<Coord> o) {
		dpccPool.free(o);
	}

	@Override
	public void freeESD(EnumSet<Direction> o) {
		esdPool.free(o);
	}

	@Override
	public void freeLSC(LinkedHashSet<Coord> o) {
		lscPool.free(o);
	}

	@Override
	public void freePCC(PriorityCell<Coord> o) {
		pccPool.free(o);
	}

	@Override
	public void freePQCAD(PriorityQueue<CoordAndDistance> o) {
		pqcadPool.free(o);
	}

	@Override
	public void freeSAE(HashSet<IAnimate> o) {
		saePool.free(o);
	}

	@Override
	public void freeSC(HashSet<Coord> o) {
		scPool.free(o);
	}

	@Override
	public void freeSchedulerBucket(Scheduler.Bucket o) {
		o.timestamp = -1;
		o.getEvents().clear();
		sbucketPool.free(o);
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
	public void freeSTM(StandaloneTileMachine o) {
		o.clear();
		stmPool.free(o);
	}

	@Override
	public void freeTargetChooser(MonsterSpellTargetChooser o) {
		o.clear();
		targetChooserPool.free(o);
	}

	@Override
	public ArrayList<IAnimate> obtainALA() {
		final ArrayList<IAnimate> result = alaPool.obtain();
		assert result.isEmpty();
		return result;
	}

	@Override
	public ArrayList<Coord> obtainALC() {
		final ArrayList<Coord> result = alcPool.obtain();
		assert result.isEmpty();
		return result;
	}

	@Override
	public ArrayList<Item> obtainALI() {
		if (aliPool == null)
			aliPool = new ArrayListPool<Item>(Item.class);
		final ArrayList<Item> result = aliPool.obtain();
		assert result.isEmpty();
		return result;
	}

	@Override
	public ArrayList<HLightSource> obtainALLS() {
		final ArrayList<HLightSource> result = allsPool.obtain();
		assert result.isEmpty();
		return result;
	}

	@Override
	public ArrayList<InRightPartElement> obtainALRPE() {
		final ArrayList<InRightPartElement> result = alRpePool.obtain();
		assert result.isEmpty();
		return result;
	}

	@Override
	public ArrayList<Spell> obtainALSP() {
		if (alspPool == null)
			alspPool = new ArrayListPool<Spell>(Spell.class);
		final ArrayList<Spell> result = alspPool.obtain();
		assert result.isEmpty();
		return result;
	}

	@Override
	public ArrayList<Weapon> obtainALWP() {
		if (alwpPool == null)
			alwpPool = new ArrayListPool<Weapon>(Weapon.class);
		final ArrayList<Weapon> result = alwpPool.obtain();
		assert result.isEmpty();
		return result;
	}

	@Override
	public ArrayList<Zone> obtainALZ() {
		final ArrayList<Zone> result = alzPool.obtain();
		assert result.isEmpty();
		return result;
	}

	@Override
	public CoordAndDistance obtainCnD() {
		return cadPool.obtain();
	}

	@Override
	public DoublePriorityCell<IAnimate> obtainDPCA() {
		final DoublePriorityCell<IAnimate> result = dpcaPool.obtain();
		assert result.get() == null;
		return result;
	}

	@Override
	public DoublePriorityCell<Coord> obtainDPCC() {
		final DoublePriorityCell<Coord> result = dpccPool.obtain();
		assert result.get() == null;
		return result;
	}

	@Override
	public EnumSet<Direction> obtainESD() {
		final EnumSet<Direction> result = esdPool.obtain();
		assert result.isEmpty();
		return result;
	}

	@Override
	public LinkedHashSet<Coord> obtainLSC() {
		final LinkedHashSet<Coord> result = lscPool.obtain();
		assert result.isEmpty();
		return result;
	}

	@Override
	public PriorityCell<Coord> obtainPCC() {
		final PriorityCell<Coord> result = pccPool.obtain();
		assert result.get() == null;
		return result;
	}

	@Override
	public PriorityQueue<CoordAndDistance> obtainPQCAD() {
		final PriorityQueue<CoordAndDistance> result = pqcadPool.obtain();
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
	public HashSet<Coord> obtainSC() {
		final HashSet<Coord> result = scPool.obtain();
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
	public StandaloneTileMachine obtainSTM() {
		final StandaloneTileMachine result = stmPool.obtain();
		assert result.getStack().isEmpty();
		return result;
	}

	@Override
	public MonsterSpellTargetChooser obtainTargetChooser() {
		return targetChooserPool.obtain();
	}

	/**
	 * @author smelC
	 *
	 * @param <T>
	 */
	private static class DoublePriorityCellPool<T> extends Pool<DoublePriorityCell<T>> {

		@Override
		protected DoublePriorityCell<T> newObject() {
			return DoublePriorityCell.createEmpty();
		}

		@Override
		protected void reset(DoublePriorityCell<T> cell) {
			cell.clear();
		}

	}

	/**
	 * @author smelC
	 * @param <T>
	 */
	private static class EnumSetPool<T extends Enum<T>> extends CollectionPool<EnumSet<T>> {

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
	private static class HashSetPool<T> extends CollectionPool<HashSet<T>> {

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
	private static class LinkedHashSetPool<T> extends CollectionPool<LinkedHashSet<T>> {

		private final Class<?> clazz;

		LinkedHashSetPool(Class<?> clazz) {
			this.clazz = clazz;
		}

		@Override
		protected LinkedHashSet<T> newObject() {
			if (Global.DEBUG)
				Global.infoLog(Tags.MEMORY, "Allocating a LinkedHashSet<" + clazz.getSimpleName() + ">");
			return new LinkedHashSet<T>();
		}

	}

	/**
	 * @author smelC
	 *
	 * @param <T>
	 */
	private static class PriorityCellPool<T> extends Pool<PriorityCell<T>> {

		@Override
		protected PriorityCell<T> newObject() {
			return PriorityCell.createEmpty();
		}

		@Override
		protected void reset(PriorityCell<T> cell) {
			cell.clear();
		}

	}

}
