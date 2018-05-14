package com.hgames.core.game;

import java.util.ArrayList;

import com.hgames.core.level.Level;
import com.hgames.rhogue.level.ILevelIdentifier;

/**
 * @author smelC
 */
public interface IGamePool<I extends ILevelIdentifier, T> {

	public void freeLevelIDList(ArrayList<I> o);

	public void freeLevelList(ArrayList<Level<I, T>> o);

	public ArrayList<I> obtainLevelIDList();

	public ArrayList<Level<I, T>> obtainLevelList();

}
