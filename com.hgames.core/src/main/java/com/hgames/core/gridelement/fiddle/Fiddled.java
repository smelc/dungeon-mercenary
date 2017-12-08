package com.hgames.core.gridelement.fiddle;

/**
 * Interface extended by stuff that can be fiddled with: pushed, pushed via a
 * force runics, and teleported. {@link IAnimate} aren't included.
 * 
 * @author smelC
 */
public interface Fiddled {

	public FiddledKind getFiddledKind();

}
