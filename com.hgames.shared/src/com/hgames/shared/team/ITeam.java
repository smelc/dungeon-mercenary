package com.hgames.shared.team;

import java.io.Serializable;

import com.hgames.shared.gridelement.IAnimateElement;

/**
 * Each {@link IAnimateElement} (be it a player or a monster) has a team.
 * 
 * @author Clément Hurlin
 */
public interface ITeam extends Serializable {

	/**
	 * @return This team's name.
	 */
	public String getName();

	/**
	 * @return Whether this is a team of monsters.
	 */
	public boolean isMonsterTeam();

	/**
	 * The default implementation of {@link ITeam}.
	 * 
	 * @author Clément Hurlin
	 */
	public static class Impl implements ITeam {

		protected final String name;
		protected final boolean monsterTeam;

		private static final long serialVersionUID = -8194550504892594727L;

		public Impl(String name, boolean monsterTeam) {
			if (name == null)
				throw new NullPointerException("A team's name cannot be null");
			this.name = name;
			this.monsterTeam = monsterTeam;
		}

		@Override
		public String getName() {
			return name;
		}

		@Override
		public boolean isMonsterTeam() {
			return monsterTeam;
		}

		@Override
		public int hashCode() {
			final int prime = 31;
			int result = 1;
			result = prime * result + ((name == null) ? 0 : name.hashCode());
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
			if (name == null) {
				if (other.name != null)
					return false;
			} else if (!name.equals(other.name))
				return false;
			return true;
		}

		@Override
		public String toString() {
			return name;
		}
	}
}
