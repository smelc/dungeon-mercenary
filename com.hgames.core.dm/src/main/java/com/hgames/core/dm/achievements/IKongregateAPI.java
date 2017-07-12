package com.hgames.core.dm.achievements;

/**
 * How to communicate with Kongregate.
 * 
 * @author smelC
 */
public interface IKongregateAPI {

	/**
	 * @return Whether the API could initialize itself. {@code this} should not
	 *         be used anymore if this method returns false as there's no hope
	 *         it'll succeed initializing later on.
	 */
	public boolean initialize();

	/**
	 * @param stat
	 *            The stat's name as visible in
	 *            {@code http://www.kongregate.com/games/my_username/my_game/statistics}
	 *            's table leftmost column.
	 * @param value
	 *            The value to assign to {@code stat}.
	 * @return Whether the stat could be submitted.
	 */
	public boolean submitStat(String stat, int value);

	/**
	 * @param score
	 *            A score reached by the player.
	 * @return Whether the score could be submitted.
	 */
	public boolean submitScore(int score);

}
