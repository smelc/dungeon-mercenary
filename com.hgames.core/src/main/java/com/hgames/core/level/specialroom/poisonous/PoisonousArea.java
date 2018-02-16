package com.hgames.core.level.specialroom.poisonous;

import static com.hgames.core.IRace.BASE_DELAY;

import java.io.Serializable;

import com.hgames.rhogue.zone.Zone;

import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
public final class PoisonousArea implements Serializable {

	/** The delay with which to schedule trigger of this area */
	private final int delay;
	private final PoisonousAreaKind pak;
	/** The zone concerned */
	private final Zone zone;

	private static final long serialVersionUID = 6938054983438164124L;

	/**
	 * @param stable
	 * @param pak
	 * @param zone
	 */
	public PoisonousArea(IRNG stable, PoisonousAreaKind pak, Zone zone) {
		this(stable.between(BASE_DELAY - (BASE_DELAY / 3), BASE_DELAY + (BASE_DELAY / 3)), pak, zone);
	}

	public int getDelay() {
		return delay;
	}

	public PoisonousAreaKind getPoisonousAreaKind() {
		return pak;
	}

	public Zone getZone() {
		return zone;
	}

	private PoisonousArea(int delay, PoisonousAreaKind pak, Zone zone) {
		this.delay = delay;
		this.pak = pak;
		this.zone = zone;
	}

	@Override
	public String toString() {
		return pak + " zone of size " + zone.size() + " with " + delay + " delay";
	}

}
