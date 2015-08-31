package com.hgames.shared.panels;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;

import org.eclipse.jdt.annotation.Nullable;

import squidpony.squidgrid.gui.SquidPanel;

import com.hgames.shared.Strings;

/**
 * A panel that provides facilities to write Strings to it. This panel is
 * designed in the spirit of brogue's top-level info area i.e. eldest messages
 * erase oldest messages.
 * 
 * @author Clément Hurlin
 */
public class InfoPanel {

	protected final SquidPanel backer;

	protected final LinkedList<Line> shown;

	protected int nextID = 0;

	/**
	 * {@code true} if a modification was done since the last call to
	 * {@link #refresh()}.
	 */
	protected boolean needsRefresh = false;

	/**
	 * @param backer
	 *            The panel to which {@code this} will rely on. Its height
	 *            determines the number of lines that {@code this} provides.
	 * 
	 *            <p>
	 *            {@code backer}'s default foreground color is used for
	 *            {@code this}.
	 *            </p>
	 */
	public InfoPanel(SquidPanel backer) {
		this.backer = backer;
		// this.nextFree = 0;
		this.shown = new LinkedList<>();
	}

	/**
	 * Writes {@code s} in {@code this}, possibly erasing previous content,
	 * making the eldest entry (in terms of {@link #pop()}.
	 * 
	 * @param s
	 * @return Whether something was written.
	 */
	public boolean write(String s, @Nullable Color c) {
		final int height = getHeight();

		final List<String> lines = wrap(s);
		final int requested = lines.size();

		if (height < requested) {
			System.err.println(String.format(
					"Cannot write message needing %d lines in info panel with %d lines: %s", requested,
					height, s));
			return false;
		}

		if (shown.size() + requested <= height) {
			/* Concatenate to current content */
			write(lines, c);
			return true;
		}

		if (shown.isEmpty())
			/* Nothing shown, weird */
			return false;

		/* The number of lines that need to be cleared */
		int rmed = 0;

		while (!shown.isEmpty()) {
			final int r = removeFirstShown();
			if (r == 0)
				/* Cannot make more space */
				return false;
			rmed += r;
			if (requested <= rmed) {
				/* There's space now */
				write(lines, c);
				return true;
			}
		}

		return false;
	}

	/**
	 * Redraws this panel, if required.
	 */
	public void refresh() {
		if (!needsRefresh)
			return;

		/* Erase existing content */
		clearAll();

		final Color default_ = backer.getForeground();

		int y = 0;
		for (Line line : shown) {
			final Color c = line.color == null ? default_ : line.color;
			backer.put(0, y, line.content, c);
			y++;
		}

		backer.refresh();
		needsRefresh = false;
	}

	/**
	 * Write {@code lines}, assigning a new identifier to them.
	 * 
	 * @param lines
	 */
	protected void write(Collection<String> lines, @Nullable Color color) {
		if (lines.isEmpty())
			return;

		needsRefresh |= true;

		final int id = getFreshID();
		for (String line : lines)
			shown.add(new Line(line, id, color));
	}

	/**
	 * Removes the first group of lines that have the same id.
	 * 
	 * @return The number of lines removed ({@code 0} if none).
	 */
	protected int removeFirstShown() {
		if (shown.isEmpty())
			return 0;

		needsRefresh |= true;

		final Iterator<Line> it = shown.iterator();
		final Line fst = it.next();
		int rmed = 0;
		it.remove();
		rmed++;
		while (it.hasNext()) {
			final Line next = it.next();
			if (next.id == fst.id) {
				it.remove();
				rmed++;
			}
		}
		return rmed;
	}

	protected int getFreshID() {
		return nextID++;
	}

	protected int getWidth() {
		return backer.gridWidth();
	}

	protected int getHeight() {
		return backer.gridHeight();
	}

	protected List<String> wrap(String s) {
		final int width = getWidth();
		final List<String> result = new ArrayList<>();
		StringBuilder buf = new StringBuilder();
		String remaining = s;
		while (!remaining.isEmpty()) {
			final String w = firstWord(remaining);
			final boolean needSpace;
			if (buf.length() + w.length() < width) {
				/* Can add to current line */
				buf.append(w);
				needSpace = true;
			} else {
				/* Need new line */
				/* Flush line */
				result.add(buf.toString());
				/* Go to new line */
				buf = new StringBuilder();
				buf.append(w);
				needSpace = false;
			}
			remaining = restAfterFirstWord(remaining);
			if (needSpace && !remaining.isEmpty())
				buf.append(" ");
		}
		final String rest = buf.toString();
		if (!rest.isEmpty())
			/* Flush last line */
			result.add(rest);
		return result;
	}

	protected void clearAll() {
		final int width = getWidth();
		final int height = getHeight();
		for (int x = 0; x < width; x++) {
			for (int y = 0; y < height; y++)
				backer.clear(x, y);
		}
	}

	private String firstWord(String s) {
		int i = firstWSChar(s);
		return i == -1 ? s : s.substring(0, i);
	}

	private String restAfterFirstWord(String s) {
		int i = firstWSChar(s);
		final int len = s.length();
		return (i == -1 || i == s.length() - 1) ? "" : s.substring(i + 1, len);
	}

	/**
	 * @param s
	 * @return The index of {@code s}' first
	 *         {@link Character#isWhitespace(char)} character.
	 */
	private int firstWSChar(String s) {
		final int len = s.length();
		for (int i = 0; i < len; i++) {
			if (Character.isWhitespace(s.charAt(i)))
				return i;
		}
		return -1;
	}

	@Override
	public String toString() {
		final StringBuilder result = new StringBuilder();
		final Iterator<Line> it = shown.iterator();
		while (it.hasNext()) {
			result.append(it.next());
			if (it.hasNext())
				result.append(Strings.EOL);
		}
		return result.toString();
	}

	/* **************************************************************************************************** */

	/**
	 * @author Clément Hurlin
	 */
	private static class Line {

		final String content;

		/**
		 * The pid of this line. Multiple lines share the same pid if they come
		 * from an entry that was wrapped. Used to clear them all together.
		 */
		final int id;

		/** The color with which to write {@link #content}. */
		final Color color;

		Line(String content, int id, @Nullable Color color) {
			this.content = content;
			this.id = id;
			this.color = color;
		}

		@Override
		public String toString() {
			return content;
		}

	}
}
