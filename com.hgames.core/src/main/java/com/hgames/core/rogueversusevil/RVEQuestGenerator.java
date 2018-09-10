package com.hgames.core.rogueversusevil;

import java.util.Map;

import com.hgames.core.game.IQuestGenerator;
import com.hgames.core.level.QuestKind;
import com.hgames.core.title.HTitle;
import com.hgames.core.title.RVETitle.RVELevelIdentifier;
import com.hgames.lib.collection.multiset.EnumMultiset;

/**
 * @author smelC
 */
public class RVEQuestGenerator implements IQuestGenerator<RVELevelIdentifier> {

	@Override
	public EnumMultiset<QuestKind> getQuests(RVELevelIdentifier depth) {
		return null;
	}

	@Override
	public void questsDone(RVELevelIdentifier depth, EnumMultiset<QuestKind> dones) {
	}

	@Override
	public Map<RVELevelIdentifier, EnumMultiset<QuestKind>> getDones() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public void reinit(HTitle<RVELevelIdentifier> title) {
		// TODO Auto-generated method stub

	}

}
