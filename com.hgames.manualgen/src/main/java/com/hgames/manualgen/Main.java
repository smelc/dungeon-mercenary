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

import com.hgames.core.command.CommandParser;
import com.hgames.core.command.Parser;
import com.hgames.core.messages.english.EnglishMessages;
import com.hgames.core.monster.MKind;
import com.hgames.lib.Arrays;
import com.hgames.lib.Strings;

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
		final String markdown = write();
		if (Arrays.contains(args, "--pandoc", false)) {
			final String pdfFile = markdown.endsWith(".md") ? markdown.substring(0, markdown.length() - 2) + "pdf"
					: markdown + ".pdf";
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
				final String outputPath = getProperty("user.dir") + getProperty("file.separator") + markdown;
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

	private static String write() throws FileNotFoundException, IOException {
		final StringBuilder output = new StringBuilder();
		output.append("% Dungeon Mercenary's Command Mode" + lineSeparator());
		output.append(lineSeparator());
		output.append("Dungeon Mercenary's _command mode_ concerns everything that can be entered after typing ':'. ");
		output.append(
				"It is a set of backdoors that are only available in alpha versions, to help testers test new stuff and progress faster in the game.");
		output.append(lineSeparator());

		final CommandParser parser = new CommandParser("");

		final List<Parser> topLevel = parser.getParsers();
		final int nbtl = topLevel.size();
		output.append(lineSeparator() + "The command mode consists of " + nbtl + " top level command"
				+ Strings.plural(nbtl) + ":");
		output.append(lineSeparator());
		for (Parser tl : topLevel) {
			output.append(lineSeparator());
			final String prefix = tl.getDiscriminatingPrefix();
			output.append("* :" + prefix);
		}

		output.append(lineSeparator() + lineSeparator());
		output.append("The purpose of each command is as follows:");
		output.append(lineSeparator());

		for (Parser tl : topLevel) {
			output.append(lineSeparator());
			output.append("* ");
			output.append(tl.getDiscriminatingPrefix() + ": ");
			output.append(tl.getHelp());
		}

		appendInvokeParserHelp(output);

		final String result = "commands.md";
		final File file = new File(result);
		try (final OutputStream stream = new BufferedOutputStream(new FileOutputStream(file))) {
			stream.write(output.toString().getBytes());
			System.out.println("Written " + getProperty("user.dir") + getProperty("file.separator") + file);
		}
		return result;
	}

	private static void appendInvokeParserHelp(StringBuilder output) {
		output.append(lineSeparator());
		output.append(lineSeparator());
		output.append("# The _invoke_ command");
		output.append(lineSeparator());
		output.append("This command accepts the following suffixes (i.e. after \":invoke \"):");
		output.append(lineSeparator());
		final EnglishMessages msgs = new EnglishMessages();
		for (MKind mkind : MKind.values()) {
			if (mkind == MKind.PLAYER)
				continue;
			output.append(lineSeparator());
			output.append("* " + CommandParser.presentMonsterKind(msgs, mkind));
		}
		output.append(lineSeparator());
		output.append(lineSeparator());
		output.append("The command can be suffixed with **ally** to invoke an ally, i.e. type \":invoke "
				+ CommandParser.presentMonsterKind(msgs, MKind.LICH) + " ally\" to invoke an ally lich.");
	}

}
