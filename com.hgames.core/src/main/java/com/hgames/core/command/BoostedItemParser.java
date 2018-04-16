package com.hgames.core.command;

import com.hgames.core.item.Item;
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
	public String getHelp() {
		return "obtain an item";
	}

	@Override
	public Sum<Command, String> parseSuffix(String full, String tail) {
		final Sum<Item, String> parsed = delegate.parse(tail);
		if (parsed.isLeft()) {
			final /* @Nullable */ Item item = parsed.getLeft();
			return item == null ? CommandParser.explanation("requested item cannot be obtained")
					: Sum.<Command, String> createLeft(new GimmeCommand(full, item));
		} else
			return CommandParser.explanation(parsed.getRight());
	}

	@Override
	public boolean parsesSuffix() {
		return true;
	}

}
