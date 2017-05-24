package com.hgames.core.dm.command;

import com.hgames.lib.sum.Sum;

/**
 * @author smelC
 */
class BoostedItemParser<K> implements Parser {

	protected final GenericBoostedItemParser<K> delegate;
	private final String discriminatingSuffix;

	BoostedItemParser(GenericBoostedItemParser<K> delegate, String discriminatingSuffix) {
		this.delegate = delegate;
		this.discriminatingSuffix = discriminatingSuffix;
	}

	@Override
	public String getDiscriminatingPrefix() {
		return discriminatingSuffix;
	}

	@Override
	public Sum<Command, String> parseSuffix(String full, String tail) {
		return CommandParser.useParser(delegate, full, tail);
	}

}
