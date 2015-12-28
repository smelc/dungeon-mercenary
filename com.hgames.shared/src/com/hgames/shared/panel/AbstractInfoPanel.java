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

import squidpony.panel.IColoredString;
import squidpony.panel.ICombinedPanel;

/**
 * A panel that provides facilities to write Strings to it. This panel is
 * designed in the spirit of brogue's top-level info area i.e. eldest messages
 * erase oldest messages.
 * 
 * @author Clément Hurlin
 */
public abstract class AbstractInfoPanel<T> {

	protected final HColorCenter<T> hcc;
	protected final ICombinedPanel<T> backer;

	/*
	 * In this list, the first element is the oldest one; i.e. the one displayed
	 * at the top of the panel.
	 */
	protected final LinkedList<Line<T>> shown;

	private int nextID = 0;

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
	protected AbstractInfoPanel(HColorCenter<T> colorCenter, ICombinedPanel<T> backer) {
		this.hcc = colorCenter;
		this.backer = backer;
		this.shown = new LinkedList<>();
	}

	/**
	 * @param s
	 * @return Whether something changed.
	 */
	public boolean write(IColoredString<T> s) {
		if (s.isEmpty())
			/* Dumb but hey */
			return false;

		final int height = getHeight();

		final List<IColoredString<T>> lines = s.wrap(getWidth());
		/* Holds because we ruled out 's == ""' above */
		assert !lines.isEmpty();

		final int requested = lines.size();

		if (height < requested) {
			System.err.println("Cannot write message needing " + requested + " lines in info panel with "
					+ height + " lines: " + s);
			return false;
		}

		if (!shown.isEmpty()) {
			/* Check if last text shown is similar to the new text */
			final List<Line<T>> last = Utils.getLast(batchIterator());
			final int sz = lines.size();
			if (sz == last.size()) {
				boolean similar = true;
				for (int i = 0; i < sz; i++) {
					similar &= lines.get(i).present().equals(last.get(i).getRawContent());
					if (!similar)
						break;
				}

				if (similar) {
					last.get(sz - 1).repeats++;

					return true;
				}
			}
		}

		if (shown.size() + requested <= height) {
			/* Concatenate to current content */
			write0(lines);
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
				write0(lines);
				return true;
			}
		}

		return false;
	}

	/**
	 * Puts {@code this} in display structures.
	 */
	public void put() {
		/* Erase existing content */
		// clearAll();

		final int width = getWidth();
		final T black = hcc.getBlack();

		int y = 0;
		final Iterator<List<Line<T>>> it = batchIterator();
		while (it.hasNext()) {
			final List<Line<T>> batch = it.next();
			assert !batch.isEmpty();
			final boolean blackify = it.hasNext();
			for (Line<T> l : batch) {
				// squidClearLine(y);
				final IColoredString<T> display = blackify ? blackify(l.getContent()) : l.getContent();
				final int start = display.length();
				backer.put(0, y, black, display);
				/* And then clear the rest, to erase any previous message */
				for (int x = start; x < width; x++) {
					backer.putBG(x, y, black);
					backer.putFG(x, y, ' ', black);
				}
				y++;
			}
		}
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
		final int width = getWidth();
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
	}

	public void squidClearLine(int y) {
		final int width = getWidth();
		final T black = hcc.getBlack();
		for (int x = 0; x < width; x++)
			backer.put(x, y, ' ', black, black);
	}

	/**
	 * Write {@code lines}, assigning a new identifier to them.
	 * 
	 * @param lines
	 */
	protected void write0(Collection<IColoredString<T>> lines) {
		if (lines.isEmpty())
			return;

		final int id = getFreshID();
		for (IColoredString<T> line : lines)
			shown.add(new Line<T>(line, id));
	}

	/**
	 * Removes the first group of lines that have the same id.
	 * 
	 * @return The number of lines removed ({@code 0} if none).
	 */
	protected int removeFirstShown() {
		if (shown.isEmpty())
			return 0;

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

	protected abstract int getWidth();

	protected abstract int getHeight();

	protected int getFading() {
		return 164;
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

	protected IColoredString<T> blackify(IColoredString<T> ics) {
		final IColoredString<T> result = IColoredString.Impl.create();
		for (IColoredString.Impl.Bucket<T> bucket : ics) {
			final T t = bucket.getColor();
			final String text = bucket.getText();
			result.append(text, t == null ? null : blackify(t, 50));
		}
		return result;
	}

	protected @Nullable T blackify(@Nullable T color, int fading) {
		if (color == null)
			return null;
		else {
			int decrease = fading;
			final int r = hcc.getRed(color);
			final int g = hcc.getGreen(color);
			final int b = hcc.getBlue(color);
			decrease = Math.min(fading, r);
			decrease = Math.min(decrease, Math.min(fading, g));
			decrease = Math.min(decrease, Math.min(fading, b));
			return hcc.get(r - decrease, b - decrease, g - decrease, hcc.getAlpha(color));
		}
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

		/**
		 * Do not access me directly from outside, you'd miss {@link #repeats}.
		 */
		private final IColoredString<T> content;

		/**
		 * The pid of this line. Multiple lines share the same pid if they come
		 * from an entry that was wrapped. Used to clear them all together.
		 */
		final int id;

		int repeats;

		Line(IColoredString<T> content, int id) {
			this(content, id, 1);
		}

		private Line(IColoredString<T> content, int id, int repeats) {
			this.content = content;
			this.id = id;
			this.repeats = repeats;
		}

		String getRawContent() {
			return content.present();
		}

		IColoredString<T> getContent() {
			if (repeats == 1)
				return content;
			else {
				final IColoredString<T> result = IColoredString.Impl.create();
				result.append(content);
				result.append(" (x" + repeats + ")", null);
				return result;
			}
		}

		protected Line<T> clone(int newID) {
			return new Line<T>(content, newID, repeats);
		}

		@Override
		public String toString() {
			return getRawContent();
		}

	}
}
