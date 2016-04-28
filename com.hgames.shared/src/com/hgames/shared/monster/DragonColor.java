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
	BLUE;

	public MKind toMKind() {
		switch (this) {
		case GREEN:
			return MKind.GREEN_BABY_DRAGON;
		case BLUE:
			return MKind.BLUE_BABY_DRAGON;
		}
		throw Utils.newUnmatchedISE(this);
	}

	public RunicKind toRunic() {
		switch (this) {
		case GREEN:
			return RunicKind.POISON;
		case BLUE:
			return RunicKind.LIGHTNING;
		}
		throw Utils.newUnmatchedISE(this);
	}

	public int getRunicLevel() {
		return 3;
	}
}
