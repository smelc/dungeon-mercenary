package com.hgames.gdx.closed.messages;

import com.hgames.gdx.closed.GDXGame;
import com.hgames.rhogue.game.IMessageService;

/**
 * Class to share code between instances of {@link IMessageService}.
 * 
 * @author smelC
 */
public abstract class AbstractMessageService implements IMessageService {

	protected final GDXGame<?> game;

	protected AbstractMessageService(GDXGame<?> game) {
		this.game = game;
	}

	public abstract boolean isActing();

	public static AbstractMessageService create(GDXGame<?> game) {
		return game.getTitle().useBriefMessages() ? new BriefMessageService(game) : new InfoPanelMessageService(game);
	}

}
