package com.hgames.core.tests;

import java.util.Collection;
import java.util.Iterator;

import com.hgames.core.IRace;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.wall.Altar.AltarKind;
import com.hgames.core.gridelement.wall.Statue;
import com.hgames.core.messages.english.EnglishDescriptions;
import com.hgames.core.messages.english.EnglishMessages;
import com.hgames.core.monster.AI.AIState;
import com.hgames.core.monster.MonstersFactory;
import com.hgames.core.player.Class;
import com.hgames.core.player.Players;

import squidpony.panel.IColoredString;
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
		final IAnimate p1 = Players.createPlayer(stable, IRace.DWARF, "player", 0, 0, 1,
				stable.getRandomElement(Class.values()));
		final IAnimate m1 = mf.createRandomMonster(stable, stable.getRandomElement(AIState.values()));

		final Statue s1 = Statue.createCrackingStatue(stable, mf.createRandomMonster(stable, AIState.WANDERING));
		System.out.println(descs.describe(s1));
		System.out.println("---");
		final Statue s2 = Statue.createStableStatue(stable, mf.createRandomMonster(stable, AIState.WANDERING));
		System.out.println(descs.describe(s2));
		for (AltarKind ak : AltarKind.values()) {
			System.out.println("---");
			System.out.println(toString(descs.describe(ak)));
		}
		System.out.println(toString(descs.describe(p1, m1)));
		System.out.println(toString(descs.describe(m1, p1)));
	}

	private static String toString(Collection<? extends IColoredString<?>> text) {
		final StringBuilder result = new StringBuilder();
		final Iterator<? extends IColoredString<?>> it = text.iterator();
		while (it.hasNext()) {
			result.append(it.next().toString());
			if (it.hasNext())
				result.append(System.getProperty("line.separator"));
		}
		return result.toString();
	}

}
