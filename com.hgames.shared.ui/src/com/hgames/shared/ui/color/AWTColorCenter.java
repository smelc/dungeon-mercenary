package com.hgames.shared.ui.color;

import com.hgames.shared.color.IColorCenter;

/**
 * The AWT implementation of {@link IColorCenter}
 * 
 * @author Clément Hurlin
 */
public class AWTColorCenter extends IColorCenter.Skeleton<AWTColor> {

	public AWTColorCenter() {
		super();
	}

	@Override
	public AWTColor create(int red, int green, int blue, int transparent) {
		return new AWTColor(red, green, blue, transparent);
	}

	public AWTColor of(java.awt.Color jcolor) {
		return get(jcolor.getRed(), jcolor.getBlue(), jcolor.getGreen(), jcolor.getAlpha());
	}
}
