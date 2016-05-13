package com.hgames.shared.item;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.NoSuchElementException;

import com.hgames.shared.Global;
import com.hgames.shared.Tags;
import com.hgames.shared.item.IRunic.RunicKind;

/**
 * @author smelC
 */
public interface IRunics extends Serializable {

	/**
	 * @return The {@link IRunic runics} on this weapon. A runic kind appears at
	 *         most once in this list.
	 */
	public List<IRunic> getRunics();

	public IRunics addRunics(IRunics others);

	/**
	 * @param r
	 * @return A variant of {@code this} where the runic with kind
	 *         {@code r.getRunicKind()} has been replaced by {@code r}; or set
	 *         if there is no such runic.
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

	/**
	 * @author smelC
	 */
	public static class Impl implements IRunics {

		protected final List<IRunic> runics;

		private static final long serialVersionUID = 8820543100343564200L;

		/**
		 * @param runics
		 *            A list of runics, that can contain twice the same runic
		 *            kind (in which case the runics are summed).
		 */
		public Impl(Collection<? extends IRunic> runics) {
			final List<IRunic> l = new ArrayList<>(runics.size());
			nextRunic: for (IRunic runic : runics) {
				if (runic == null) {
					Global.log(Tags.GAME, "Ooops seen a null runic. Skipping it.");
					continue;
				}

				final IRunic.RunicKind newKind = runic.getRunicKind();
				final ListIterator<IRunic> it = l.listIterator();
				while (it.hasNext()) {
					final IRunic next = it.next();
					if (newKind.equals(next.getRunicKind())) {
						/* Merge them */
						it.remove();
						l.add(new IRunic.Impl(runic.getLevel() + next.getLevel(), newKind));
						continue nextRunic;
					}
				}
				/* This runic hasn't been seen yet */
				l.add(runic);
			}
			this.runics = Collections.unmodifiableList(l);
			assert valid(this.runics);
		}

		/**
		 * A singleton list of runics.
		 * 
		 * @param r
		 */
		public Impl(IRunic r) {
			this.runics = new ArrayList<IRunic>();
			this.runics.add(r);
		}

		@Override
		public List<IRunic> getRunics() {
			return runics;
		}

		@Override
		public IRunics addRunics(IRunics other) {
			final List<IRunic> others_ = other.getRunics();

			final List<IRunic> new_ = new ArrayList<IRunic>(runics.size() + others_.size());
			new_.addAll(runics);
			new_.addAll(others_);

			return new Impl(new_);
		}

		@Override
		public IRunics replaceRunicByKind(IRunic r) {
			final RunicKind searched = r.getRunicKind();

			final List<IRunic> novel = new ArrayList<>(runics.size());
			final int bound = runics.size();
			for (int i = 0; i < bound; i++) {
				final IRunic in = runics.get(i);
				novel.add(in.getRunicKind() == searched ? r : in);
			}
			return new Impl(novel);
		}

		@Override
		public IRunic getVanillaRunic() {
			final int bound = runics.size();
			for (int i = 0; i < bound; i++) {
				final IRunic r = runics.get(i);
				if (IRunic.RunicKind.VANILLA.equals(r.getRunicKind()))
					return r;
			}
			return null;
		}

		@Override
		public Iterable<IRunic> getNonVanillaRunics() {
			return new Iterable<IRunic>() {
				@Override
				public Iterator<IRunic> iterator() {
					return new Iterator<IRunic>() {

						final Iterator<IRunic> backer = runics.iterator();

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
			for (IRunic runic : runics) {
				if (runic.getRunicKind() != RunicKind.VANILLA)
					result.add(runic);
			}
			return result;
		}

		@Override
		public List<IRunic> getOrderedRunics(boolean includeVanilla) {
			final List<IRunic> result = new ArrayList<IRunic>();
			for (RunicKind rk : RunicKind.values()) {
				for (IRunic r : runics) {
					final RunicKind here = r.getRunicKind();
					if (!includeVanilla && here == RunicKind.VANILLA)
						continue;
					if (here == rk)
						result.add(r);
				}
			}
			return result;
		}

		@Override
		public IRunic getRunic(RunicKind rk) {
			if (runics == null)
				return null;
			else {
				/* Avoid allocating an Iterator */
				final int bound = runics.size();
				for (int i = 0; i < bound; i++) {
					final IRunic r = runics.get(i);
					if (r.getRunicKind() == rk)
						return r;
				}
				return null;
			}
		}

		@Override
		public boolean hasKind(RunicKind rk) {
			for (IRunic runic : runics) {
				if (runic.getRunicKind() == rk && runic.getLevel() != 0)
					return true;
			}

			return false;
		}

		@Override
		public boolean isEmpty() {
			for (IRunic r : runics) {
				if (r.getLevel() != 0)
					return false;
			}
			return true;
		}

		@Override
		public boolean hasPositiveRunic() {
			if (runics == null)
				return false;
			for (IRunic r : runics) {
				if (0 < r.getLevel())
					return true;
			}
			return false;
		}

		@Override
		public String toString() {
			switch (runics.size()) {
			case 0:
				return "[]";
			case 1:
				return runics.get(0).toString();
			default:
				return runics.toString();
			}
		}

		private static boolean valid(List<IRunic> rs) {
			final EnumSet<IRunic.RunicKind> seens = EnumSet.noneOf(IRunic.RunicKind.class);

			for (IRunic r : rs) {
				final IRunic.RunicKind kind = r.getRunicKind();
				if (!seens.add(kind)) {
					assert false;
					return false;
				}
			}

			return true;
		}
	}
}
