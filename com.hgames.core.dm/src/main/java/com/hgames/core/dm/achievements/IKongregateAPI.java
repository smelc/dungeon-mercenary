package com.hgames.core.dm.achievements;

/**
 * @author smelC
 */
public interface IKongregateAPI {

	public boolean initialize();

	public boolean submitStat(String stat, int value);

	public void submitScore(int score);

}
