package com.hgames.core.gridelement;

import com.hgames.core.grid.IGridConfiguration;
import com.hgames.core.item.Item;

/**
 * @author smelC
 */
public class CellDrawingConfiguration {

	public IGridConfiguration config;
	public boolean ignoreWalker;
	public /* @Nullable */ Item phantom;
	public boolean showBurieds;

	public boolean awareVisible;
	public boolean corpseVisible;
	public boolean known;
	public boolean telepathyVisible;
	public boolean visible;

	protected CellDrawingConfiguration(IGridConfiguration config, boolean ignoreWalker, Item phantom,
			boolean showCorpses) {
		this.config = config;
		this.ignoreWalker = ignoreWalker;
		this.phantom = phantom;
		this.showBurieds = showCorpses;
	}

	protected CellDrawingConfiguration() {

	}

}
