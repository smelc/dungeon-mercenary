package com.hgames.shared.monster;

import com.hgames.shared.Utils;
import com.hgames.shared.item.IRunic.RunicKind;

/**
 * @author smelC
 */
public enum DragonColor {
	/* A poisonous one */
	GREEN,
	/* A force one */
	PINK;

	public MKind toMKind() {
		switch (this) {
		case GREEN:
			return MKind.GREEN_BABY_DRAGON;
		case PINK:
			return MKind.PINK_BABY_DRAGON;
		}
		throw Utils.newUnmatchedISE(this);
	}

	public RunicKind toRunic() {
		switch (this) {
		case GREEN:
			return RunicKind.POISON;
		case PINK:
			return RunicKind.FORCE;
		}
		throw Utils.newUnmatchedISE(this);
	}
}
