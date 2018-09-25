package com.hgames.core;

/**
 * Supported platforms.
 * 
 * @author smelC
 */
public enum Platform {
	// FIXME RENAME DESKTOP_IOS into APPLE_PHONE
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
