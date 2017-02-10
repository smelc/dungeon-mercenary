package com.hgames.core.dm.gridelement;

import com.hgames.core.dm.grid.IGridConfiguration;
import com.hgames.core.dm.item.Item;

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
