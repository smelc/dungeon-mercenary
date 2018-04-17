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
import com.hgames.manualgen.document.Document;
import com.hgames.manualgen.document.DocumentKind;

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
		for (DocumentKind dkind : DocumentKind.values()) {
			final String markdown = dkind.getFilename() + ".md";
			writeManual(dkind, markdown);
			compileMarkdown(args, markdown);
		}
	}

	private static void compileMarkdown(String[] args, String markdown) throws IOException {
		if (!Arrays.contains(args, "--pandoc", false))
			return;
		String pdfFile = 0 < markdown.lastIndexOf('.') ? markdown.substring(0, markdown.lastIndexOf('.')) : markdown;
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

	private static void writeManual(DocumentKind dkind, String filename) throws FileNotFoundException, IOException {
		final File file = new File(filename);
		try (final OutputStream stream = new BufferedOutputStream(new FileOutputStream(file))) {
			final PrintStream pstream = new PrintStream(stream);
			final Document document = dkind.create(pstream);
			document.build();
			stream.flush();
			System.out.println("Written " + getProperty("user.dir") + getProperty("file.separator") + file);
		}
	}

}
