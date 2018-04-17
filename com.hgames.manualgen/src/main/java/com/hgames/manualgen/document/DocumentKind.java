package com.hgames.manualgen.document;

import java.io.PrintStream;

import com.hgames.lib.Exceptions;
import com.hgames.manualgen.document.cmdmode.CommandModeManual;

/**
 * @author smelC
 *
 */
public enum DocumentKind {
	COMMAND_MODE;

	public Document create(PrintStream stream) {
		switch (this) {
		case COMMAND_MODE:
			return new CommandModeManual(stream);
		}
		throw Exceptions.newUnmatchedISE(this);
	}

	public String getFilename() {
		switch (this) {
		case COMMAND_MODE:
			return "commands";
		}
		throw Exceptions.newUnmatchedISE(this);
	}
}
