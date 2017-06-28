package com.hgames.core.dm.command;

import java.util.ArrayList;
import java.util.List;

import com.hgames.core.dm.Global;
import com.hgames.core.dm.Tags;
import com.hgames.lib.Strings;
import com.hgames.lib.sum.Sum;

/**
 * @author smelC
 */
public class DisjunctiveParser implements Parser {

	protected final /* @Nullable */ String parentPrefix;
	protected final String prefix;
	protected final List<Parser> operands;

	DisjunctiveParser(String parentPrefix, String prefix, List<Parser> operands) {
		this.parentPrefix = parentPrefix;
		if (prefix == null) {
			Global.errLog(Tags.PARSING,
					"prefix of parser shouldn't be null (it should be empty instead, fixing it)");
			this.prefix = "";
		} else
			this.prefix = prefix;
		this.operands = operands;
	}

	@Override
	public String getDiscriminatingPrefix() {
		return prefix;
	}

	@Override
	public Sum<Command, String> parseSuffix(String full, String text) {
		for (Parser operand : operands) {
			final String discrPrefix = operand.getDiscriminatingPrefix()
					+ (operand.parsesSuffix() ? " " : "");
			if (text.startsWith(discrPrefix))
				return operand.parseSuffix(full, text.substring(discrPrefix.length()));
		}
		final List<String> prefixes = new ArrayList<String>();
		for (Parser operand : operands)
			prefixes.add("'" + operand.getDiscriminatingPrefix() + "'");
		return Sum.<Command, String> createRight("Expecting " + Strings.join(prefixes, " or ")
				+ ((parentPrefix == null || parentPrefix.isEmpty()) ? ""
						: (" after '" + parentPrefix + " '")));
	}

	@Override
	public boolean parsesSuffix() {
		for (Parser parser : operands)
			if (parser.parsesSuffix())
				return true;
		return false;
	}

}
