package com.hgames.core.dm;

/**
 * @author smelC
 */
public enum Platform {
	DESKTOP, HTML, ANDROID,;

	public boolean isKeyboardAvailable() {
		switch (this) {
		case ANDROID:
			return false;
		case DESKTOP:
		case HTML:
			return true;
		}
		throw Utils.newUnmatchedISE(this);
	}
}
