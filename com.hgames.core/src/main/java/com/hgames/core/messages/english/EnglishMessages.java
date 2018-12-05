package com.hgames.core.messages.english;

import com.hgames.core.Utils;
import com.hgames.core.item.armor.Armor;
import com.hgames.core.item.misc.MiscItemKind;
import com.hgames.core.item.potion.Potion;
import com.hgames.core.messages.IMessages;
import com.hgames.lib.Exceptions;

/**
 * The first and only ? :-( implementation of {@link IMessages}.
 * 
 * @author smelC
 */
public final class EnglishMessages {

	public final IMessages briefs;

	public EnglishMessages(IMessages briefs) {
		this.briefs = briefs;
	}

	public String en_presentArmorKind(Armor.ArmorKind akind) {
		switch (akind) {
		case CHAIN_MAIL:
			return "chain mail";
		case HAUBERK:
			return "hauberk";
		case MONSTER_ONLY:
			return "monster's armor (this text should not be visible)";
		case LEATHER:
			return "leather armor";
		case PLATE_ARMOR:
			return "plate armor";
		case STUDDED_LEATHER:
			return "studded leather armor";
		}
		throw Utils.newUnmatchedISE(akind);
	}

	public String en_presentMiscKind(MiscItemKind kind) {
		switch (kind) {
		case KEY:
			return "key";
		}
		throw Exceptions.newUnmatchedISE(kind);
	}

	public String en_presentPotion(Potion pKind) {
		switch (pKind) {
		case HEALTH:
			return "health";
		case FURY:
			return "fury";
		case LIFE:
			return "life";
		case MANY_COLORS:
			return "many colors";
		case NEGATION:
			return "negation";
		case POISON_IMMUNITY:
			return "poison immunity";
		case STONE_HEART:
			return "stone heart";
		case TELEPATHY:
			return "telepathy";
		}
		throw Utils.newUnmatchedISE(pKind);
	}
}
