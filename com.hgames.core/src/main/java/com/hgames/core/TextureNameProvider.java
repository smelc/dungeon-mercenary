package com.hgames.core;

/**
 * @author smelC
 */
public class TextureNameProvider {

	public String getCross() { return "cross.png"; }

	public String getBracket(boolean leftOrRight) {
		return leftOrRight ? "chevron_left.png" : "chevron_right.png";
	}

	public String getBracketDisabled(boolean leftOrRight) {
		return leftOrRight ? "chevron_left_disabled.png" : "chevron_right_disabled.png";
	}

	public String getFullyTransparent() {
		return "fully_transparent.png";
	}

	public String getMainBanner() { return "rve_banner.png"; }

	public String getPanelBG() { return "panelbg.png"; }
	public String getPixmap() { return "pixmap.png"; }

	public String getScroll(ScrollBarKind k) {
		switch (k) {
		case HORIZONTAL:
			return "hscroll.png";
		case VERTICAL:
			// TEMPORARY?
			return "hscroll.png";
		}
		throw Utils.newUnmatchedISE(k);
	}

	public String getScrollKnob(ScrollBarKind k) {
		switch (k) {
		case HORIZONTAL:
			return "hscrollknob.png";
		case VERTICAL:
			// TEMPORARY?
			return "hscrollknob.png";
		}
		throw Utils.newUnmatchedISE(k);
	}

	public static enum ScrollBarKind {
		HORIZONTAL, VERTICAL
	}

}
