package com.hgames.gdx.panel;

import java.util.ArrayList;
import java.util.List;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.utils.Align;
import com.hgames.gdx.GDXGame;
import com.hgames.gdx.MenusManager;
import com.hgames.gdx.solvers.GdxBombSolver;
import com.hgames.shared.Global;
import com.hgames.shared.IGameMenusManager;
import com.hgames.shared.Pair;
import com.hgames.shared.Tags;
import com.hgames.shared.Utils;
import com.hgames.shared.color.HColorCenter;
import com.hgames.shared.color.IColor;
import com.hgames.shared.gridelement.IAnimateElement;
import com.hgames.shared.item.ArmorSolver;
import com.hgames.shared.item.Bomb;
import com.hgames.shared.item.Bomb.BombActionKind;
import com.hgames.shared.item.IArmor;
import com.hgames.shared.item.IArmor.ArmorActionKind;
import com.hgames.shared.item.IRunic;
import com.hgames.shared.item.IRunic.RunicActionKind;
import com.hgames.shared.item.IRunic.RunicKind;
import com.hgames.shared.item.Item;
import com.hgames.shared.item.Item.WeaponOrShieldActionKind;
import com.hgames.shared.item.ItemSolver;
import com.hgames.shared.item.ItemWithRunics;
import com.hgames.shared.item.Potion;
import com.hgames.shared.item.Potion.PotionActionKind;
import com.hgames.shared.item.PotionSolver;
import com.hgames.shared.messages.IMessages;

import squidpony.panel.IColoredString;
import squidpony.squidmath.Coord;

/**
 * The panel opened from {@link InventoryPanel}.
 * 
 * @author smelC
 */
public final class ItemActionPanel extends StuffPanel {

	private final IAnimateElement player;
	private final Item item;
	final Boolean weaponOrShieldWieldProposal;
	final Boolean armorEquipProposal;

	public ItemActionPanel(GDXGame game, IAnimateElement player, Item item) {
		super(game, null);
		this.player = player;
		this.item = item;

		final Pair<List<IColoredString<Color>>, Pair<Boolean, Boolean>> pp = getButtonsTextFor(game, player,
				item);

		addButtons(pp.fst);

		this.alignments = Utils.uniformArrayList(Align.right, pp.fst.size());

		this.weaponOrShieldWieldProposal = pp.snd.fst;
		this.armorEquipProposal = pp.snd.snd;
	}

	@Override
	protected void cancel() {
		final IGameMenusManager mm = game.getMenusManager();
		mm.closeAnyMenu();
		mm.openInventory(player);
	}

	@Override
	protected void selectedButton(int i) {
		Global.infoLog(Tags.MENUS, "Selected button: " + buttons.get(i) + " (" + i + ")");
		try {
			final int tsz = buttons.size();
			if (i == 0) {
				/* Selected the item's description O_o */
				Global.errLog(Tags.MENUS, "Unexpected button index in action menu: " + i);
				return;
			} else if (i == tsz - 2) {
				/* The description button */
				final IMessages msgs = game.getGlobal().messages;
				final List<IColoredString<IColor>> desc = msgs.getDescriptions().describe(player, item);
				if (desc.isEmpty()) {
					desc.add(IColoredString.Impl.<IColor> create("", null));
					desc.add(IColoredString.Impl.<IColor> create("Sorry this item has no description yet :-(",
							null));
					desc.add(IColoredString.Impl.<IColor> create("", null));
				}
				DescriptionPanel.openDescriptionPanel(game, new DescriptionPanel(desc, game) {
					@Override
					protected void atClosing() {
						/* Reopen item action dialog */
						final MenusManager mm = game.getMenusManager();
						mm.openMenuAtMapTopWhat(new ItemActionPanel(game, player, item), true, false);
					}
				});
			} else if (i == tsz - 1) {
				/* The cancel button */
				cancel();
			} else
				/* -1 to hide the header */
				selectedButton0(i - 1);
		} finally {
			game.requestRendering();
		}
	}

	@Override
	protected int getDefaultFocusIndex(List<IColoredString<Color>> text) {
		assert !text.isEmpty();
		/* Skip header */
		return text.isEmpty() ? -1 : 1;
	}

