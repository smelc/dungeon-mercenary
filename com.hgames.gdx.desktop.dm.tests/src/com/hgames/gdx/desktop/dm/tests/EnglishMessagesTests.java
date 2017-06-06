package com.hgames.gdx.desktop.dm.tests;

import com.hgames.core.dm.gridelement.IAnimate;
import com.hgames.core.dm.messages.english.EnglishMessages;
import com.hgames.core.dm.monster.MKind;
import com.hgames.core.dm.monster.Monsters.MonstersFactory;

/**
 * @author smelC
 */
public class EnglishMessagesTests {

	public static void main(String[] args) {
		final MonstersFactory mf = new MonstersFactory();
		final IAnimate sk = mf.createMonster(MKind.SKELETON);
		final IAnimate rd = mf.createMonster(MKind.RED_DRAGON);
		final EnglishMessages msgs = new EnglishMessages();
		System.out.println(msgs.wavesHisHandAndAProtectiveHazeCoalesesAround(sk, rd));
		System.out.println(msgs.wavesHisHandAndAProtectiveHazeCoalesesAround(null, rd));
		System.out.println(msgs.wavesHisHandAndAProtectiveHazeCoalesesAround(sk, null));
		System.out.println("---");
		System.out.println(msgs.wavesHisHandAndAFooBloodLustGetsDecupled(sk, rd));
		System.out.println(msgs.wavesHisHandAndAFooBloodLustGetsDecupled(null, rd));
		System.out.println(msgs.wavesHisHandAndAFooBloodLustGetsDecupled(sk, null));
		System.out.println(msgs.wavesHisHandAndAFooBloodLustGetsDecupled(sk, sk));
		System.out.println("---");
		System.out.println(msgs.wavesHisHandAndAFooAppear(sk, MKind.BLACK_DRAGON));
		System.out.println(msgs.wavesHisHandAndAFooAppear(sk, null));
		System.out.println(msgs.wavesHisHandAndAFooAppear(null, MKind.BLACK_DRAGON));
		System.out.println("---");
		System.out.println(msgs.wavesHisHandButProtectionFails(sk, rd));
		System.out.println(msgs.wavesHisHandButProtectionFails(sk, null));
		System.out.println(msgs.wavesHisHandButProtectionFails(null, rd));
		System.out.println(msgs.wavesHisHandButProtectionFails(sk, sk));
		System.out.println("---");
	}

}
