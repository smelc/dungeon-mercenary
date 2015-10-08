package com.hgames.shared.attack;

/**
 * How to resolve an attack.
 * 
 * @author Clément Hurlin
 */
public interface IAttackSolver {

	/**
	 * Resolves the attack.
	 */
	public void solve();

	/**
	 * This method MUST be called after {@link #solve()}.
	 * 
	 * @return The amount of blood spattered by this attack.
	 */
	public int getBloodSpatter();
}
