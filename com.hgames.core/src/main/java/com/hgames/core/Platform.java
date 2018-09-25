package com.hgames.core;

/**
 * Supported platforms.
 * 
 * @author smelC
 */
public enum Platform {
	ANDROID, DESKTOP, APPLE_PHONE, HTML;

	public boolean isKeyboardAvailable() {
		switch (this) {
		case ANDROID:
		case APPLE_PHONE:
			return false;
		case DESKTOP:
		case HTML:
			return true;
		}
		throw Utils.newUnmatchedISE(this);
	}
}
