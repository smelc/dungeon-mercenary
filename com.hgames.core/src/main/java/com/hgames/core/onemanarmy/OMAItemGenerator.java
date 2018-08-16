package com.hgames.core.onemanarmy;

import java.util.Collections;
import java.util.List;

import com.hgames.core.item.IItemGenerator;
import com.hgames.core.item.Item;
import com.hgames.core.item.Item.ItemKind;
import com.hgames.core.item.foundry.Foundry;
import com.hgames.core.title.HTitle;
import com.hgames.core.title.OMATitle.OneManArmyLevelIdentifier;

import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
public class OMAItemGenerator extends IItemGenerator.Skeleton<OneManArmyLevelIdentifier> {

	private static final long serialVersionUID = 8326062636338740123L;

	public OMAItemGenerator(Foundry foundry) {
		super(foundry);
	}

	@Override
	public List<Item> getItems(IRNG stable, OneManArmyLevelIdentifier depth) {
		return Collections.emptyList();
	}

	@Override
	public List<Item> getItemsForRack(IRNG stable, OneManArmyLevelIdentifier depth, int nb) {
		return Collections.emptyList();
	}

	@Override
	public List<Item> getBookshelfInGoblinThroneRoom(IRNG stable, OneManArmyLevelIdentifier depth, int nb) {
		return Collections.emptyList();
	}

	@Override
	public void reinit(HTitle<OneManArmyLevelIdentifier> title) {
		/* Nothing done */
	}

	@Override
	protected ItemKind getNextItemKind(IRNG stable, OneManArmyLevelIdentifier depth) {
		return stable.getRandomElement(AUTHORIZED_GET_ONE);
	}

}
