package com.hgames.gdx.closed.tests;

import java.util.Collection;
import java.util.Iterator;

import com.hgames.core.Global;
import com.hgames.core.IRace;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.gridelement.wall.Altar.AltarKind;
import com.hgames.core.gridelement.wall.Statue;
import com.hgames.core.item.foundry.Foundry;
import com.hgames.core.messages.Language;
import com.hgames.core.messages.english.EnglishDescriptions;
import com.hgames.core.messages.english.EnglishMessages;
import com.hgames.core.monster.AI.AIState;
import com.hgames.core.monster.HMonstersFactory;
import com.hgames.core.monster.MKind;
import com.hgames.core.player.Class;
import com.hgames.core.player.Players;
import com.hgames.core.team.Team;
import com.hgames.core.title.HTitle;
import com.hgames.gdx.closed.assets.HAssetManager;
import com.hgames.rhogue.rng.DefaultRNG;

import squidpony.panel.IColoredString;
import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
public class EnglishDescriptionsTest {

	/**
	 * @param args
	 */
	@SuppressWarnings("deprecation")
	public static void main(String[] args) {
		final HAssetManager assetManager = new HAssetManager(true);
		final EnglishMessages msgs = new EnglishMessages(assetManager.getBriefMessages(Language.ENGLISH));
		final EnglishDescriptions descs = new EnglishDescriptions(msgs);
		final IRNG stable = new DefaultRNG();
		final HTitle<?> title = Global.getTitle(null, !Global.PIXELS);
		final HMonstersFactory mf = title.getHatchery();
		final Foundry foundry = title.getFoundry();
		final IAnimate p1 = Players.createPlayer(foundry, IRace.DWARF, "player", 0, 0,
				stable.getRandomElement(Class.values()));
		final IAnimate m1 = mf.createRandomMonster(stable, stable.getRandomElement(AIState.values()));
		final IAnimate garcher = mf.create(Team.MONSTERS, MKind.GOBLIN_ARCHER, AIState.WANDERING);
		final IAnimate cdwarf = mf.create(Team.MONSTERS, MKind.CHAOS_DWARF_HANDGUNNER, AIState.WANDERING);
		final IAnimate crossbowman = mf.create(Team.MONSTERS, MKind.ORC_CROSSBOWMAN, AIState.WANDERING);
		final IAnimate artileryMan = mf.create(Team.MONSTERS, MKind.OGRE_ARTILLERYMAN, AIState.WANDERING);

		final Statue s1 = Statue.createCrackingStatue(stable, mf.createRandomMonster(stable, AIState.WANDERING));
		System.out.println(descs.describe(s1));
		System.out.println("---");
		final Statue s2 = Statue.createStableStatue(stable, mf.createRandomMonster(stable, AIState.WANDERING));
		System.out.println(descs.describe(s2));
		for (AltarKind ak : AltarKind.values()) {
			System.out.println("---");
			System.out.println(toString(descs.describe(ak)));
		}
		System.out.println(toString(descs.describe(m1, p1)));
		System.out.println("---");
		System.out.println(toString(descs.describe(garcher, p1)));
		System.out.println(toString(descs.describe(cdwarf, p1)));
		System.out.println(toString(descs.describe(crossbowman, p1)));
		System.out.println(toString(descs.describe(artileryMan, p1)));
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
