package com.hgames.core.persistent;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

/**
 * An interface to hide the JDK's java.util.Properties, as they aren't available
 * on GWT. Properties are nevertheless emulated in runtime on GWT.
 * 
 * @author smelC
 */
public interface HProperties {

	public boolean canBeSaved();

	public void setBooleanProperty(String key, boolean value);

	public void setProperty(String key, String value);

	/**
	 * @param key
	 * @return The property, or {@code null} if not set.
	 */
	public String getProperty(String key);

	public boolean containsKey(String key);

	public void remove(String key);

	public void loadFromXML(InputStream is) throws IOException;

	public void storeToXML(OutputStream os, String comment) throws IOException;

}
