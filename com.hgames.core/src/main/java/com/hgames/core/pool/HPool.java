package com.hgames.core.pool;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.PriorityQueue;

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
import com.hgames.core.scheduling.Scheduler;
import com.hgames.core.team.Team;
import com.hgames.lib.choice.DoublePriorityCell;
import com.hgames.lib.choice.PriorityCell;
import com.hgames.rhogue.zone.Zone;

import squidpony.squidgrid.Direction;
import squidpony.squidmath.Coord;

/**
 * The main (and so far only) pool.
 * 
 * @author smelC
 */
public interface HPool {

	public CoordAndDistance obtainCnD();

	public ArrayList<IAnimate> obtainALA();

	public ArrayList<Coord> obtainALC();

	public ArrayList<Item> obtainALI();

	public ArrayList<HLightSource> obtainALLS();

	@Deprecated
	public ArrayList<Spell> obtainALSP();

	public ArrayList<Weapon> obtainALWP();

	public ArrayList<InRightPartElement> obtainALRPE();

	public ArrayList<Zone> obtainALZ();

	public PriorityCell<Coord> obtainPCC();

	public DoublePriorityCell<IAnimate> obtainDPCA();

	public DoublePriorityCell<Coord> obtainDPCC();

	public EnumSet<Direction> obtainESD();

	public HashSet<Coord> obtainSC();

	public StandaloneTileMachine obtainSTM();

	public LinkedHashSet<Coord> obtainLSC();

	public HashSet<IAnimate> obtainSAE();

	public EnumSet<FloorAttribute> obtainSFA();

	public EnumSet<Team> obtainST();

	public PriorityQueue<CoordAndDistance> obtainPQCAD();

	public Scheduler.Bucket obtainSchedulerBucket();

	public MonsterSpellTargetChooser obtainTargetChooser();

	public void freeCnD(CoordAndDistance o);

	public void freeALA(ArrayList<IAnimate> o);

	public void freeALC(ArrayList<Coord> o);

	public void freeALI(ArrayList<Item> o);

	public void freeALLS(ArrayList<HLightSource> o);

	public void freeALRPE(ArrayList<InRightPartElement> o);

	@Deprecated
	public void freeALSP(ArrayList<Spell> o);

	public void freeALWP(ArrayList<Weapon> o);

	public void freeALZ(ArrayList<Zone> o);

	public void freePCC(PriorityCell<Coord> o);

	public void freeDPCA(DoublePriorityCell<IAnimate> o);

	public void freeDPCC(DoublePriorityCell<Coord> o);

	public void freeESD(EnumSet<Direction> o);

	public void freeSC(HashSet<Coord> o);

	public void freeSTM(StandaloneTileMachine o);

	public void freeLSC(LinkedHashSet<Coord> o);

	public void freeSAE(HashSet<IAnimate> o);

	public void freeSFA(EnumSet<FloorAttribute> o);

	public void freeST(EnumSet<Team> o);

	public void freePQCAD(PriorityQueue<CoordAndDistance> o);

	public void freeSchedulerBucket(Scheduler.Bucket o);

	public void freeTargetChooser(MonsterSpellTargetChooser o);

}
