package com.hgames.manualgen.document;

import java.io.PrintStream;

/**
 * A document being built.
 * 
 * @author smelC
 */
public abstract class Document {

	protected final PrintStream output;

	public Document(PrintStream output) {
		this.output = output;
	}

	public abstract void build();

}
