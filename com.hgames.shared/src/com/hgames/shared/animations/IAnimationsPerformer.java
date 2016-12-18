package com.hgames.shared.animations;

import java.util.List;

import com.hgames.shared.animations.statuspanel.StatusPanelAnimation;

/**
 * Enqueues an animation for processing.
 * 
 * @author smelC
 */
public interface IAnimationsPerformer {

	public void perform();

	public void enqueueAnimation(IAnimation animation);

	public void enqueueAllAnimations(List<IAnimation> animations);

	public void enqueueStatusPanelAnimation(StatusPanelAnimation animation);

}
