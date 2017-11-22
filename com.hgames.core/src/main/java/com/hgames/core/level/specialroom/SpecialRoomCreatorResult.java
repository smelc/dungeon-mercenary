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
	protected final /* @Nullable */ IEventHandler<T> stepEffect;
	private List<Zone> redCarpetZones;
	private final boolean acceptsRandomItems;

	/**
	 * @param zone
	 *            The zone used (the one given by the API).
	 * @param stepEffect
	 *            The step effect to install in the Level, or null if none.
	 */
	public SpecialRoomCreatorResult(Zone zone, boolean acceptsRandomItems,
			/* @Nullable */ IEventHandler<T> stepEffect) {
		this.zone = zone;
		this.acceptsRandomItems = acceptsRandomItems;
		this.stepEffect = stepEffect;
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

}
