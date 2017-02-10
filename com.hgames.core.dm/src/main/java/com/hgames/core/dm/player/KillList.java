package com.hgames.core.dm.player;

import java.io.Serializable;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;

import com.hgames.core.dm.monster.MKind;

/**
 * Structure that counts kills of monsters.
 * 
 * @author smelC
 */
public class KillList implements Serializable {

	private static final long serialVersionUID = 2877874567838248272L;

	protected final EnumMap<MKind, Integer> monsterToCount;

	/**
	 * A pristine instance.
	 */
	public KillList() {
		this.monsterToCount = new EnumMap<MKind, Integer>(MKind.class);
	}

	/**
	 * Records that a monster of type {@code m} was killed.
	 * 
	 * @param m
	 */
	public void add(MKind m) {
		Integer count = monsterToCount.get(m);
		if (count == null)
			count = 1;
		else
			count = count + 1;
		monsterToCount.put(m, count);
	}

	/**
	 * @return {@code true} if this kill list contains nothing.
	 */
	public boolean isEmpty() {
		for (Integer count : monsterToCount.values()) {
			if (0 < count)
				return false;
		}
		return true;
	}

	public Map<MKind, Integer> getAll() {
		return Collections.unmodifiableMap(monsterToCount);
	}

	public int size() {
		int result = 0;
		for (Integer i : monsterToCount.values()) {
			if (i != null)
				result += i;
		}
		return result;
	}
}
