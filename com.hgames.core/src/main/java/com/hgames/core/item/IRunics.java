package com.hgames.core.item;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

import com.hgames.core.Global;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.lib.collection.multiset.EnumMultiset;
import com.hgames.rhogue.Tags;

/**
 * @author smelC
 */
public interface IRunics extends Serializable {

	/**
	 * @return The {@link IRunic runics} on this weapon. A runic kind appears at
	 *         most once in this list.
	 */
	public EnumMap<RunicKind, IRunic> getRunics();

	public IRunics add(EnumMultiset<RunicKind> runics);

	public IRunics addRunics(IRunics others);

	/**
	 * @param r
	 * @param variation
	 * @return A variant of {@code this} where the level of {@code r} has been
	 *         changed by {@code variation}.
	 */
	public IRunics addToKind(RunicKind r, int variation);

	/** @return Whether this contains a non {@link RunicKind#VANILLA} runics whose level is not 0 */
	public boolean hasBrandedKind();

	/**
	 * @param r
	 * @return A variant of {@code this} where the runic with kind
	 *         {@code r.getRunicKind()} has been replaced by {@code r}; or set if
	 *         there is no such runic.
	 */
	public IRunics replaceRunicByKind(IRunic r);

	/**
	 * @return The vanilla runic, if any.
	 */
	public/* @Nullable */IRunic getVanillaRunic();

	public Iterable<IRunic> getNonVanillaRunics();

	public List<IRunic> getNonVanillaRunics_();

	/**
	 * @param includeVanilla
	 * @return The list of runic of {@code this}, in a stable order.
	 */
	public List<IRunic> getOrderedRunics(boolean includeVanilla);

	public IRunic getRunic(RunicKind rk);

	public int getLevel(RunicKind rk);

	/**
	 * @param rk
	 * @return Whether {@code this} contains a runic of kind {@code rk} with a
	 *         non-zero level.
	 */
	public boolean hasKind(IRunic.RunicKind rk);

	/**
	 * @return {@code true} if {@code this} only contains level zero runics.
	 */
	public boolean isEmpty();

	/**
	 * @return If {@code this} contains a {@link IRunic} whose level is strictly
	 *         positive.
	 */
	public boolean hasPositiveRunic();

	public IRunics deepClone();

	@Override
	public boolean equals(Object other);

	@Override
	public int hashCode();

	/**
	 * @author smelC
	 */
	public static class Impl implements IRunics {

		protected final EnumMap<RunicKind, IRunic> runics;

		private static final long serialVersionUID = 8820543100343564200L;

		/**
		 * @param runics
		 *            A list of runics, that can contain twice the same runic kind (in
		 *            which case the runics are summed).
		 */
		public Impl(Collection<? extends IRunic> runics) {
			this.runics = new EnumMap<RunicKind, IRunic>(RunicKind.class);

			if (runics != null) {
				for (IRunic toPut : runics) {
					if (toPut == null) {
						Global.errLog(Tags.GAME, "Ooops seen a null runic. Skipping it.");
						continue;
					}
					final RunicKind k = toPut.getRunicKind();
					final IRunic inThere = this.runics.get(k);
					if (inThere == null)
						/* Put entry */
						this.runics.put(k, toPut);
					else
						/* Update entry */
						this.runics.put(k, new IRunic.Impl(toPut.getLevel() + inThere.getLevel(), k));

				}
			}
		}

		public Impl(EnumMultiset<RunicKind> mset) {
			this.runics = mset == null ? null : new EnumMap<RunicKind, IRunic>(RunicKind.class);
			if (mset != null) {
				for (RunicKind kind : RunicKind.values()) {
					final int count = mset.count(kind);
					if (count != 0)
						this.runics.put(kind, new IRunic.Impl(count, kind));
				}
			}
		}

		public static /* @Nullable */ IRunics of(EnumMultiset<RunicKind> mset) {
			return mset == null ? null : new Impl(mset);
		}

		public static /* @Nullable */ IRunics of(RunicKind rk, int level) {
			if (rk == null || level == 0)
				return null;
			else {
				final EnumMap<RunicKind, IRunic> runics = new EnumMap<RunicKind, IRunic>(RunicKind.class);
				runics.put(rk, new IRunic.Impl(level, rk));
				return new Impl(runics);
			}
		}

		private Impl(EnumMap<RunicKind, IRunic> backup) {
			this.runics = backup;
		}

		/**
		 * A singleton list of runics.
		 * 
		 * @param r
		 */
		public Impl(IRunic r) {
			this.runics = new EnumMap<RunicKind, IRunic>(RunicKind.class);
			this.runics.put(r.getRunicKind(), r);
		}

		@Override
		public EnumMap<RunicKind, IRunic> getRunics() {
			return runics;
		}

		@Override
		public IRunics add(EnumMultiset<RunicKind> other) {
			if (other == null || other.isEmpty())
				return this;

			final EnumMap<RunicKind, IRunic> novel = new EnumMap<RunicKind, IRunic>(RunicKind.class);

			for (RunicKind r : RunicKind.values()) {
				final int level = getLevel(r) + other.count(r);
				if (level != 0)
					novel.put(r, new IRunic.Impl(level, r));
			}

			return new Impl(novel);
		}

