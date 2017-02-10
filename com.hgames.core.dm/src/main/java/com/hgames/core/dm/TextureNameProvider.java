package com.hgames.core.dm;

/**
 * @author smelC
 */
public class TextureNameProvider {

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

	public String getPanelBG() {
		return "panelbg.png";
	}

	public static enum ScrollBarKind {
		HORIZONTAL, VERTICAL
	}

}
