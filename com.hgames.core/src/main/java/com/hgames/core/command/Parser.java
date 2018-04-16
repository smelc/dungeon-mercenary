package com.hgames.core.command;

import com.hgames.lib.sum.Sum;

/**
 * @author smelC
 */
public interface Parser {

	public String getDiscriminatingPrefix();

	public String getHelp();

	public boolean parsesSuffix();

	public Sum<Command, String> parseSuffix(String full, String tail);

}
