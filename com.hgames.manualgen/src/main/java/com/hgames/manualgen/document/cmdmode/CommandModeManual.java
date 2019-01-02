package com.hgames.manualgen.document.cmdmode;

import static java.lang.System.lineSeparator;

import java.io.PrintStream;
import java.util.List;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.backends.headless.HeadlessApplication;
import com.badlogic.gdx.graphics.Color;
import com.hgames.core.Global;
import com.hgames.core.color.HColorCenter;
import com.hgames.core.command.Command;
import com.hgames.core.command.CommandParser;
import com.hgames.core.command.DisjunctiveParser;
import com.hgames.core.command.Parser;
import com.hgames.core.item.ItemWithRunics.ItemWithRunicKind;
import com.hgames.core.messages.Language;
import com.hgames.core.messages.english.EnglishMessages;
import com.hgames.core.title.HTitle;
import com.hgames.core.title.RVETitle;
import com.hgames.core.title.RVETitle.RVELevelIdentifier;
import com.hgames.gdx.closed.assets.HAssetManager;
import com.hgames.gdx.closed.color.ColorCenter;
import com.hgames.gdx.closed.messages.brief.BriefMessages;
import com.hgames.gdx.rng.GdxRNG;
import com.hgames.lib.Strings;
import com.hgames.lib.sum.Sum;
import com.hgames.manualgen.document.Document;

/**
 * @author smelC
 */
public class CommandModeManual extends Document {

	private final HTitle<RVELevelIdentifier> title;
	private final boolean ASCII = false;

	protected Application app;
	private ApplicationListener listener;

	protected HAssetManager assMan;

	protected BriefMessages briefs;
	protected HColorCenter<Color> hcc;

	public CommandModeManual(PrintStream output) {
		super(output);
	   	title = new RVETitle(false);

    	listener = new ApplicationAdapter() {};
    	app = new HeadlessApplication(listener);

    	assMan = new HAssetManager(ASCII);
    	briefs = (BriefMessages) assMan.getBriefMessages(Language.ENGLISH);
    	hcc = new ColorCenter(new GdxRNG(), null);
	}

	@Override
	public void build() {
		final String name = title.getName();
		output.append("% " + (name + "'s Command Mode") + lineSeparator());
		// addYaml(output, null);
		output.append(lineSeparator());
		output.append("# Introduction");
		output.append(lineSeparator());
		output.append(name + "'s _command mode_ concerns everything that can be entered after typing ':'. ");
		output.append(
				"It is a set of backdoors that are only available in alpha versions, to help testers test new stuff and progress faster in the game.");
		output.append(lineSeparator());
		output.append(lineSeparator());
		output.append(" This manual applies to " + name + " version " + Global.VERSION + ".");
		output.append(" For a quick glance, look for **bold** content: it shows commands ready to be entered.");
		output.append(lineSeparator());
		output.append(lineSeparator());
		output.append("# Command Mode");
		output.append(lineSeparator());

		final CommandParser commandParser = new CommandParser(title.getFoundry(), new EnglishMessages(briefs), "");

		final List<Parser> topLevelParsers = commandParser.getParsers();
		final int nbtl = topLevelParsers.size();
		output.append(lineSeparator() + "The command mode consists of " + nbtl + " top level command"
				+ Strings.plural(nbtl) + ":");
		output.append(lineSeparator());
		for (Parser parser : topLevelParsers) {
			output.append(lineSeparator());
			final String prefix = parser.getDiscriminatingPrefix();
			output.append("* :" + prefix);
		}

		output.append(lineSeparator() + lineSeparator());
		output.append("The purpose of each command is as follows:");
		output.append(lineSeparator());

		Parser gimme = null;
		Parser invoke = null;

		for (Parser parser : topLevelParsers) {
			output.append(lineSeparator());
			output.append("* ");
			final String prefix = parser.getDiscriminatingPrefix();
			output.append(prefix + ": ");
			output.append(parser.getHelp());
			if ("gimme".equals(prefix))
				gimme = parser;
			else if ("invoke".equals(prefix))
				invoke = parser;
		}

		if (gimme == null)
			throw new NullPointerException(":gimme parser not found");
		if (invoke == null)
			throw new NullPointerException(":invoke parser not found");

		output.append(lineSeparator());
		output.append(lineSeparator());
		output.append("We now detail the two commands that have a complex syntax: " + gimme.getDiscriminatingPrefix()
				+ " and " + invoke.getDiscriminatingPrefix() + ".");

		appendGimmeParserHelp(output, (DisjunctiveParser) gimme);
		appendInvokeParserHelp(output, invoke);
	}

