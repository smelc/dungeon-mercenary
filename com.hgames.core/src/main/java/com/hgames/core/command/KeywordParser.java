package com.hgames.core.command;

import java.util.Collections;
import java.util.List;

/**
 * A parser that parses a single keyword.
 * 
 * @author smelC
 */
abstract class KeywordParser implements Parser {

	protected final String help;
	protected final String prefix;

	public KeywordParser(String prefix, String help) {
		this.prefix = prefix;
		this.help = help;
	}

	@Override
	public List<String> getCompletions() {
		return Collections.emptyList();
	}

	@Override
	public String getDiscriminatingPrefix() {
		return prefix;
	}

	@Override
	public String getHelp() {
		return help;
	}

	@Override
	public boolean parsesSuffix() {
		return false;
	}

}
