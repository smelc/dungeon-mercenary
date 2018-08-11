package com.hgames.core.onemanarmy;

import java.util.Collections;
import java.util.List;

import com.hgames.core.item.IItemGenerator;
import com.hgames.core.item.Item;
import com.hgames.core.item.Item.ItemKind;
import com.hgames.core.title.HTitle;
import com.hgames.rhogue.level.ILevelIdentifier;

import squidpony.squidmath.IRNG;

/**
 * @author smelC
 */
public class OMAItemGenerator<I extends ILevelIdentifier> extends IItemGenerator.Skeleton<I> {

	private static final long serialVersionUID = 8326062636338740123L;

	@Override
	public List<Item> getItems(IRNG stable, I depth) {
		return Collections.emptyList();
	}

	@Override
	public List<Item> getItemsForRack(IRNG stable, I depth, int nb) {
		return Collections.emptyList();
	}

	@Override
	public List<Item> getBookshelfInGoblinThroneRoom(IRNG stable, I depth, int nb) {
		return Collections.emptyList();
	}

	@Override
	public void reinit(HTitle<I> title) {
		/* Nothing done */
	}

	@Override
	protected ItemKind getNextItemKind(IRNG stable, I depth) {
		return stable.getRandomElement(AUTHORIZED_GET_ONE);
	}

}
