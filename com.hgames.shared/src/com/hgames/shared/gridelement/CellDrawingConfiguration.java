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

	public CellDrawingConfiguration(IGridConfiguration config, boolean ignoreWalker, Item phantom) {
		this.config = config;
		this.ignoreWalker = ignoreWalker;
		this.phantom = phantom;
	}

	public CellDrawingConfiguration() {

	}

}
