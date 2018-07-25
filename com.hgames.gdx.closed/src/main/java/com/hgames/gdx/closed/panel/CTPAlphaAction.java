package com.hgames.gdx.closed.panel;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.actions.AlphaAction;
import com.hgames.core.color.HColorCenter;

@Deprecated
public class CTPAlphaAction extends AlphaAction {

	protected final HColorCenter<Color> hcc;
	protected final ConcreteTextPanel ctpTarget;

	public CTPAlphaAction(HColorCenter<Color> hcc, ConcreteTextPanel target) {
		this.hcc = hcc;
		this.ctpTarget = target;
	}

	@Override
	public boolean act(float delta) {
		final boolean res = super.act(delta);
		if (res) {
			/* Action is terminated */
			ctpTarget.alpha = -1;
		} else {
			ctpTarget.alpha = getColor().a;
			ctpTarget.act(hcc);
		}
		return res;
	}

}
