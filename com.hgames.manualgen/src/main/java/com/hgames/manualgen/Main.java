package com.hgames.manualgen;

import static java.lang.System.getProperty;
import static java.lang.System.lineSeparator;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;

import com.hgames.core.Global;
import com.hgames.core.command.Command;
import com.hgames.core.command.CommandParser;
import com.hgames.core.command.DisjunctiveParser;
import com.hgames.core.command.Parser;
import com.hgames.core.item.ItemWithRunics.ItemWithRunicKind;
import com.hgames.core.messages.english.EnglishMessages;
import com.hgames.core.monster.MKind;
import com.hgames.lib.Arrays;
import com.hgames.lib.Strings;
import com.hgames.lib.sum.Sum;

/**
 * @author smelC
 */
public class Main {

	public static void main(String[] args) {
		try {
			main0(args);
			System.exit(0);
		} catch (Throwable t) {
			t.printStackTrace();
			System.exit(1);
		}
	}

	private static void main0(String[] args) throws FileNotFoundException, IOException {
		final String markdown = writeCommandModeManual();
		if (Arrays.contains(args, "--pandoc", false)) {
			String pdfFile = 0 < markdown.lastIndexOf('.') ? markdown.substring(0, markdown.lastIndexOf('.'))
					: markdown;
			pdfFile += "-" + Global.VERSION;
			pdfFile += ".pdf";
			final List<String> cmd = new ArrayList<String>();
			cmd.add("pandoc");
			cmd.add(markdown);
			cmd.add("-o");
			cmd.add(pdfFile);
			final ProcessBuilder pbuilder = new ProcessBuilder(cmd);
			System.out.println("Executing " + Strings.join(cmd, " "));
			final Process process = pbuilder.start();
			try {
				final int rc = process.waitFor();
				final String outputPath = getProperty("user.dir") + getProperty("file.separator") + pdfFile;
				if (rc == 0)
					System.out.println(outputPath + " successfully generated");
				else
					System.err.println(outputPath + " could not be generated. " + markdown
							+ " is likely invalid (this is a bug of this program).");
			} catch (InterruptedException e) {
				System.err.println("pandoc process was interrupted");
			}
		}
	}

	private static String writeCommandModeManual() throws FileNotFoundException, IOException {
		final StringBuilder output = new StringBuilder();
		final String title = "Dungeon Mercenary's Command Mode";
		output.append("% " + title + lineSeparator());
		// addYaml(output, null);
		output.append(lineSeparator());
		output.append("# Introduction");
		output.append(lineSeparator());
		output.append("Dungeon Mercenary's _command mode_ concerns everything that can be entered after typing ':'. ");
		output.append(
				"It is a set of backdoors that are only available in alpha versions, to help testers test new stuff and progress faster in the game.");
		output.append(lineSeparator());
		output.append(lineSeparator());
		output.append(" This manual applies to Dungeon Mercenary version " + Global.VERSION + ".");
		output.append(" For a quick glance, look for **bold** content: it shows commands ready to be entered.");
		output.append(lineSeparator());
		output.append(lineSeparator());
		output.append("# Command Mode");
		output.append(lineSeparator());

		final CommandParser commandParser = new CommandParser("");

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

		final String result = "commands.md";
		final File file = new File(result);
		try (final OutputStream stream = new BufferedOutputStream(new FileOutputStream(file))) {
			stream.write(output.toString().getBytes());
			System.out.println("Written " + getProperty("user.dir") + getProperty("file.separator") + file);
		}
		return result;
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

	private static void appendGimmeParserHelp(StringBuilder output, DisjunctiveParser gimme) {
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
		final Sum<Command, String> parsed = new CommandParser(boostExample).parse();
		if (!parsed.isLeft())
			throw new IllegalStateException("Example is wrong: " + parsed.getRight());
		output.append(cmd(":" + boostExample));
		output.append(" to obtain a +4 " + wExample + ".");
	}

	private static void appendInvokeParserHelp(StringBuilder output, Parser invoke) {
		output.append(lineSeparator());
		output.append(lineSeparator());
		output.append("## The _invoke_ command");
		output.append(lineSeparator());
		output.append(lineSeparator());
		output.append("This command accepts the following suffixes (i.e. after \":invoke\"):");
		output.append(lineSeparator());
		final EnglishMessages msgs = new EnglishMessages();
		for (String completion : invoke.getCompletions()) {
			output.append(lineSeparator());
			output.append("* " + completion);
		}
		output.append(lineSeparator());
		output.append(lineSeparator());
		output.append("The command can be suffixed with \"ally\" to invoke an ally, i.e. type "
				+ cmd(":invoke " + CommandParser.presentMonsterKindInInvoke(msgs, MKind.LICH) + " ally")
				+ " to invoke an ally lich.");
	}

	private static String cmd(String s) {
		return "**" + s + "**";
	}
}
