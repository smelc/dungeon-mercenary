package com.hgames.core.monster.mkinds;

import com.hgames.core.monster.MKind;
import com.hgames.lib.Exceptions;

/**
 * @author smelC
 */
public enum SpiderKind {
	BLACK, EGG, GREEN, MOTHER, PINK, WHITE;

	public MKind toMKind() {
		switch (this) {
		case BLACK:  return MKind.SPIDER_BLACK;
		case EGG:    return MKind.SPIDER_EGG;
		case GREEN:  return MKind.SPIDER_GREEN;
		case MOTHER: return MKind.SPIDER_MOTHER;
		case PINK:   return MKind.SPIDER_PINK;
		case WHITE:  return MKind.SPIDER_WHITE;
		}
		throw Exceptions.newUnmatchedISE(this);
	}

	public static SpiderKind of(MKind mkind) {
		switch (mkind) {
		case SPIDER_BLACK:  return SpiderKind.BLACK;
		case SPIDER_GREEN:  return SpiderKind.GREEN;
		case SPIDER_EGG:    return SpiderKind.EGG;
		case SPIDER_MOTHER: return SpiderKind.MOTHER;
		case SPIDER_PINK:   return SpiderKind.PINK;
		case SPIDER_WHITE:  return SpiderKind.WHITE;
			//$CASES-OMITTED$
		default: 		    return null;
		}
	}
}