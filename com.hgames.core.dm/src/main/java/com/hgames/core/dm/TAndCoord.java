package com.hgames.core.dm;

import squidpony.squidmath.Coord;

/**
 * A pair of something and a {@link Coord}.
 * 
 * @author smelC
 * @param <T>
 */
public class TAndCoord<T> {

	public final T t;
	public final Coord coord;

	public TAndCoord(T t, Coord coord) {
		this.t = t;
		this.coord = coord;
	}

}
