package com.hgames.gdx.closed.panel.descriptions;

import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.hgames.core.Global;
import com.hgames.gdx.closed.panel.HPanel;
import com.hgames.rhogue.Tags;

/**
 * An alias class to avoid using <T extends Actor & HPanel>
 * 
 * @author smelC
 */
public abstract class HPanelTable extends Table implements HPanel {

	protected /* @Nullable */ Runnable atClosing;

	@Override
	public final Runnable getAtClosing() {
		return atClosing;
	}

	public void setAtClosing(Runnable r) {
		if (atClosing != null) {
			Global.errLog(Tags.UI, "Erasing " + this.getClass().getSimpleName() + "#atClosing");
		}
		this.atClosing = r;
	}

}
