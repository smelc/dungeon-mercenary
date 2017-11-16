package com.hgames.core.tests;

import com.hgames.core.gridelement.wall.Statue;
import com.hgames.core.messages.english.EnglishDescriptions;
import com.hgames.core.messages.english.EnglishMessages;
import com.hgames.core.monster.Monsters.MonstersFactory;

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
		final MonstersFactory mf = new MonstersFactory(stable);
		System.out.println("---");
		final Statue s1 = Statue.createCrackingStatue(stable, mf.createRandomMonster());
		System.out.println(descs.describe(s1));
		System.out.println("---");
		final Statue s2 = Statue.createStableStatue(stable, mf.createRandomMonster());
		System.out.println(descs.describe(s2));
	}

}
