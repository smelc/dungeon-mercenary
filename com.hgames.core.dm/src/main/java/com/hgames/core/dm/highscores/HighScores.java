package com.hgames.core.dm.highscores;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.hgames.core.dm.Global;
import com.hgames.core.dm.Tags;
import com.hgames.core.dm.Utils;
import com.hgames.core.dm.mutprimitive.MutableInt;

/**
 * @author smelC
 */
public interface HighScores {

	/**
	 * @return A list sorted by {@link HighScore#getLocalRank()}.
	 */
	public List<HighScore> getHighScores();

	/**
	 * @author smelC
	 */
	public static class Impl implements HighScores {

		protected final List<HighScore> scores;

		public Impl(List<HighScore> scores) {
			this.scores = scores;
		}

		@Override
		public List<HighScore> getHighScores() {
			return scores;
		}

		public static HighScores parse(String string) {
			final List<String> split = new ArrayList<>(32);
			Utils.split(string, System.getProperty("line.separator"), split);

			final int bound = split.size();
			final List<HighScore> result = new ArrayList<HighScore>(bound);

			for (int i = 0; i < bound; i++) {
				final String line = split.get(i);
				final HighScore hs = parseLine(i + 1, line);
				if (hs == null)
					Global.log(Tags.HIGHSCORES, "Unrecognized high score: " + hs, true);
				else {
					result.add(hs);
				}
			}

			Collections.sort(result, HighScore.Impl.COMPARATOR);

			return new HighScores.Impl(result);
		}

		public static String[] parseSeedAndDesc(String extraData, /* @Nullable */ String[] buf) {
			final String[] result = buf == null || buf.length < 2 ? new String[2] : buf;
			final MutableInt mint = MutableInt.create(0);
			if (extraData != null) {
				String value = getValue("seed", extraData, true, mint);
				/*
				 * So that we do not depend on the order; which is seed; desc
				 * but we wanna avoid depending on it anyway:
				 */
				mint.i = 0;
				if (value != null)
					result[0] = value;
				value = getValue("desc", extraData, true, mint);
				if (value != null)
					result[1] = value;
			}
			return result;
		}

		/**
		 * Expected format of the line:
		 * 
		 * <pre>
		 * highscore desc="blah"
		 * </pre>
		 * 
		 * {@code highscore} is an int. {@code blah} is a String.
		 */
		private static /* @Nullable */ HighScore parseLine(int rank, String line) {
			final int firstspace = line.indexOf(' ');
			final String scoreString = firstspace < 0 ? line : line.substring(0, firstspace);
			final int score;
			try {
				score = Integer.valueOf(scoreString);
			} catch (NumberFormatException nfe) {
				Global.log(Tags.HIGHSCORES, "Cannot parse highscore value: " + scoreString, nfe);
				return null;
			}
			/* The index in 'line' where parsing must continue */
			final MutableInt current = new MutableInt(
					firstspace < 0 || firstspace == line.length() - 1 ? -1 : firstspace + 1);
			String seed = null;
			String desc = null;
			String date = null;
			while (0 <= current.i) {
				assert current.i < line.length();
				while (line.charAt(current.i) == ' ')
					/* Eat spaces */
					current.i++;
				if (line.startsWith("desc", current.i)) {
					desc = getValue("desc", line, true, current);
				} else if (line.startsWith("seed", current.i)) {
					seed = getValue("seed", line, true, current);
				} else if (line.startsWith("date", current.i)) {
					date = getValue("date", line, true, current);
				} else
					break;
			}
			return new HighScore.Impl(score, date, rank, -1, desc, seed);
		}

		private static /* @Nullable */ String getValue(String key, String string, boolean quoted,
				MutableInt current) {
			final String prefix = key + "=" + (quoted ? "\"" : "");
			final int idx = string.indexOf(prefix, current.i);
			if (idx < 0) {
				/* Recall invalidity */
				current.i = -1;
				return null;
			}
			final int plen = prefix.length();
			final int end = string.indexOf(quoted ? "\"" : " ", current.i + plen);
			if (end < 0) {
				if (quoted) {
					Global.log(Tags.HIGHSCORES, "Cannot find ending quote in " + string, true);
					current.i = -1;
					return null;
				} else {
					/* End of String is the value */
					final String result = string.substring(current.i + plen);
					current.i = -1;
					return result;
				}
			} else {
				final String result = string.substring(current.i + plen, end);
				if (end == string.length() - 1)
					/* There isn't more data */
					current.i = -1;
				else
					current.i = end + 1;
				return result;
			}
		}
	}

}
