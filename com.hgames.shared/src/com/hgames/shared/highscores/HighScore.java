package com.hgames.shared.highscores;

import java.util.Comparator;

/**
 * @author smelC
 */
public interface HighScore {

	public int getScore();

	public /* @Nullable */ String getDate();

	/**
	 * @return The high score's rank, among this player's high scores.
	 */
	public int getLocalRank();

	/**
	 * @return The high score's rank, among all players' high scores. Or
	 *         anything negative if unavailable.
	 */
	public int getGlobalRank();

	/**
	 * @return The description of this highscore (killed by foo, escaped the
	 *         dungeon), or null if none.
	 */
	public /* @Nullable */ String getDescription();

	/**
	 * @return The seed of the game, if available.
	 */
	public /* @Nullable */ String getSeed();

	public void appendDiskLine(StringBuilder buf);

	/**
	 * @author smelC
	 */
	public static class Impl implements HighScore {

		protected final int score;
		protected final String date;
		protected final int local;
		protected final int global;
		protected final String desc;
		protected final String seed;

		// TODO CH Change param order (put desc after seed)
		public Impl(int score, /* @Nullable */ String date, int local, int global,
				/* @Nullable */ String desc, /* @Nullable */ String seed) {
			this.score = score;
			this.date = date;
			this.local = local;
			this.global = global;
			this.desc = desc;
			this.seed = seed;
		}

		public static final Comparator<HighScore> COMPARATOR = new Comparator<HighScore>() {
			@Override
			public int compare(HighScore o1, HighScore o2) {
				return Integer.compare(o1.getScore(), o2.getScore());
			}
		};

		@Override
		public int getScore() {
			return score;
		}

		@Override
		public String getDate() {
			return date;
		}

		@Override
		public int getLocalRank() {
			return local;
		}

		@Override
		public int getGlobalRank() {
			return global;
		}

		@Override
		public String getDescription() {
			return desc;
		}

		@Override
		public String getSeed() {
			return seed;
		}

		@Override
		public void appendDiskLine(StringBuilder buf) {
			buf.append(score);
			appendDiskLine0(buf, "seed", seed);
			appendDiskLine0(buf, "date", date);
			appendDiskLine0(buf, "desc", desc);
		}

		private void appendDiskLine0(StringBuilder buf, String key, String value) {
			if (value != null)
				buf.append(" " + key + "=\"" + value + "\"");
		}

		@Override
		public String toString() {
			final StringBuilder buf = new StringBuilder();
			buf.append("score:");
			buf.append(score);
			buf.append(" date:");
			buf.append(date == null ? "null" : date);
			buf.append(" local rank:");
			buf.append(local < 0 ? "?" : local);
			buf.append(" global rank:");
			buf.append(global < 0 ? "?" : local);
			buf.append(" description:");
			buf.append(desc == null ? "null" : desc);
			buf.append(" seed:");
			buf.append(seed == null ? "null" : seed);
			return buf.toString();
		}

	}
}
