package com.hgames.core.command;

import java.util.List;

import com.hgames.lib.sum.Sum;

/**
 * @author smelC
 */
public interface Parser {

	/**
	 * @return Input that can be typed after {@link #getDiscriminatingPrefix()}.
	 *         This contain the first-level completions, i.e. if {@code this}
	 *         contains further subparsers, they should be called too.
	 */
	public List<String> getCompletions();

	public String getDiscriminatingPrefix();

	public String getHelp();

	public boolean parsesSuffix();

	public Sum<Command, String> parseSuffix(String full, String tail);

}
