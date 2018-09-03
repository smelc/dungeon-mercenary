package com.hgames.core.messages.english;

import com.hgames.core.gridelement.npc.Gods;
import com.hgames.core.messages.IMonstersPitch;
import com.hgames.core.monster.MKind;
import com.hgames.core.monster.mkinds.TotemKind;
import com.hgames.lib.Exceptions;

/**
 * Descriptions in this file are courtesy of Brendan Hayworth.
 * 
 * @author smelC
 */
public class EnglishMonstersPitch implements IMonstersPitch {

	public EnglishMonstersPitch() {
		/* Nothing to do */
	}

	@Override
	public String getPitch(MKind mkind) {
		switch (mkind) {
		case PINK_ARCHER:
			return "This archer wields a magnificent long bow engraved with pink runics. His muscular arms show it's been exercising for years to master this weapon.";
		case CERBERUS:
			return "This cerberus is a mountain of muscles and hate. And it is blazing fast! You see smoke coming out of one of its heads";
		case DRAGON_BLACK:
			return "This black dragon demands your fear. Its mighty obsidian scales shimmer, and its throat glows with eternal fire.";
		case DRAGON_BLUE_BABY:
			return "This blue baby dragon has just finished a meal, playing with a goblin's bone like a toothpick. You consider that it could try your bones next.";
		case DRAGON_BLUE:
			return "The blue dragon causes all to tremble who see it. It spreads it's wings and roars; it sounds like an orchestra as it echoes through the caves.";
		case CHAOS_DANCER:
			return "This chaos dancer is amazingly fast. His moves are fascinating. He would do well as a perverted king's entertainer.";
		case CHAOS_DOG:
			return "You can feel this dog's anger. It's very fast, with sharp teeth. Watch out!";
		case CHAOS_DWARF_HANDGUNNER:
			return "This dwarf has been corrupted by chaos. But he and his foes kept their remarkable crafting skill in the process: the musket he's wielding looks deadly.";
		case CHAOS_FAIRY:
			return "This fairy likes to heal and teleport around. Its beautiful blue eyes betray its evil nature.";
		case DEATH_MAGE:
			return "This creature wraps itself so tightly in a black cloack that you can't distinguish its face. Likely a worshiper of the god of death "
					+ Gods.KRAKOLITH.present() + ".";
		case FAIRY:
			return "This fairy looks juvenile, but its wit eyes say it has seen a lot more years than you.";
		case GARGOYLE:
			return "This gargoyle stone is decrepit, an evidence of its venerable age. Its stone must be hard to smash.";
		case GHOUL:
			return "This ghoul smells horrible. Is this a beast ? Or was it human at some point in the distant past?";
		case GOBLIN:
			return "This goblin gnashes its teeth together, looking for victims like yourself. Its nose can smell you.";
		case GOBLIN_ARCHER:
			return "This skinny goblin holds a short bow in its hands. Surely he's some kind of hunter hunts for his tribe.";
		case GOBLIN_ASSASSIN:
			return "This goblin assassin has two deadly blades dripping with poison. Its eyes are smarter than average.";
		case GOBLIN_KING:
			return "The goblin King demands his minions attack you. He wants your head for dinner tonight, and maybe tomorrow.";
		case GOBLIN_MECHANIC:
			return "The goblin leader is covered in pieces of broken armor which he stole from fallen knights. Not scary, but not funny either.";
		case GOBLIN_NECROMANCER:
			return "This goblin necromancer wears the bodies of rats on himself. They are long dead, but their eyes glow.";
		case GOBLIN_NINJA:
			return "This goblin ninja is hard to spot. He's always hiding in the darkest corners of rooms.";
		case GOBLIN_QUEEN:
			return "The goblin queen proves that beauty is in the eye of the beholder. You better go find a beholder.";
		case DRAGON_GOLD:
			return "This dragon's gold scales are covered in gemstones. It dazzles, fabulously. You feel as if serving him for the rest of your life could be a wise decision.";
		case DRAGON_GREEN_BABY:
			return "The green baby dragon has lime-green scales with purple eyes. It coos, threateningly and its muscular body does nothing else than making you watch out.";
		case DRAGON_GREEN:
			return "This green dragon opens and closes its mouth, poison dripping from its jaws. It has an ancient will and scales shimmer with brilliance.";
		case KNIGHT:
			return "This heavily armored knight is no more encumbered than you with a leather armor. He blinks from place to place.";
		case BLUE_KNIGHT:
			return "This heavily armored knight is no more encumbered than you with a leather armor. His coat of arms consists in a lightning going through a warp portal.";
		case KOBOLD:
			return "This kobold is chewing on its tails. Its staring at you like you're the one with the problem.";
		case KOBOLD_WIZARD:
			return "The kobold wizard has spells written on bandages at its disposal. You see a mummified finger on one of them. Gross.";
		case LICH:
			return "This lich's skin is very wrinkled, a sign that is has been practicing its dark arts for longer than legends can comprehend. Glowing eyes reveal a creature that has been ruling the underworld for so long. You consider bowing to it.";
		case MOUNTAIN_TROLL:
			return "This troll is darker than usual trolls, and also slightly taller and stronger. He seems a formidable opponent.";
		case BOUNTY_HUNTRESS:
			return "This bounty huntress is on the hunt. Her implacable confidence hints at its past feats.";
		// return "This mage huntress swored an oath to the " + Gods.RUTHBAGA.present()
		// + " goddess to cleanse this world of magic. Ironically, her wardrobe and
		// impenetrable eyes make her look like a mage. But she's hiding a sharp blade
		// or alike in there.";
		case MUD_GOLEM:
			return "The mud golem is formed from the earth around it. Its body is strong but contorted in a disturbing manner.";
		case OGRE:
			return "The ogre is still. Suddenly, it breaths. Almost forgot that time. On seeing you, it roars in anger.";
		case OGRE_ARTILLERYMAN:
			return "This ogre holds a canon in its hands! It's filled with metal garbage. A fast way to die would be to stand in its line of sight too long…";
		case OGRE_SHAMAN:
			return "This ogre shaman has a book held together by human skin in one hand, and a staff made from a human leg bone in the other.";
		case ORC:
			return "This orc rips the meat off the bone he is is eating. Then he eats the bone with one crack of his jaw. You're next.";
		case ORC_CROSSBOWMAN:
			return "This orc holds a crossbow and has a number of bolts strapped on its torso. Better stay out of sight.";
		case ORC_SHAMAN:
			return "This orc shaman has painted its tusks to be the colors of the rainbow. It roars as it casts spells.";
		case ORC_WITCH:
			return "The orc witch is looking for new reagents for potions, and needs your eyes and ears. Also, your brain.";
		case PLAYER:
			return null;
		case RAT:
			return "This rat has a long tail and a cute nose. It wants to attack you with its teeth.";
		case MASTER_OF_RATS:
			return "This old man is wearing a cloak made of rat pelt. His perfume clearly suggests he spent too much time in this filthy dungeon, surrounded by its disgusting friends.";
		case DRAGON_RED:
			return "This red dragon has claws that pierce the ground like it was soft sand. Its eyes shimmer with rage.";
		case SKELETON:
			return "This skeleton has a ring around its finger with a name on it. It was married, long ago.";
		case BLACK_SPIDER:
			return "This black spider has eyes that shimmer like a rainbow. It yearns for your eyes.";
		case GREEN_SPIDER:
			return "This green spider has red eyes and its sting drips of slimy liquid.";
		case SPIDER_EGG:
			return "This big egg stinks. You discern that something is moving in there.";
		case MOTHER_OF_SPIDERS:
			return "This enormous spider is covered in sticky eggs. Its pink carapace is covered in sores. Vicious intelligence shows through its numerous eyes.";
		case PINK_SPIDER:
			return "This pink spider has yellow eyes and you wonder what its sharp sting could do to you.";
		case WHITE_SPIDER:
			return "This spider is as white as bone, and it hisses when it sees you.";
		case TOTEM_FURY:
		case TOTEM_REGENERATION:
		case TOTEM_SLOWNESS:
		case TOTEM_HASTE:
		case TOTEM_TOUGHNESS:
			return getTotemPitch(mkind.toTotemKind());
		case TROLL:
			return "This troll is lanky and lime-green, with big feet. It's covered in tattoos, and smiling at you.";
		case UNICORN:
			return "This unicorn moves so gracefully, you wonder what brought her in this slummy dungeon. Or maybe it's bringing a fragment of its inner light to combat darkness?";
		case URUK_HAI:
			return "This orc glows from the various runes painted on its body. Its war-cry has many different pitches.";
		case WHITE_GHOST:
			return "This ghost is just floating in anguish. You can feel its sad aura as it drifts around.";
		case YOUNG_VAMPIRE:
			return "This young vampire has an attractive face, but its eyes are hollow.";
		case POISON_WORM:
			return "This gigantic worm's maw clearly indicates it is carnivorous. Its abdomen suppurates from greenish liquid.";
		}
		throw Exceptions.newUnmatchedISE(mkind);
	}

	private String getTotemPitch(TotemKind tkind) {
		final StringBuilder result = new StringBuilder();
		result.append("This ");
		switch (tkind) {
		case FURY:
		case HASTE:
			result.append("purple");
			break;
		case REGENERATION:
			result.append("dark green");
			break;
		case SLOWNESS:
			result.append("light pink");
			break;
		case TOUGHNESS:
			result.append("orange");
			break;
		}
		result.append(" totem ");
		switch (tkind) {
		case FURY:
			result.append("has purple drips of liquid on it.");
			break;
		case HASTE:
			result.append("sparkles.");
			break;
		case REGENERATION:
		case SLOWNESS:
			result.append("is slowly pulsating.");
			break;
		case TOUGHNESS:
			result.append("seems as hard as a rock. Its surface has been polished by the passing of years.");
			break;
		}
		return result.toString();
	}

}