	@SuppressWarnings("unused")
	private static void addYaml(StringBuilder output, /* @Nullable */ String title, /* @Nullable */ String abstract_) {
		output.append("---" + lineSeparator());
		if (title != null)
			output.append("title: " + title + lineSeparator());
		if (abstract_ != null)
			output.append("abstract: " + abstract_);
		output.append("---" + lineSeparator());
	}

	private void appendGimmeParserHelp(PrintStream output, DisjunctiveParser gimme) {
		output.append(lineSeparator());
		output.append(lineSeparator());
		final String gimmePrefix = gimme.getDiscriminatingPrefix();
		output.append("## The _" + gimmePrefix + "_ command");
		output.append(lineSeparator());
		output.append(lineSeparator());
		output.append("This command accepts the following suffixes (i.e. after \":" + gimmePrefix + "\"):");
		output.append(lineSeparator());
		final List<Parser> operands = gimme.getOperands();
		for (Parser operand : operands) {
			output.append(lineSeparator());
			final String operandPrefix = operand.getDiscriminatingPrefix();
			output.append("* \"" + operandPrefix + "\"");
			if (operand.parsesSuffix()) {
				final List<String> completions = operand.getCompletions();
				assert !completions.isEmpty();
				output.append(" This suffix can be followed by the following content:");
				output.append(lineSeparator());
				for (String completion : completions)
					output.append(lineSeparator() + "    * \"" + completion + "\"");
				output.append(lineSeparator());
				output.append(lineSeparator());
				output.append("    Here's an example of a full command using this entry: \"");
				output.append(cmd(":" + gimmePrefix + " " + operandPrefix + " " + completions.get(0)));
				output.append("\"");
			}
		}
		output.append(lineSeparator());
		output.append(lineSeparator());
		output.append("For items that support it (");
		final ItemWithRunicKind[] iwrs = ItemWithRunicKind.values();
		for (int i = 0; i < iwrs.length; i++) {
			final ItemWithRunicKind ik = iwrs[i];
			if (i == iwrs.length - 1)
				output.append(", and ");
			else if (0 < i)
				output.append(", ");
			output.append(ik.name().toLowerCase() + "s");
		}
		output.append("), commands can be suffixed by +n to obtain a boosted item. For example, type ");
		final String wExample = "great axe";
		final String boostExample = gimmePrefix + " weapon " + wExample + " +4";
		final Sum<Command, String> parsed = new CommandParser(title.getFoundry(), new EnglishMessages(briefs), boostExample).parse();
		if (!parsed.isLeft())
			throw new IllegalStateException("Example is wrong: " + parsed.getRight());
		output.append(cmd(":" + boostExample));
		output.append(" to obtain a +4 " + wExample + ".");
	}

	private static void appendInvokeParserHelp(PrintStream output, Parser invoke) {
		output.append(lineSeparator());
		output.append(lineSeparator());
		output.append("## The _invoke_ command");
		output.append(lineSeparator());
		output.append(lineSeparator());
		output.append("This command accepts the following suffixes (i.e. after \":invoke\"):");
		output.append(lineSeparator());
		for (String completion : invoke.getCompletions()) {
			output.append(lineSeparator());
			output.append("* " + completion);
		}
		output.append(lineSeparator());
		output.append(lineSeparator());
		output.append("The command can be suffixed with \"ally\" to invoke an ally, i.e. type "
				+ cmd(":invoke lich ally") + " to invoke an ally lich.");
	}

	private static String cmd(String s) {
		return "**" + s + "**";
	}
}
