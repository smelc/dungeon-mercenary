package com.hgames.core.dm;

/**
 * @author smelC
 */
public enum TryMoveResult {
	/** Result indicating that turn has been consumed */
	CONSUMED,
	/** Result indicating that turn hasn't been consumed (invalid move) */
	NOT_CONSUMED,
	/**
	 * Result indicating that monster should be descheduled (because it is
	 * moving to a level that isn't being scheduled).
	 */
	UNSCHEDULE_ME
}
