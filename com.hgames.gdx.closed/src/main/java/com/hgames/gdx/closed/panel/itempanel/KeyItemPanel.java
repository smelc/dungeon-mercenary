package com.hgames.gdx.closed.panel.itempanel;

import com.hgames.core.Global;
import com.hgames.core.gridelement.IAnimate;
import com.hgames.core.item.misc.Key;
import com.hgames.core.item.misc.Key.KeyActionKind;
import com.hgames.core.messages.IMessages;
import com.hgames.gdx.closed.GDXGame;
import com.hgames.rhogue.Tags;

/**
 * The instantiation of {@link ItemPanel} for keys.
 * 
 * @author smelC
 */
public class KeyItemPanel extends ItemPanel<Key, KeyActionKind> {

	public KeyItemPanel(GDXGame game, IAnimate player, Key item, boolean reopenInventoryAtCancel) {
		super(game, player, item, KeyActionKind.values(), reopenInventoryAtCancel);
	}

	@Override
	protected String buttonString(IMessages msgs, KeyActionKind u) {
		assert false;
		Global.errLog(Tags.UI, getClass().getSimpleName() + "::buttonString should not be called");
		return "";
	}

	@Override
	protected boolean selectedButton(KeyActionKind u) {
		Global.errLog(Tags.UI, getClass().getSimpleName() + "::selectedButton should not be called");
		assert false;
		return false;
	}

	@Override
	protected ItemPanel<Key, KeyActionKind> recreate() {
		return new KeyItemPanel(game, player, item, reopenInventoryAtCancel);
	}

}