	private void selectedButton0(int i) {
		switch (item.getItemKind()) {
		case RUNIC:
			final RunicActionKind rak = RunicActionKind.values()[i];
			final IRunic runic = (IRunic) item;
			switch (rak) {
			case APPLY: {
				/* Because only one level of runic is applied at once */
				/*
				 * This is also required because we remove only one level from
				 * the player's inventory when applied.
				 */
				final IRunic toPut = new IRunic.Impl(1, runic.getRunicKind());
				game.getMenusManager().openFirstRunicsMenu(player, toPut);
				return;
			}
			case DROP:
				new ItemSolver<Color, IRunic>(game, player, runic) {
					@Override
					public void solve() {
						drop();
					}

					@Override
					protected IRunic removeFromInventory() {
						final RunicKind rk = item.getRunicKind();
						ae.getInventory().removeOne(rk);
						/* Drop only one on the floor */
						return new IRunic.Impl(1, rk);
					}

					@Override
					public void doThrow(Coord where) {
						Global.log(Tags.GAME, "Unexpected state: anonymous ItemSolver::doThrow()", true);
					}

				}.solve();
				return;
			}
			throw Utils.newUnmatchedISE(rak);
		case BOMB: {
			new GdxBombSolver<Color>(game, player, (Bomb) item, BombActionKind.values()[i]).solve();
			return;
		}
		case POTION: {
			new PotionSolver<Color>(game, (Potion) item, PotionActionKind.values()[i]).solve();
			return;
		}
		case SHIELD:
		case WEAPON: {
			final WeaponOrShieldActionKind wak;
			assert weaponOrShieldWieldProposal != null;
			final ItemWithRunics iwr = (ItemWithRunics) item;
			if (i == 0) {
				wak = weaponOrShieldWieldProposal ? WeaponOrShieldActionKind.WIELD
						: WeaponOrShieldActionKind.UNEQUIP;
			} else {
				assert i == 1;
				wak = WeaponOrShieldActionKind.DROP;
			}
			if ((wak == WeaponOrShieldActionKind.UNEQUIP || wak == WeaponOrShieldActionKind.DROP)
					&& iwr.isCursed())
				/* Haha you won't escape */
				openUnequidCursedDialog();
			else
				new WeaponOrShieldSolver(game, iwr, wak).solve();
			return;
		}
		case ARMOR:
			final ArmorActionKind aak;
			assert armorEquipProposal != null;
			if (i == 0)
				aak = armorEquipProposal ? ArmorActionKind.EQUIP : ArmorActionKind.UNEQUIP;
			else {
				assert i == 1;
				aak = ArmorActionKind.DROP;
			}
			if ((aak == ArmorActionKind.UNEQUIP || aak == ArmorActionKind.DROP)
					&& ((ItemWithRunics) item).isCursed())
				openUnequidCursedDialog();
			else
				new ArmorSolver<Color>(game, player, (IArmor) item, aak).solve();
			return;
		}
		throw Utils.newUnmatchedISE(item.getItemKind());
	}

	private void openUnequidCursedDialog() {
		final List<IColoredString<IColor>> text = new ArrayList<>(1);
		text.add(IColoredString.Impl.<IColor> create(game.getGlobal().messages.youCannotUnequipNorDrop(item, true),
				null));
		DescriptionPanel.openWarningDescriptionPanel(game, new DescriptionPanel(text, game) {
			@Override
			protected void atClosing() {
				/* Reopen an ItemActionPanel at closing */
				final ItemActionPanel fresh = new ItemActionPanel(game, player, item);
				game.getMenusManager().openMenuAtMapTopWhat(fresh, true, false);
			}
		});
	}

	/**
	 * @param item
	 * @return The buttons for {@code item}.
	 */
	private static Pair<List<IColoredString<Color>>, Pair<Boolean, Boolean>> getButtonsTextFor(GDXGame game,
			IAnimateElement player, Item item) {
		Boolean weaponOrShieldWieldProposal = null;
		Boolean armorEquipProposal = null;

		final IMessages msgs = game.getGlobal().messages;
		final Color c = game.getColorCenter().getInGameMenusDefaultTextColor();
		final List<IColoredString<Color>> result = Utils.newArrayListWithCapacity(4);

		/* Header */
		final HColorCenter<Color> hcc = game.getColorCenter();
		result.add(hcc.translate(item.presentInInventory(hcc, msgs)));

		switch (item.getItemKind()) {
		case RUNIC:
			/*
			 * Should not happen, because runics should not make it to the
			 * inventory
			 */
			weaponOrShieldWieldProposal = null;
			armorEquipProposal = null;
			for (RunicActionKind action : RunicActionKind.values())
				result.add(IColoredString.Impl.create(msgs.presentRunicActionKind(action), c));
			break;
		case BOMB: {
			weaponOrShieldWieldProposal = null;
			armorEquipProposal = null;
			for (BombActionKind action : BombActionKind.values())
				result.add(IColoredString.Impl.create(msgs.presentBombActionKind(action), c));
			break;
		}
		case POTION: {
			weaponOrShieldWieldProposal = null;
			armorEquipProposal = null;
			for (PotionActionKind action : PotionActionKind.values())
				result.add(IColoredString.Impl.create(msgs.presentPotionActionKind(action), c));
			break;
		}
		case SHIELD:
		case WEAPON: {
			armorEquipProposal = null;
			final WeaponOrShieldActionKind first;
			final boolean unequip = player.getInventory().isInHand(item);
			final boolean cursed;
			if (unequip) {
				first = WeaponOrShieldActionKind.UNEQUIP;
				weaponOrShieldWieldProposal = false;
				cursed = ((ItemWithRunics) item).isCursed();
			} else {
				first = WeaponOrShieldActionKind.WIELD;
				weaponOrShieldWieldProposal = true;
				cursed = false;
			}
			result.add(IColoredString.Impl.create(msgs.presentWeaponOrShieldActionKind(first),
					cursed ? hcc.getDisabledButtonColor() : c));
			result.add(IColoredString.Impl
					.create(msgs.presentWeaponOrShieldActionKind(WeaponOrShieldActionKind.DROP), c));
			break;
		}
		case ARMOR: {
			weaponOrShieldWieldProposal = null;
			final IArmor a = (IArmor) item;
			final ArmorActionKind first;
			if (player.getInventory().wears(a)) {
				first = ArmorActionKind.UNEQUIP;
				armorEquipProposal = false;
			} else {
				first = ArmorActionKind.EQUIP;
				armorEquipProposal = true;
			}
			result.add(IColoredString.Impl.create(msgs.presentArmorActionKind(first), c));
			result.add(IColoredString.Impl.create(msgs.presentArmorActionKind(ArmorActionKind.DROP), c));
			break;
		}
		}
		result.add(IColoredString.Impl.<Color> create(msgs.description(), null));
		result.add(IColoredString.Impl.<Color> create(msgs.cancel(), null));
		return Pair.of(result, Pair.of(weaponOrShieldWieldProposal, armorEquipProposal));
	}
}