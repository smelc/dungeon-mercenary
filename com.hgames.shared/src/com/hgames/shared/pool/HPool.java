package com.hgames.shared.pool;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.PriorityQueue;

import com.hgames.shared.Utils.CoordAndDistance;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public interface HPool {

	public CoordAndDistance obtainCnD();

	public ArrayList<Coord> obtainALC();

	public HashSet<Coord> obtainSC();

	public PriorityQueue<CoordAndDistance> obtainPQCAD();

	public void freeCnD(CoordAndDistance o);

	public void freeALC(ArrayList<Coord> o);

	public void freeSC(HashSet<Coord> o);

	public void freePQCAD(PriorityQueue<CoordAndDistance> o);

}
