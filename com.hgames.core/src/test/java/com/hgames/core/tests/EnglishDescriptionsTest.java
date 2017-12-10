package com.hgames.core.tests;

import com.hgames.core.gridelement.wall.Statue;
import com.hgames.core.messages.english.EnglishDescriptions;
import com.hgames.core.messages.english.EnglishMessages;
import com.hgames.core.monster.AI.AIState;
import com.hgames.core.monster.MonstersFactory;

import squidpony.squidmath.RNG;

/**
 * @author smelC
 */
public class EnglishDescriptionsTest {

	/**
	 * @param args
	 */
	public static void main(String[] args) {
		final EnglishMessages msgs = new EnglishMessages();
		final EnglishDescriptions descs = new EnglishDescriptions(msgs);
		final RNG stable = new RNG();
		final MonstersFactory mf = MonstersFactory.get();
		System.out.println("---");
		final Statue s1 = Statue.createCrackingStatue(stable, mf.createRandomMonster(stable, AIState.WANDERING));
		System.out.println(descs.describe(s1));
		System.out.println("---");
		final Statue s2 = Statue.createStableStatue(stable, mf.createRandomMonster(stable, AIState.WANDERING));
		System.out.println(descs.describe(s2));
	}

}
