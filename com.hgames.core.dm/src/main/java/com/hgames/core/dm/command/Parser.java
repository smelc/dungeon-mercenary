package com.hgames.core.dm.command;

import com.hgames.lib.sum.Sum;

/**
 * @author smelC
 */
public interface Parser {

	public String getDiscriminatingPrefix();

	public boolean parsesSuffix();

	public Sum<Command, String> parseSuffix(String full, String tail);

}
