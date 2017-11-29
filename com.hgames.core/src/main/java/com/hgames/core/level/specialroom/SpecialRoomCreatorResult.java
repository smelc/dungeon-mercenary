package com.hgames.core.level.specialroom;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.hgames.core.level.IEventHandler;
import com.hgames.rhogue.zone.Zone;

/**
 * @author smelC
 * @param <T>
 *            The type of colors
 */
public class SpecialRoomCreatorResult<T> {

	protected final Zone zone;
	protected final boolean book;
	protected final /* @Nullable */ IEventHandler<T> stepEffect;
	private List<Zone> redCarpetZones;
	private final boolean acceptsRandomItems;
	private final boolean requiresAnotherRoom;

	/**
	 * @param zone
	 *            The zone used (the one given by the API).
	 * @param book
	 *            Whether {@code zone} must be booked, i.e. made available for other
	 *            special room creators.
	 * @param stepEffect
	 *            The step effect to install in the Level, or null if none.
	 * @param requiresAnotherRoom
	 *            Whether the creator wants the room distributor to call it again,
	 *            because it needs multiple rooms. If a call fails (the creator
	 *            returns {@code null}), the whole chain will be cancelled.
	 */
	public SpecialRoomCreatorResult(Zone zone, boolean book, boolean acceptsRandomItems,
			/* @Nullable */ IEventHandler<T> stepEffect, boolean requiresAnotherRoom) {
		this.zone = zone;
		this.book = book;
		this.acceptsRandomItems = acceptsRandomItems;
		this.stepEffect = stepEffect;
		this.requiresAnotherRoom = requiresAnotherRoom;
	}

	public Zone getZone() {
		return zone;
	}

	/**
	 * @return Whether the generic item placing mechanism can place items in this
	 *         room afterwards.
	 */
	public boolean acceptsRandomItems() {
		return acceptsRandomItems;
	}

	/**
	 * Record that this result features red carpet.
	 * 
	 * @param redCarpet
	 */
	public void addRedCarpetZone(Zone redCarpet) {
		if (redCarpetZones == null)
			redCarpetZones = new ArrayList<Zone>();
		redCarpetZones.add(redCarpet);
	}

	/**
	 * Record that this result features red carpet.
	 * 
	 * @param redCarpet
	 */
	public void addRedCarpetZones(List<? extends Zone> redCarpets) {
		if (redCarpets.isEmpty())
			return;
		if (redCarpetZones == null)
			redCarpetZones = new ArrayList<Zone>();
		redCarpetZones.addAll(redCarpets);
	}

	public List<Zone> getRedCarpetZones() {
		return redCarpetZones == null ? Collections.<Zone>emptyList() : redCarpetZones;
	}

	public boolean hasEventHandler() {
		return stepEffect != null;
	}

	public /* @Nullable */ IEventHandler<T> getEventHandler() {
		return stepEffect;
	}

	/**
	 * @return Whether this creator wants to do something on another room.
	 */
	boolean requiresAnotherRoom() {
		return requiresAnotherRoom;
	}
}
