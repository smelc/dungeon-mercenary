package com.hgames.manualgen;

import static java.lang.System.getProperty;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

import com.hgames.core.Global;
import com.hgames.lib.Arrays;
import com.hgames.lib.Strings;
import com.hgames.manualgen.document.cmdmode.CommandModeManual;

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
		final String result = "commands.md";
		final File file = new File(result);
		try (final OutputStream stream = new BufferedOutputStream(new FileOutputStream(file))) {
			new CommandModeManual(new PrintStream(stream)).build();
			System.out.println("Written " + getProperty("user.dir") + getProperty("file.separator") + file);
		}
		return result;
	}
}
