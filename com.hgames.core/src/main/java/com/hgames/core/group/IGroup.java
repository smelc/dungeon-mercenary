package com.hgames.core.group;

import java.io.Serializable;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

import com.hgames.core.Utils;
import com.hgames.core.gridelement.IAnimate;

/**
 * A group of monsters. Groups should not be of size > 9, because it is
 * tartelette aux concombres to place them initially.
 * 
 * @author smelC
 */
public interface IGroup extends Serializable {

	/**
	 * @return The group's members. They can be {@link IAnimate#isDead() dead}.
	 */
	public Set<IAnimate> getMembers();

	/**
	 * @author smelC
	 */
	public static enum GroupKind {
		GOBLIN_GROUP, OGRE_GROUP, ORC_GROUP, RAT_GROUP, SKELETON_GROUP, SPIDER_GROUP;

		/**
		 * @return The minimum size of a group of this kind (inclusive)
		 */
		public int getMinSize() {
			switch (this) {
			case GOBLIN_GROUP:
			case RAT_GROUP:
			case ORC_GROUP:
			case OGRE_GROUP:
			case SPIDER_GROUP:
				return 3;
			case SKELETON_GROUP:
				return 6;
			}
			throw Utils.newUnmatchedISE(this);
		}

		/**
		 * @return The maximum size of a group of this kind (inclusive)
		 */
		public int getMaxSize() {
			switch (this) {
			case GOBLIN_GROUP:
			case RAT_GROUP:
				return 9;
			case OGRE_GROUP:
			case ORC_GROUP:
			case SPIDER_GROUP:
				return 6;
			case SKELETON_GROUP:
				return 16;
			}
			throw Utils.newUnmatchedISE(this);
		}

		/**
		 * @return On how many to roll (excluded), and have a group at {@code 0}
		 *         .
		 */
		/* FIXME CH This should likely be depth-dependent */
		public int getProbability() {
			switch (this) {
			case GOBLIN_GROUP:
			case RAT_GROUP:
			case OGRE_GROUP:
				/* 1/3 chance */
				return 3;
			case SKELETON_GROUP:
				/* Normally unused */
			case ORC_GROUP:
				/* 1/4 chance */
				return 4;
			case SPIDER_GROUP:
				/* 1/8 chance */
				return 8;
			}
			throw Utils.newUnmatchedISE(this);
		}
	}

	/**
	 * @author smelC
	 */
	public static class Impl implements IGroup {

		/** An immutable set */
		protected final Set<IAnimate> members;

		private static final long serialVersionUID = 8715329029870372196L;

		public Impl(Collection<? extends IAnimate> members) {
			final Set<IAnimate> builder = new HashSet<>(members.size());
			builder.addAll(members);
			this.members = Collections.unmodifiableSet(builder);
		}

		@Override
		public Set<IAnimate> getMembers() {
			return members;
		}

		@Override
		public String toString() {
			final StringBuilder result = new StringBuilder();
			result.append("(group size: " + members.size() + "){");
			final Iterator<IAnimate> it = members.iterator();
			while (it.hasNext()) {
				result.append(Integer.toHexString(it.next().hashCode()));
				if (it.hasNext())
					result.append(" ");
			}
			result.append("}");
			return result.toString();
		}

	}

}