		@Override
		public IRunics addRunics(IRunics other) {
			final EnumMap<RunicKind, IRunic> novel = new EnumMap<RunicKind, IRunic>(RunicKind.class);

			for (RunicKind r : RunicKind.values()) {
				int level = 0;
				IRunic runic = runics == null ? null : runics.get(r);
				level += runic == null ? 0 : runic.getLevel();
				IRunic orunic = other.getRunic(r);
				level += orunic == null ? 0 : orunic.getLevel();
				if (level != 0)
					novel.put(r, new IRunic.Impl(level, r));
			}

			return new Impl(novel);
		}

		@Override
		public IRunics addToKind(RunicKind r, int variation) {
			final int base = getLevel(r);
			final EnumMap<RunicKind, IRunic> novel = new EnumMap<>(runics);
			novel.put(r, new IRunic.Impl(base + variation, r));
			return new Impl(novel);
		}

		@Override
		public boolean hasBrandedKind() {
			if (runics == null) return false;

			for (RunicKind rkind : RunicKind.values()) {
				if (rkind == RunicKind.VANILLA) continue;
				if (0 != getLevel(rkind)) return true;
			}
			return false;
		}

		@Override
		public IRunics replaceRunicByKind(IRunic r) {
			final EnumMap<RunicKind, IRunic> novel = new EnumMap<>(runics);
			novel.put(r.getRunicKind(), r);
			return new Impl(novel);
		}

		@Override
		public IRunic getVanillaRunic() {
			return runics == null ? null : runics.get(RunicKind.VANILLA);
		}

		@Override
		public Iterable<IRunic> getNonVanillaRunics() {
			return new Iterable<IRunic>() {
				@Override
				public Iterator<IRunic> iterator() {
					return new Iterator<IRunic>() {

						final Iterator<IRunic> backer = runics.values().iterator();

						IRunic next = null;

						@Override
						public boolean hasNext() {
							if (next == null)
								computeNext();
							return next != null;
						}

						@Override
						public IRunic next() {
							if (next == null)
								/* Not computed or unavailable. Anyway: */
								computeNext();
							if (next == null)
								throw new NoSuchElementException();
							final IRunic res = next;
							next = null;
							return res;
						}

						protected void computeNext() {
							while (backer.hasNext()) {
								final IRunic r = backer.next();
								if (r.getRunicKind() != IRunic.RunicKind.VANILLA) {
									next = r;
									return;
								}
							}
						}

						@Override
						public void remove() {
							throw new UnsupportedOperationException();
						}

					};
				}
			};
		}

		@Override
		public List<IRunic> getNonVanillaRunics_() {
			final List<IRunic> result = new ArrayList<IRunic>();
			for (RunicKind rk : RunicKind.values()) {
				if (rk != RunicKind.VANILLA && runics.containsKey(rk))
					result.add(runics.get(rk));
			}
			return result;
		}

		@Override
		public List<IRunic> getOrderedRunics(boolean includeVanilla) {
			final List<IRunic> result = new ArrayList<IRunic>();
			for (RunicKind rk : RunicKind.values()) {
				if (!includeVanilla && rk == RunicKind.VANILLA)
					continue;
				final IRunic runic = runics.get(rk);
				if (runic != null)
					result.add(runic);
			}
			return result;
		}

		@Override
		public IRunic getRunic(RunicKind rk) {
			return runics == null ? null : runics.get(rk);
		}

		@Override
		public int getLevel(RunicKind rk) {
			final IRunic runic = getRunic(rk);
			return runic == null ? 0 : runic.getLevel();
		}

		@Override
		public boolean hasKind(RunicKind rk) {
			return runics != null && runics.containsKey(rk) && 0 < runics.get(rk).getLevel();
		}

		@Override
		public boolean isEmpty() {
			if (runics == null)
				return true;
			for (IRunic r : runics.values()) {
				if (r.getLevel() != 0)
					return false;
			}
			return true;
		}

		@Override
		public boolean hasPositiveRunic() {
			if (runics == null)
				return false;
			for (IRunic r : runics.values()) {
				if (0 < r.getLevel())
					return true;
			}
			return false;
		}

		@Override
		public IRunics deepClone() {
			if (runics == null)
				return new IRunics.Impl(Collections.<IRunic>emptyList());
			final EnumMap<RunicKind, IRunic> clone = new EnumMap<RunicKind, IRunic>(RunicKind.class);
			for (RunicKind rk : RunicKind.values()) {
				final IRunic runic = runics.get(rk);
				if (runic != null)
					clone.put(rk, runic.deepClone());
			}
			return new Impl(clone);
		}

		@Override
		public int hashCode() {
			final int prime = 31;
			int result = 1;
			result = prime * result + ((runics == null) ? 0 : runics.hashCode());
			return result;
		}

		@Override
		public boolean equals(Object obj) {
			if (this == obj)
				return true;
			if (obj == null)
				return false;
			if (getClass() != obj.getClass())
				return false;
			Impl other = (Impl) obj;
			if (runics == null) {
				if (other.runics != null)
					return false;
			} else if (!runics.equals(other.runics))
				return false;
			return true;
		}

		@Override
		public String toString() {
			if (isEmpty())
				return "{}";
			else {
				final StringBuilder result = new StringBuilder();
				result.append("{");
				boolean fst = true;
				for (RunicKind rk : RunicKind.values()) {
					final int level = getLevel(rk);
					if (level != 0) {
						if (fst)
							fst = false;
						else
							result.append(" ");
						result.append(rk + ":" + level);
					}
				}
				result.append("}");
				return result.toString();
			}
		}

	}
}
