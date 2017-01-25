package com.hgames.shared.pool;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.PriorityQueue;

import com.hgames.shared.Utils.CoordAndDistance;
import com.hgames.shared.attack.MonsterSpellTargetChooser;
import com.hgames.shared.color.IColor.MutableIColor;
import com.hgames.shared.gridelement.IAnimate;
import com.hgames.shared.gridelement.IMapCell.Floor.FloorAttribute;
import com.hgames.shared.scheduling.MonsterTurnEvent.TargetAndDistance;
import com.hgames.shared.scheduling.Scheduler;
import com.hgames.shared.team.Team;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public interface HPool {

	public CoordAndDistance obtainCnD();

	public TargetAndDistance obtainTnD();

	public ArrayList<Coord> obtainALC();

	public ArrayList<IAnimate> obtainALA();

	public HashSet<Coord> obtainSC();

	public HashSet<IAnimate> obtainSAE();

	public EnumSet<FloorAttribute> obtainSFA();

	public EnumSet<Team> obtainST();

	public PriorityQueue<CoordAndDistance> obtainPQCAD();

	public Scheduler.Bucket obtainSchedulerBucket();

	public MonsterSpellTargetChooser obtainTargetChooser();

	public MutableIColor obtainMColor();

	public void freeCnD(CoordAndDistance o);

	public void freeTnD(TargetAndDistance o);

	public void freeALC(ArrayList<Coord> o);

	public void freeALA(ArrayList<IAnimate> o);

	public void freeSC(HashSet<Coord> o);

	public void freeSAE(HashSet<IAnimate> o);

	public void freeSFA(EnumSet<FloorAttribute> o);

	public void freeST(EnumSet<Team> o);

	public void freePQCAD(PriorityQueue<CoordAndDistance> o);

	public void freeSchedulerBucket(Scheduler.Bucket o);

	public void freeTargetChooser(MonsterSpellTargetChooser o);

	public void freeMColor(MutableIColor c);

}
