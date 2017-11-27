package com.hgames.core.level.placement;

import com.hgames.core.level.ILevelBuildingInstructions;
import com.hgames.core.level.Level;

import squidpony.squidmath.RNG;

/**
 * @author smelC
 */
public class SkeletalPlacement {

	protected final Level<?> level;
	protected final /* @Nullable */ ILevelBuildingInstructions instructions;
	protected final RNG stable;
	protected final RNG details;

	public SkeletalPlacement(Level<?> level, ILevelBuildingInstructions instructions, RNG stable, RNG details) {
		this.level = level;
		this.instructions = instructions;
		this.stable = stable;
		this.details = details;
	}

}
