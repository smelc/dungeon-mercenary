package com.hgames.shared.pool;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.PriorityQueue;

import com.hgames.shared.Utils.CoordAndDistance;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.scheduling.Scheduler;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public interface HPool {

	public CoordAndDistance obtainCnD();

	public ArrayList<Coord> obtainALC();

	public HashSet<Coord> obtainSC();

	public HashSet<IAnimateElement> obtainSAE();

	public PriorityQueue<CoordAndDistance> obtainPQCAD();

	public Scheduler.Bucket obtainSchedulerBucket();

	public void freeCnD(CoordAndDistance o);

	public void freeALC(ArrayList<Coord> o);

	public void freeSC(HashSet<Coord> o);

	public void freeSAE(HashSet<IAnimateElement> o);

	public void freePQCAD(PriorityQueue<CoordAndDistance> o);

	public void freeSchedulerBucket(Scheduler.Bucket o);

}
