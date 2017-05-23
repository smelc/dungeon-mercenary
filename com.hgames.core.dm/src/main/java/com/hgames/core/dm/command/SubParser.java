package com.hgames.core.dm.command;

import com.hgames.lib.sum.Sum;

/**
 * @author smelC
 */
public interface SubParser {

	public String getDiscriminatingPrefix();

	public Sum<Command, String> parseSuffix(String full, String tail);

}
