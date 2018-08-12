package com.hgames.core.onemanarmy;

import java.util.Map;

import com.hgames.core.game.IQuestGenerator;
import com.hgames.core.level.QuestKind;
import com.hgames.core.title.HTitle;
import com.hgames.core.title.OMATitle.OneManArmyLevelIdentifier;
import com.hgames.lib.collection.multiset.EnumMultiset;

/**
 * @author smelC
 */
public class OMAQuestGenerator implements IQuestGenerator<OneManArmyLevelIdentifier> {

	@Override
	public EnumMultiset<QuestKind> getQuests(OneManArmyLevelIdentifier depth) {
		return null;
	}

	@Override
	public void questsDone(OneManArmyLevelIdentifier depth, EnumMultiset<QuestKind> dones) {
	}

	@Override
	public Map<OneManArmyLevelIdentifier, EnumMultiset<QuestKind>> getDones() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void reinit(HTitle<OneManArmyLevelIdentifier> title) {
		// TODO Auto-generated method stub

	}

}
