package com.hgames.shared.gridelement;

import java.io.Serializable;

import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.color.IColorProvider;

/**
 * @author smelC
 */
public final class Forge implements AltarOrChestOrForge, Serializable, IColorProvider {

	protected final ForgeKind fk;

	protected int meltingCharges;

	private static final long serialVersionUID = 3053582455031394178L;

	/**
	 * A fresh, charged, forge.
	 * 
	 * @param fk
	 */
	public Forge(ForgeKind fk) {
		this.fk = fk;
		this.meltingCharges = fk.getMeltingCharges();
	}

	public ForgeKind getForgeKind() {
		return fk;
	}

	public int getMeltingCharges() {
		return meltingCharges;
	}

	public void consumeOneMeltingCharge() {
		if (0 < meltingCharges)
			meltingCharges--;
		else
			Global.log(Tags.GAME, "Trying to consume a melting charge of a depleted forge", true);
	}

	@Override
	public final ACFKind getACFKind() {
		return ACFKind.FORGE;
	}

	@Override
	public final RightPartKind getRightPartKind() {
		return RightPartKind.FORGE;
	}

	@Override
	public IColorProvider.Kind getColorProviderKind() {
		return IColorProvider.Kind.FORGE;
	}

	@Override
	public Object toIColorProvider() {
		return this;
	}

}
