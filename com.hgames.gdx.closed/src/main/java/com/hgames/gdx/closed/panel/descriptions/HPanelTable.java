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

	/**
	 * @param strength The strength of minimizing. Starts at 0 and increased until
	 *                 layout is broken and method return true.
	 * @return Whether something could be done
	 */
	public abstract boolean minimizeWidth(int strength);

	/** @return A variant of this if {@link #minimizeWidth(int)} failed or null if none */
	public abstract /*@Nullable*/ HPanelTable minimizedVariant();

	public void setAtClosing(Runnable r) {
		if (atClosing != null) {
			Global.errLog(Tags.UI, "Erasing " + this.getClass().getSimpleName() + "#atClosing");
		}
		this.atClosing = r;
	}

}
