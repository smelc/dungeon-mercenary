package com.hgames.shared.panel;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;
import java.util.NoSuchElementException;

import org.eclipse.jdt.annotation.Nullable;

import com.hgames.shared.Strings;
import com.hgames.shared.Utils;
import com.hgames.shared.color.HColorCenter;

import squidpony.panel.ISquidPanel;

/**
 * A panel that provides facilities to write Strings to it. This panel is
 * designed in the spirit of brogue's top-level info area i.e. eldest messages
 * erase oldest messages.
 * 
 * @author Clément Hurlin
 */
public abstract class AbstractInfoPanel<T> {

	protected final HColorCenter<T> icf;
	protected final ISquidPanel<T> backer;

	/*
	 * In this list, the first element is the oldest one; i.e. the one displayed
	 * at the top of the panel.
	 */
	protected final LinkedList<Line<T>> shown;

	private int nextID = 0;

	/**
	 * {@code true} if a modification was done since the last call to
	 * {@link #refresh()}.
	 */
	protected boolean needsRefresh = false;

	/**
	 * @param colorCenter
	 * @param backer
	 *            The panel to which {@code this} will rely on. Its height
	 *            determines the number of lines that {@code this} provides.
	 * 
	 *            <p>
	 *            {@code backer}'s default foreground color is used for
	 *            {@code this}.
	 *            </p>
	 */
	protected AbstractInfoPanel(HColorCenter<T> colorCenter, ISquidPanel<T> backer) {
		this.icf = colorCenter;
		this.backer = backer;
		this.shown = new LinkedList<>();
	}

	/**
	 * A convenience method that does {@code write(s, null)}, i.e. that writes
	 * {@code s} to {@code this}, using the default color.
	 * 
	 * @param s
	 * @return Whether something was written.
	 */
	public boolean write(String s) {
		return write(s, null);
	}

