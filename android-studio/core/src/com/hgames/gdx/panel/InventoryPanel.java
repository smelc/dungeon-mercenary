package com.hgames.gdx.panel;

import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.hgames.gdx.GDXGame;
import com.hgames.shared.item.InventoryItemDisplay;

/**
 * @author Clément Hurlin
 */
public class InventoryPanel extends LessAbstractTextPanel<InventoryItemDisplay<Color>> {

	public InventoryPanel(GDXGame game, int maxWidth, int maxHeight,
			List<InventoryItemDisplay<Color>> content) {
		super(game, maxWidth, maxHeight, content);
	}

	@Override
	protected void selected(int i) {
		System.out.println("Selected " + content.get(i).display.toString());
	}

}
