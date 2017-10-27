package com.hgames.core.monster;

import java.io.Serializable;

import com.hgames.core.gridelement.IAnimate;
import com.hgames.rhogue.generation.monsters.generator.IMonstersGenerator;

/**
 * How to generate monsters.
 * 
 * @author smelC
 */
public interface HMonstersGenerator extends Serializable {

	public IMonstersGenerator<MKind, IAnimate> getDepthSpecificGenerator(int depth);

}
