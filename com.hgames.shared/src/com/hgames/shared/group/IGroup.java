package com.hgames.shared.group;

import java.io.Serializable;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import com.hgames.shared.gridelement.IAnimateElement;

/**
 * A group of monsters. Groups should not be of size > 9, because it is
 * tartelette aux concombres to place them initially.
 * 
 * @author Clément Hurlin
 */
public interface IGroup extends Serializable {

	/**
	 * @return The group's members. They can be {@link IAnimateElement#isDead()
	 *         dead}.
	 */
	public Set<IAnimateElement> getMembers();

	/**
	 * @author Clément Hurlin
	 */
	public static class Impl implements IGroup {

		/** An immutable set */
		protected final Set<IAnimateElement> members;

		private static final long serialVersionUID = 8715329029870372196L;

		public Impl(Collection<? extends IAnimateElement> members) {
			final Set<IAnimateElement> builder = new HashSet<>(members.size());
			builder.addAll(members);
			this.members = Collections.unmodifiableSet(builder);
		}

		@Override
		public Set<IAnimateElement> getMembers() {
			return members;
		}

		@Override
		public String toString() {
			return members.toString();
		}

	}

}
