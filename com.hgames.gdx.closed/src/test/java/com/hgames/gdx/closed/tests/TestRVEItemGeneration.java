package com.hgames.gdx.closed.tests;

import static java.lang.String.format;

import java.util.List;

import org.junit.Assert;
import org.junit.Test;

import com.hgames.core.item.Item;
import com.hgames.core.item.Item.ItemKind;
import com.hgames.core.rogueversusevil.RVELevelGenerator;
import com.hgames.core.title.HTitle;
import com.hgames.core.title.RVETitle;
import com.hgames.core.title.RVETitle.RVEDungeonKind;
import com.hgames.core.title.RVETitle.RVELevelIdentifier;
import com.hgames.gdx.rng.GdxRNG;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.lib.color.IColor;

import squidpony.squidmath.IRNG;

public class TestRVEItemGeneration {

	@Test
	public void test() {
		final HTitle<RVELevelIdentifier> title = new RVETitle(false);
		final IRNG stable = new GdxRNG();
		final RVELevelGenerator<IColor> rlg = new RVELevelGenerator<>(title, stable);
		// final RVEItemGenerator rig = new RVEItemGenerator(title.getFoundry());

		for (int i = 0; i < 8; i++) {
			System.out.println("*** Generation #" + i + " ***");
			Assert.assertTrue(test(stable, rlg));
		}
	}

	private boolean test(IRNG stable, RVELevelGenerator<?> rlg) {
		final EnumMultiset<ItemKind> counts = EnumMultiset.noneOf(ItemKind.class);
		for (RVELevelIdentifier levelID : RVELevelIdentifier.values()) {
			final List<Item> drops = rlg.getDrops(stable, levelID);
			if (drops.isEmpty() && levelID.toDungeonKind() != RVEDungeonKind.UNDEAD_HARD) {
				System.err.println("No drops at " + levelID);
				return false;
			}
			System.out.println(levelID + ": " + drops.size() + " drops:");
			for (Item drop : drops) {
				counts.add(drop.getItemKind());
				System.out.println("  " + drop);
			}
		}
		System.out.println(format("### Totals (for %d levels):", 
				Integer.valueOf(RVELevelIdentifier.values().length)));
		for (ItemKind key : counts.keySet())
			System.out.println(counts.count(key) + " " + key);
		System.out.println(format("i.e. %d items", Integer.valueOf(counts.size())));
		return true;
	}

}
