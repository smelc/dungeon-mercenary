package com.hgames.gdx.closed.backend;

import com.badlogic.gdx.scenes.scene2d.Action;
import com.hgames.core.backend.IMapBackend.MapPanelKind;

/**
 * @author smelC
 */
public interface GdxMapBackend {

	public void addAction(MapPanelKind panel, Action a);

}
