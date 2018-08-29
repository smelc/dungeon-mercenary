package com.hgames.core.persistent;

/**
 * @author smelC
 */
public abstract class SkeletalHProperties implements HProperties {

	@Override
	public final void setBooleanProperty(String key, boolean value) {
		setProperty(key, String.valueOf(value));
	}

}
