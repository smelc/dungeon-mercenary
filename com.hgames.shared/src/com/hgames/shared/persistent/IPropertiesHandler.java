package com.hgames.shared.persistent;

/**
 * @author smelC
 */
public interface IPropertiesHandler {

	public/* @Nullable */HProperties getProperties();

	public void writeProperties(HProperties property);

}
