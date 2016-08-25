package com.hgames.shared.gridelement;

import java.io.Serializable;

import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.color.IColor;
import com.hgames.shared.level.Level;

/**
 * @author smelC
 */
public final class Altar implements Serializable, AltarOrChestOrForge {

	protected boolean active = true;

	public final Altar.AltarKind ak;

	private static final long serialVersionUID = 2061821055473517309L;

	/**
	 * An active altar.
	 * 
	 * @param ak
	 */
	public Altar(Altar.AltarKind ak) {
		this.active = true;
		this.ak = ak;
	}

	public boolean isActive() {
		return active;
	}

	/**
	 * This method should only be called by {@link Level#deactivateAltar}.
	 */
	public void deactivate() {
		if (!this.active)
			Global.errLog(Tags.GAME, "Deactivating an already inactive altar: " + this);
		this.active = false;
	}

	@Override
	public RightPartKind getRightPartKind() {
		return RightPartKind.ALTAR;
	}

	@Override
	public ACFKind getACFKind() {
		return ACFKind.ALTAR;
	}

	@Override
	public String toString() {
		return ak + " altar: " + (active ? "active" : "inactive");
	}

	/**
	 * @author smelC
	 */
	public static enum AltarKind {
		CHAOS, /* PEACE, */ WAR;

		public IColor toColor() {
			switch (this) {
			case CHAOS:
				/* Purple */
				return new IColor.Impl(136, 44, 113);
			// case PEACE:
			// return IColor.Impl.WHITE;
			case WAR:
				return IColor.Impl.RED;
			}
			throw Utils.newUnmatchedISE(this);
		}
	}

}
