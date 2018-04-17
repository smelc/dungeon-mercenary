package com.hgames.core.command;

import java.util.ArrayList;
import java.util.List;

import com.hgames.core.Global;
import com.hgames.lib.Strings;
import com.hgames.lib.sum.Sum;
import com.hgames.rhogue.Tags;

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
	public final List<String> getCompletions() {
		final List<String> result = new ArrayList<String>();
		final int sz = operands.size();
		for (int i = 0; i < sz; i++)
			result.addAll(operands.get(i).getCompletions());
		return result;
	}

	@Override
	public String getHelp() {
		return "Disjunctive parser";
	}

	@Override
	public final String getDiscriminatingPrefix() {
		return prefix;
	}

	public final List<Parser> getOperands() {
		return operands;
	}

	@Override
	public final Sum<Command, String> parseSuffix(String full, String text) {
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
	public final boolean parsesSuffix() {
		for (Parser parser : operands)
			if (parser.parsesSuffix())
				return true;
		return false;
	}

}
