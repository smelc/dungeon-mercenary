package com.hgames.core.dm.monster;

import java.util.Collection;
import java.util.LinkedList;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public interface PathHolder {

	public/* @Nullable */LinkedList<Coord> getPath();

	public/* @Nullable */Coord getPathEnd();

	/**
	 * This method takes ownership of {@code path}.
	 * 
	 * @param path
	 */
	public void setPath(Collection<Coord> path);

}
