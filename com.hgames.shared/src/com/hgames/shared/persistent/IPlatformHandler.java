package com.hgames.shared.persistent;

import com.hgames.shared.Platform;

/**
 * @author smelC
 */
public interface IPlatformHandler {

	public/* @Nullable */HProperties getProperties();

	public void writeProperties(HProperties property);

	public Platform getPlatform();

}
