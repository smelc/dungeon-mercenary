package com.hgames.core.rogueversusevil;

import java.util.Collections;
import java.util.List;

import com.hgames.core.item.IItemGenerator;
import com.hgames.core.item.Item;
import com.hgames.core.item.Item.ItemKind;
import com.hgames.core.item.foundry.Foundry;
import com.hgames.core.title.HTitle;
import com.hgames.core.title.RVETitle.RVELevelIdentifier;

import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
public class RVEItemGenerator extends IItemGenerator.Skeleton<RVELevelIdentifier> {

	private static final long serialVersionUID = 8326062636338740123L;

	public RVEItemGenerator(Foundry foundry) {
		super(foundry);
	}

	@Override
	public List<Item> getItems(IRNG stable, RVELevelIdentifier depth) {
		return Collections.emptyList();
	}

	@Override
	public List<Item> getItemsForRack(IRNG stable, RVELevelIdentifier depth, int nb) {
		return Collections.emptyList();
	}

	@Override
	public List<Item> getBookshelfInGoblinThroneRoom(IRNG stable, RVELevelIdentifier depth, int nb) {
		return Collections.emptyList();
	}

	@Override
	public void reinit(HTitle<RVELevelIdentifier> title) {
		/* Nothing done */
	}

	@Override
	protected ItemKind getNextItemKind(IRNG stable, RVELevelIdentifier depth) {
		return stable.getRandomElement(AUTHORIZED_GET_ONE);
	}

}