	/**
	 * Writes {@code s} in {@code this}, possibly erasing previous content,
	 * making the eldest entry.
	 * 
	 * @param s
	 * @param c
	 *            The color to use, or {@code null} to use the default.
	 * @return Whether something was written.
	 */
	public boolean write(String s, @Nullable T c) {
		if (s.isEmpty())
			/* Dumb but hey */
			return false;

		final int height = getHeight();

		final List<String> lines = wrap(s);
		/* Holds because we ruled out 's == ""' above */
		assert !lines.isEmpty();

		final int requested = lines.size();

		if (height < requested) {
			System.err.println(
					String.format("Cannot write message needing %d lines in info panel with %d lines: %s",
							requested, height, s));
			return false;
		}

		if (!shown.isEmpty()) {
			/* Check if last text shown is similar to the new text */
			final List<Line<T>> last = Utils.getLast(batchIterator());
			final int sz = lines.size();
			if (sz == last.size()) {
				boolean similar = true;
				for (int i = 0; i < sz; i++) {
					similar &= lines.get(i).equals(last.get(i).getRawContent());
					if (!similar)
						break;
				}

				if (similar) {
					last.get(sz - 1).repeats++;

					/*
					 * Because we changed #repeats, the displayed content
					 * changes.
					 */
					needsRefresh |= true;

					return true;
				}
			}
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

		clearAll();

		reput();
	}

	/**
	 * Writes {@code this} to screen.
	 */
	public void reput() {
		/* Erase existing content */
		clearAll();

		int y = 0;
		final Iterator<List<Line<T>>> it = batchIterator();
		while (it.hasNext()) {
			final List<Line<T>> batch = it.next();
			assert !batch.isEmpty();
			final Line<T> fst = batch.get(0);
			final T c = it.hasNext() ? fst.faded : fst.color;
			for (Line<T> l : batch) {
				squidClearLine(y);
				backer.put(0, y++, l.getContent(), c);
			}
		}

		backer.refresh();
		needsRefresh = false;
	}

	/**
	 * @param other
	 */
	public void copyFrom(AbstractInfoPanel<T> other) {
		if (other.shown.isEmpty())
			return;

		if (!shown.isEmpty())
			throw new IllegalStateException(
					"Copying into an info panel makes sense only for a pristine panel");

		final List<List<Line<T>>> copy = Utils.newArrayList(other.batchIterator());
		final int width = backer.gridWidth();
		for (int j = copy.size() - 1; 0 <= j; j--) {
			final List<Line<T>> previous = copy.get(j);
			if (previous.isEmpty())
				continue;
			boolean putable = true;
			for (Line<T> line : previous) {
				if (line.getContent().length() <= width)
					continue;
				else {
					putable = false;
					break;
				}
			}
			if (!putable)
				break;

			final int id = getFreshID();
			final int bound = previous.size();
			for (int i = bound - 1; 0 <= i; i--)
				/*
				 * We add first, because we iterate over 'other' from its
				 * earliest entry to its oldest one
				 */
				shown.addFirst(previous.get(i).clone(id));
		}

		needsRefresh = !shown.isEmpty();
	}

	/**
	 * Deletes any content written to the screen by {@code this}.
	 */
	public abstract void clearAll();

	public void squidClearLine(int y) {
		final int width = getWidth();
		for (int x = 0; x < width; x++)
			backer.clear(x, y);
	}

	/**
	 * Clear all characters written so far. This method is needed to avoid that
	 * (in a two lines panel); write {@code blahfoo} followed by
	 * {@code write true} yields:
	 * 
	 * <pre>
	 * blahfoo
	 * trucfoo <- because trailing content of first previous line wasn't deleted.
	 * </pre>
	 */
	public void squidClear() {
		for (int x = 0; x < getWidth(); x++)
			for (int y = 0; y < getHeight(); y++)
				backer.clear(x, y);
	}

	/**
	 * Write {@code lines}, assigning a new identifier to them.
	 * 
	 * @param lines
	 * @param color
	 *            The color to use, or {@code null} to use the default.
	 */
	protected void write(Collection<String> lines, @Nullable T color) {
		if (lines.isEmpty())
			return;

		needsRefresh |= true;

		final int id = getFreshID();
		final T c = color == null ? backer.getDefaultForegroundColor() : color;
		for (String line : lines)
			shown.add(new Line<T>(this, line, id, c, getFading()));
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

		final Iterator<Line<T>> it = shown.iterator();
		final Line<T> fst = it.next();
		int rmed = 0;
		squidClearLine(rmed);
		it.remove();
		rmed++;
		while (it.hasNext()) {
			final Line<T> next = it.next();
			if (next.id == fst.id) {
				squidClearLine(rmed);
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

	protected int getFading() {
		return 164;
	}

	protected List<String> wrap(String s) {
		final int width = getWidth();
		final List<String> result = new ArrayList<>();
		StringBuilder buf = new StringBuilder();
		String remaining = s;
		while (!remaining.isEmpty()) {
			final String w = firstWord(remaining);
			if (buf.length() + w.length() < width) {
				/* Can add to current line */
				buf.append(w);
			} else {
				/* Need new line */
				/* Flush line */
				result.add(buf.toString());
				/* Go to new line */
				buf = new StringBuilder();
				buf.append(w);
			}
			remaining = restAfterFirstWord(remaining);
			if (!remaining.isEmpty())
				buf.append(" ");
		}
		final String rest = buf.toString();
		if (!rest.isEmpty())
			/* Flush last line */
			result.add(rest);
		return result;
	}

	/**
	 * @return An {@link Iterator} that returns lines with the same
	 *         {@line Line#id} together;
	 */
	protected Iterator<List<Line<T>>> batchIterator() {
		final ListIterator<Line<T>> backingIt = shown.listIterator();
		return new Iterator<List<Line<T>>>() {

			@Override
			public boolean hasNext() {
				return backingIt.hasNext();
			}

			@Override
			public List<Line<T>> next() {
				if (!backingIt.hasNext())
					throw new NoSuchElementException();

				final List<Line<T>> result = new ArrayList<>(2);
				final Line<T> fst = backingIt.next();
				result.add(fst);
				final int id = fst.id;

				while (backingIt.hasNext()) {
					final Line<T> next = backingIt.next();
					if (next.id == id)
						result.add(next);
					else {
						/* Revert call to 'next()' */
						backingIt.previous();
						break;
					}
				}
				return result;
			}

			@Override
			public void remove() {
				throw new UnsupportedOperationException();
			}
		};
	}

	protected @Nullable T blackify(@Nullable T color, int fading) {
		if (color == null)
			return null;
		else {
			int decrease = fading;
			final int r = icf.getRed(color);
			final int b = icf.getBlue(color);
			final int g = icf.getGreen(color);
			decrease = Math.min(fading, r);
			decrease = Math.min(fading, g);
			decrease = Math.min(fading, b);
			return icf.get(r - decrease, b - decrease, g - decrease, icf.getAlpha(color));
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
		final Iterator<? extends Line<?>> it = shown.iterator();
		while (it.hasNext()) {
			result.append(it.next());
			if (it.hasNext())
				result.append(Strings.EOL);
		}
		return result.toString();
	}

	/**
	 * @author Clément Hurlin
	 */
	private static class Line<T> {

		private final String content;

		/**
		 * The pid of this line. Multiple lines share the same pid if they come
		 * from an entry that was wrapped. Used to clear them all together.
		 */
		final int id;

		/**
		 * The color with which to write {@link #content} when it is the current
		 * message
		 */
		final T color;

		/**
		 * The color with which to write {@link #content} when it has been
		 * superseded by a newer message
		 */
		final T faded;

		int repeats;

		Line(AbstractInfoPanel<T> aip, String content, int id, T color, int fading) {
			this.content = content;
			this.id = id;
			this.color = color;
			this.faded = aip.blackify(color, fading);
			repeats = 1;
		}

		private Line(String content, int id, T color, T faded, int repeats) {
			this.content = content;
			this.id = id;
			this.color = color;
			this.faded = faded;
			this.repeats = repeats;
		}

		String getRawContent() {
			return content;
		}

		String getContent() {
			if (repeats == 1)
				return content;
			else
				return content + " (x" + repeats + ")";
		}

		protected Line<T> clone(int newID) {
			return new Line<T>(content, newID, color, faded, repeats);
		}

		@Override
		public String toString() {
			return getContent();
		}

	}
}
