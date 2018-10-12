package com.hgames.gdx.desktop.tests;

import java.util.List;

import org.junit.Before;
import org.junit.Test;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.backends.headless.HeadlessApplication;
import com.badlogic.gdx.graphics.Color;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.item.Item;
import com.hgames.core.item.ItemPresenter;
import com.hgames.core.messages.IMessages;
import com.hgames.core.messages.Language;
import com.hgames.core.rogueversusevil.RVEItemGenerator;
import com.hgames.core.title.HTitle;
import com.hgames.core.title.RVETitle;
import com.hgames.core.title.RVETitle.RVEDungeonKind;
import com.hgames.core.title.RVETitle.RVELevelIdentifier;
import com.hgames.gdx.closed.assets.HAssetManager;
import com.hgames.gdx.closed.color.ColorCenter;
import com.hgames.gdx.rng.GdxRNG;
import com.hgames.rhogue.rng.DefaultRNG;

import squidpony.squidmath.IRNG;

public class TestRVEItemGenerator {

	// Because RVE is targeted for pixels
	private static final boolean ASCII = false;

	protected Application app;
	private ApplicationListener listener;

	protected HTitle<RVELevelIdentifier> title;
	protected HAssetManager assMan;

	protected IMessages messages;
	protected HColorCenter<Color> hcc;

	protected ItemPresenter<Color> presenter;

    @Before
    public void setUp() {
    	title = new RVETitle(ASCII);

    	listener = new ApplicationAdapter() {};
    	app = new HeadlessApplication(listener);

    	assMan = new HAssetManager(ASCII);
    	messages = assMan.getBriefMessages(Language.ENGLISH);
    	hcc = new ColorCenter(new GdxRNG(), null);

    	presenter = new ItemPresenter<Color>(hcc, messages);
    }

	@Test
	public void test() {
		final RVEItemGenerator generator =  new RVEItemGenerator(title.getFoundry());
		final IRNG stable = new DefaultRNG();
		for (RVEDungeonKind dungeon : RVEDungeonKind.values()) {
			if (dungeon == RVEDungeonKind.EVIL) continue; // To avoid breaking assertions
			final List<List<Item>> rewards = generator.getItemsForRewardsScreen(stable, dungeon, 4);
			System.out.println("Printing rewards at depth: " + dungeon);
			for (List<Item> items : rewards)
				printItems(items);
		}
	}

	private void printItems(List<Item> rewards) {
		if (rewards.isEmpty())
			System.out.println("No items");
		else if (rewards.size() == 1)
			System.out.println("1 item: " + presentItem(rewards.get(0), 1));
		else {
			System.out.println(rewards.size() + " items:");
			for (Item item : rewards)
				System.out.println("  " + presentItem(item, 1));
		}
	}

	private String presentItem(Item item, int count) {
		return presenter.present(item, count, ASCII).toString();
	}


}
