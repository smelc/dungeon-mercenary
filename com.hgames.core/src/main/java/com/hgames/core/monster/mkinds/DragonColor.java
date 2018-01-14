package com.hgames.core.monster.mkinds;

import com.hgames.core.Utils;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.monster.MKind;
import com.hgames.lib.color.Colors;
import com.hgames.lib.color.IColor;

/**
 * @author smelC
 */
// FIXME Move me to Monsters
public enum DragonColor {
	/** A poisonous one */
	GREEN,
	/** A lightning one */
	BLUE, BLACK, RED, GOLD;

	public /* @Nullable */ MKind toMKind(boolean baby) {
		switch (this) {
		case GREEN:
			return baby ? MKind.GREEN_BABY_DRAGON : MKind.GREEN_DRAGON;
		case BLUE:
			return baby ? MKind.BLUE_BABY_DRAGON : MKind.BLUE_DRAGON;
		case BLACK:
			return baby ? null : MKind.BLACK_DRAGON;
		case RED:
			return baby ? null : MKind.RED_DRAGON;
		case GOLD:
			return baby ? null : MKind.GOLD_DRAGON;
		}
		throw Utils.newUnmatchedISE(this);
	}

	public IColor getColor() {
		switch (this) {
		case BLACK:
			return Colors.BLACK;
		case BLUE:
			return RunicKind.LIGHTNING.getColor();
		case GOLD:
			return RunicKind.DRAGON_SLAYING.getColor();
		case GREEN:
			return RunicKind.POISON.getColor();
		case RED:
			return RunicKind.VAMPIRISM.getColor();
		}
		throw Utils.newUnmatchedISE(this);
	}

	public /* @Nullable */ RunicKind toRunic() {
		switch (this) {
		case GREEN:
			return RunicKind.POISON;
		case BLUE:
			return RunicKind.LIGHTNING;
		case BLACK:
		case RED:
		case GOLD:
			return null;
		}
		throw Utils.newUnmatchedISE(this);
	}

}
