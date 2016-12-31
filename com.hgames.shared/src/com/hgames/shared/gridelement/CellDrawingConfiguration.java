package com.hgames.shared.gridelement;

import com.hgames.shared.grid.IGridConfiguration;
import com.hgames.shared.item.Item;

/**
 * @author smelC
 */
public class CellDrawingConfiguration {

	public IGridConfiguration config;
	public boolean ignoreWalker;
	public /* @Nullable */ Item phantom;
	public boolean showBurieds;

	public CellDrawingConfiguration(IGridConfiguration config, boolean ignoreWalker, Item phantom,
			boolean showCorpses) {
		this.config = config;
		this.ignoreWalker = ignoreWalker;
		this.phantom = phantom;
		this.showBurieds = showCorpses;
	}

	public CellDrawingConfiguration() {

	}

}
