package com.hgames.shared.monster;

import com.hgames.shared.Utils;
import com.hgames.shared.color.IColor;
import com.hgames.shared.item.IRunic.RunicKind;

/**
 * @author smelC
 */
public enum DragonColor {
	/* A poisonous one */
	GREEN,
	/* A force one */
	BLUE,
	/* FIXME CH DOCUMENT ME */
	BLACK, RED, GOLD;

	public MKind toMKind(boolean baby) {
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
			return IColor.Impl.BLACK;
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

	public int getRunicLevel(boolean baby) {
		return 3 * (baby ? 1 : 3);
	}
}
