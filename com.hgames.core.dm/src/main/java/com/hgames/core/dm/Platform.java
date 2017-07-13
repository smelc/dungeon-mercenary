package com.hgames.core.dm;

/**
 * Supported platforms.
 * 
 * @author smelC
 */
public enum Platform {
	ANDROID, DESKTOP, DESKTOP_IOS, HTML;

	public boolean isKeyboardAvailable() {
		switch (this) {
		case ANDROID:
			return false;
		case DESKTOP:
		case HTML:
		case DESKTOP_IOS:
			return true;
		}
		throw Utils.newUnmatchedISE(this);
	}
}
