package com.hgames.shared.andmyaxe;

import java.util.Collection;
import java.util.EnumSet;
import java.util.List;

import org.eclipse.jdt.annotation.Nullable;

import com.hgames.shared.Global;
import com.hgames.shared.Utils;
import com.hgames.shared.item.IItemGenerator;
import com.hgames.shared.item.Item;
import com.hgames.shared.item.Item.ItemCategory;
import com.hgames.shared.item.Potion.PotionKind;
import com.hgames.shared.item.Potions;
import com.hgames.shared.level.Level;

import squidpony.SquidTags;
import squidpony.squidmath.RNG;

/**
 * @author smelC
 */
final class AMAItemGenerator extends IItemGenerator.Skeleton {

	public AMAItemGenerator(int depth, int seenTheseTimes) {
		super(depth, seenTheseTimes);
	}

	@Override
	public Collection<Item> getItems(RNG stable, int nb) {
		final List<Item> result = Utils.newArrayListWithCapacity(16);

		int dones = 0;
		if (seenTheseTimes == 0 && !life && dones < nb) {
			/* There's always a potion of life at level 1 */
			/* Otherwise 1/3 chance to have a potion of life */
			if (depth == Level.STARTING_DEPTH || stable.nextInt(3) == 0) {
				result.add(Potions.newPotion(PotionKind.LIFE, 1));
				dones++;
				life |= true;
			}
		}

		if (!health && dones < nb) {
			/* There's always potion of health per level */
			result.add(Potions.newPotion(PotionKind.HEALTH, 1));
			dones++;
			health |= true;
		}

		final EnumSet<ItemCategory> all = EnumSet.allOf(ItemCategory.class);

		while (dones < nb) {
			final Item next;
			switch (stable.nextInt(11)) {
			case 0:
			case 1:
				next = getWeapon(stable, all);
				break;
			case 2:
				next = getArmor(stable);
				break;
			case 3:
				next = getShield(stable);
				break;
			case 4:
			case 5:
				next = getPotion(stable);
				break;
			default:
				next = getRunic(stable);
				break;
			}
			if (next != null)
				result.add(next);
			dones++;
		}

		return result;
	}

	@Override
	public @Nullable Item getItemForChest(RNG stable) {
		switch (stable.nextInt(11)) {
		case 0:
			return getRunic(stable);
		case 1:
		case 2:
			return getWeapon(stable, null);
		case 3:
		case 4:
			return getShield(stable);
		case 5:
		case 6:
			return getArmor(stable);
		case 7:
			/* Because it cannot be returned by getPotion */
			return Potions.newPotion(PotionKind.HEALTH, 1);
		default:
			return getPotion(stable);
		}
	}

	@Override
	public Collection<Item> getItemsForRack(RNG stable, int nb) {
		final List<Item> result = Utils.newArrayListWithCapacity(nb);
		final ItemCategory category;
		final int batch = Level.MAX_DEPTH / 3;
		if (depth <= batch)
			category = ItemCategory.LIGHT;
		else if (depth <= 2 * batch)
			category = ItemCategory.MIDDLE;
		else
			category = ItemCategory.HEAVY;
		for (int i = 0; i < nb; i++) {
			final Item additional;
			switch (stable.nextInt(4)) {
			case 0:
			case 1:
				additional = getWeapon(stable, EnumSet.of(category));
				break;
			case 2:
				/* armor */
				additional = getArmor(stable);
				break;
			case 3:
				/* shield */
				additional = getShield(stable);
				break;
			default:
				Global.log(SquidTags.GENERATION,
						"Unexpected state in " + getClass().getSimpleName() + "#getItemForRack");
				continue;
			}
			if (additional != null)
				result.add(additional);
		}
		return result;
	}
}