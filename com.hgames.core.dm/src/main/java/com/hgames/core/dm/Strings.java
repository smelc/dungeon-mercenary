package com.hgames.core.dm;

import java.util.Collection;
import java.util.Iterator;

/**
 * @author smelC
 */
public class Strings {

	/**
	 * The EOL on the running platform.
	 */
	public static final String EOL = System.getProperty("line.separator");

	/**
	 * @param strings
	 * @param joiner
	 * @return {@code strings[0] + joiner + strings[1] + joiner + ... + strings[strings.size() - 1]}
	 */
	public static String join(Collection<?> strings, String joiner) {
		final StringBuilder result = new StringBuilder();
		final Iterator<?> it = strings.iterator();
		while (it.hasNext()) {
			result.append(it.next().toString());
			if (it.hasNext())
				result.append(joiner);
		}
		return result.toString();
	}

}
