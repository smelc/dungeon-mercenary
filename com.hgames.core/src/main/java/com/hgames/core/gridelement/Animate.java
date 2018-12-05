package com.hgames.core.gridelement;

import java.util.List;

import com.hgames.core.Global;
import com.hgames.core.IRace;
import com.hgames.core.Utils;
import com.hgames.core.attack.attacker.AttackerKind;
import com.hgames.core.color.IFGColorProvider;
import com.hgames.core.effect.EffectKind;
import com.hgames.core.effect.ProtectionEffect;
import com.hgames.core.grid.Constants;
import com.hgames.core.group.IGroup;
import com.hgames.core.item.IRunic.RunicKind;
import com.hgames.core.item.Item;
import com.hgames.core.item.inventory.IInventory;
import com.hgames.core.item.ring.RingKind;
import com.hgames.core.item.spell.Spell;
import com.hgames.core.item.weapon.Weapon;
import com.hgames.core.item.weapon.Weapon.RangedWeaponKind;
import com.hgames.core.level.Level;
import com.hgames.core.lighting.LightSourceKind;
import com.hgames.core.monster.AI;
import com.hgames.core.monster.IGuardable;
import com.hgames.core.monster.MKind;
import com.hgames.core.team.Team;
import com.hgames.lib.color.IColor;
import com.hgames.rhogue.Tags;

import squidpony.squidmath.Coord;

/**
 * @author smelC
 */
public final class Animate implements IAnimate {

	/**
	 * Used even for players. We record the (presumed) target of a player in there,
	 * so that allies of players can use it.
	 */
	protected final AI ai;
	protected short attack;
	protected final /* @Nullable */Attributes attrs;

	protected int delayModifier = 0;
	protected /*@Nullable*/ Item drop;
	protected short evasion;

	// FIXME CH use a short
	protected int fullHealth;
	protected/* @Nullable */IGroup group;

	// FIXME CH use a short
	protected int health;

	protected IInventory inventory;

	protected Level<?, ?> level;
	/* Can be unfinalized for polymorphism */
	protected final MKind mkind;

	protected final IRace race;

	protected Team team;

	protected int x;

	protected int y;

	private static final long serialVersionUID = -8298592408501369825L;

	/**
	 * An element, at {@code (0,0)}.
	 * 
	 * @param health
	 *            The element's starting (and maximum) health.
	 * @param attack
	 *            The melee/archery skill
	 * @param evasion
	 *            The evasion value
	 */
	public Animate(IRace race, MKind mkind, int health, short attack, short evasion,
			Team team,
			AI ai, /* @Nullable */ Attributes attrs) {
		this.race = race;
		this.mkind = mkind;
		this.attack = attack;
		this.evasion = evasion;
		this.x = 0;
		this.y = 0;
		this.health = health;
		this.fullHealth = health;
		this.team = team;
		assert ai != null;
		this.ai = ai;
		this.attrs = attrs == null ? Attributes.newEmpty(mkind) : attrs;
	}

	@Override
	public void dealDamage(int amount, boolean useProtectionIfAny) {
		if (amount < 0)
			Global.errLog(Tags.COMBAT, "Dealing a negative amount of damages: " + amount + ". Weird, but doing it.");
		final ProtectionEffect pe = useProtectionIfAny ? attrs.getProtectionEffect() : null;
		if (pe == null)
			this.health -= amount;
		else {
			final int absorb = pe.getAbsorb();
			final int reduction = Math.min(amount, absorb);
			pe.addToAbsorb(-reduction);
			if (pe.shouldBeRemoved())
				attrs.removeEffect(EffectKind.PROTECTION);
			this.health -= (amount - reduction);
		}
	}

	@Override
	public boolean ensureCoord(int ensuredX, int ensuredY) {
		final boolean result = this.x == ensuredX && this.y == ensuredY;
		setX(ensuredX);
		setY(ensuredY);
		return result;
	}

	@Override
	public boolean ensureLevel(Level<?, ?> l) {
		final boolean result = this.level == l;
		this.level = l;
		return result;
	}

	@Override
	public AI getAI() {
		return ai;
	}

	@Override
	public short getAttack() {
		return attack;
	}

	@Override
	public final AttackerKind getAttackerKind() {
		return AttackerKind.ANIMATE_ELEMENT;
	}

	@Override
	public Attributes getAttributes() {
		return attrs;
	}

	@Override public int getDelay() { return race.getDelay() + delayModifier; }
	@Override public Item getDrop() { return drop; }

	@Override
	public short getEvasion() {
		return evasion;
	}

	@Override
	public final IFGColorProvider.FGColorProviderKind getFGColorProviderKind() {
		return IFGColorProvider.FGColorProviderKind.ANIMATE;
	}

	@Override
	public int getFullHealth() {
		return fullHealth;
	}

	@Override
	public/* @Nullable */IGroup getGroup() {
		return group;
	}

	@Override
	public int getHealth() {
		return health;
	}

	@Override
	public int getHealthAndProtection() {
		final ProtectionEffect pe = attrs.getProtectionEffect();
		// Math.max is a defense
		return getHealth() + (pe == null ? 0 : Math.max(0, pe.getAbsorb()));
	}

	@Override
	public IInventory getInventory() {
		return inventory;
	}

	@Override
	public final /* @Nullable */ Level<?, ?> getLevel() {
		return level;
	}

	@Override
	public /* @Nullable */ IColor getLightColor() {
		final AnimateLightSourceKind alsk = getLightSourceKind(true);
		return alsk == null ? null : alsk.getColor();
	}

	@Override
	public int getLightIntensity() {
		final AnimateLightSourceKind alsk = getLightSourceKind(true);
		return alsk == null ? 0 : alsk.getIntensity();
	}

	@Override
	public LightSourceKind getLightSourceKind() {
		return LightSourceKind.ANIMATE;
	}

	@Override
	public MKind getMonsterKind() {
		return mkind;
	}

	@Override
	public final MovableKind getMovableKind() {
		return MovableKind.ANIMATE;
	}

	@Override
	public int getPreferredAttackDistance() {
		if (isPlayer()) {
			Global.errLog(Tags.GAME, "getPreferredAttackDistance should not be called on a player");
			return 1;
		}

		if (attrs != null && attrs.hasBloodLust())
			/* Blood lusted monsters go to contact! */
			return 1;

		final Weapon w1 = inventory == null ? null : inventory.getFirstWieldedWeapon();
		final Weapon w2 = inventory == null ? null : inventory.getSecondWieldedWeapon();
		final RangedWeaponKind rwk1 = w1 == null ? null : w1.getWeaponKind().toRangedWeaponKind();
		final RangedWeaponKind rwk2 = w2 == null ? null : w2.getWeaponKind().toRangedWeaponKind();
		final int rd1 = rwk1 == null ? -1 : rwk1.getMaxDistance();
		final int rd2 = rwk2 == null ? -1 : rwk2.getMaxDistance();

		int rangedAttacksDistanceSum = 0;
		int rangedAttacksArity = 0;

		if (0 <= rd1) {
			rangedAttacksDistanceSum += rd1;
			rangedAttacksArity += 1;
		}
		if (0 <= rd2) {
			rangedAttacksDistanceSum += rd2;
			rangedAttacksArity += 1;
		}

		if (0 < rangedAttacksArity) {
			/* This animate has 1 or 2 ranged weapons. Using them for preferred distance */
			return rangedAttacksDistanceSum / rangedAttacksArity;
		}

		if (attrs != null && attrs.hasSpellBook()) {
			for (Spell spell : attrs.spellBook.getSpells()) {
				rangedAttacksDistanceSum += (spell.getCastDistance(this) / 2);
				rangedAttacksArity++;
			}
		}

		if (rangedAttacksArity == 0) return 1;
		else return Math.max(1, rangedAttacksDistanceSum / rangedAttacksArity);
	}

	@Override
	public IRace getRace() {
		return race;
	}

	@Override
	public final RightPartKind getRightPartKind() {
		return RightPartKind.ANIMATE_ELEMENT;
	}

	@Override
	public double getSightDistance() {
		final double base = race.getSightDistance();
		return base +
				(inventory == null ? 0 :
					(inventory.getSumOfWornRings(RingKind.SIGHT) * RingKind.SIGHT_MULTIPLIER));
	}

	@Override
	public /* @Nullable */ IColor getStaticLightColor() {
		final AnimateLightSourceKind alsk = getLightSourceKind(false);
		return alsk == null ? null : alsk.getColor();
	}

	@Override
	public char getSymbol() {
		return isDead() ? Constants.CORPSE : mkind.getSymbol();
	}

	@Override
	public Team getTeam() {
		return team;
	}

	@Override
	public final int getThrowCastDistance() {
		return (int) Math.ceil(getSightDistance());
	}

	@Override
	public int getX() {
		return x;
	}

	@Override
	public int getY() {
		return y;
	}

	@Override
	public boolean hasAttributes() {
		return attrs != null;
	}

	@Override
	public boolean hasCoord() {
		return level != null && level.grid.isInGrid(x, y);
	}

	@Override
	public boolean hasGroup() {
		return group != null;
	}

	@Override
	public final boolean hasLevel() {
		return level != null;
	}

	@Override
	public final boolean isAt(Coord c) {
		return x == c.x && y == c.y;
	}

	@Override
	public boolean isDead() {
		return health <= 0;
	}

	@Override
	public boolean isImmuneTo(RunicKind rk, boolean considerDynamics) {
		switch (rk) {
		case POISON:
			if (considerDynamics && attrs != null && attrs.hasEffect(EffectKind.POISON_IMMUNE))
				return true;
			if (mkind.isAnimatedPurelyByMagic)
				return true;
			break;
		case QUIETUS:
		case VAMPIRISM:
			if (mkind.isAnimatedPurelyByMagic)
				return true;
			break;
		case DRAGON_SLAYING:
		case FORCE:
		case LIGHTNING:
		case ORC_N_GOBS_N_TROLLS_SLAYING:
		case PARALYSIS:
		case UNDEAD_SLAYING:
		case VANILLA:
			break;
		}
		return getRace().isImmuneTo(rk);
	}

	@Override
	public boolean isMostlyContactFighter() {
		if (isPlayer()) {
			Global.errLog(Tags.GAME, "isMostlyContactFighter should not be called on a player");
			/* Whatever */
			return false;
		}

		if (inventory != null) {
			final /* @Nullable */ Weapon w1 = inventory.getFirstWieldedWeapon();
			if (w1 != null && w1.getWeaponKind().isRangedWeapon())
				return false;
			final /* @Nullable */ Weapon w2 = inventory.getSecondWieldedWeapon();
			if (w2 != null && w2.getWeaponKind().isRangedWeapon())
				return false;
		}

		if (attrs == null || attrs.spellBook == null)
			/* Not a spellcaster */
			return true;

		/*
		 * Now we continue with monsters that have spells, but are contact fighters
		 * nonetheless. Other cases should have been handled before.
		 */

		switch (mkind) {
		case CERBERUS:
		case DRAGON_BLACK:
		case DRAGON_BLUE_BABY:
		case DRAGON_BLUE:
		case DRAGON_GOLD:
		case DRAGON_GREEN_BABY:
		case DRAGON_GREEN:
		case DRAGON_RED:
		case KNIGHT_BLUE:
		case KOBOLD_WINGED:
		case BOUNTY_HUNTRESS:
		case YOUNG_VAMPIRE:
			/* Those have a spellbook, but are nonetheless contact fighters */
			return true;
		case DEATH_MAGE:
			/* This one's main spell is an adjacency one */
			return true;
		case BANSHEE:
		case BAT:
		case SPIDER_MOTHER:
		case PINK_ARCHER:
		case CHAOS_DANCER:
		case CHAOS_DOG:
		case CHAOS_DWARF_HANDGUNNER:
		case CHAOS_FAIRY:
		case DWARF_HANDGUNNER: case DWARF_MINER:
		case FAIRY:
		case GARGOYLE:
		case GHOUL:
		case GOBLIN: case GOBLIN_ARCHER: case GOBLIN_ASSASSIN: case GOBLIN_KING:
		case GOBLIN_MECHANIC: case GOBLIN_NECROMANCER: case GOBLIN_NINJA: case GOBLIN_QUEEN:
		case HUMAN_ARCHER: case HUMAN_DRUID: case HUMAN_FIGHTER: case HUMAN_MAGE: case HUMAN_PRIEST:
		case KNIGHT:
		case KOBOLD: case KOBOLD_SPEARMAN: case KOBOLD_WIZARD:
		case MASTER_OF_RATS:
		case LICH:
		case MOUNTAIN_TROLL:
		case MUD_GOLEM:
		case OGRE: case OGRE_ARTILLERYMAN: case OGRE_SHAMAN:
		case ORC: case ORC_CROSSBOWMAN: case ORC_SHAMAN: case ORC_WITCH: case ORC_WARRIOR:
		case PLAYER:
		case POISON_WORM:
		case RAT:
		case SKELETON:
		case SKELETON_ARCHER: case SKELETON_GIANT: case SKELETON_KING:
		case SKELETON_SOLDIER: case SKELETON_SORCERER: case SKELETON_WARRIOR:
		case TOTEM_FURY: case TOTEM_HASTE: case TOTEM_REGENERATION: case TOTEM_SLOWNESS: case TOTEM_TOUGHNESS:
		case TROLL:
		case UNICORN:
		case WHITE_GHOST:
		case SPIDER_BLACK: case SPIDER_EGG: case SPIDER_GREEN: case SPIDER_PINK: case SPIDER_WHITE:
		case TREELING:
			/*
			 * The default, if 'true' should be returned; it should have been handled
			 * before.
			 */
			return false;
		}
		throw Utils.newUnmatchedISE(mkind);
	}

	@Override
	public boolean isPlayer() {
		return mkind == MKind.PLAYER;
	}

	@Override
	public final void kill() {
		this.health = 0;
	}

	@Override public void setAttack(short val) { this.attack = val; }

	@Override
	public final boolean setCoord(Coord c) {
		setXY(c.x, c.y);
		return true;
	}

	@Override
	public void setDrop(Item item) {
		this.drop = item;
	}

	@Override public void setEvasion(short val) { this.evasion = val; }

	@Override
	public void setFullHealth(int fh) {
		this.fullHealth = fh;
	}

	@Override
	public void setGroup(IGroup group) {
		this.group = group;
	}

	@Override
	public void setHealth(int h) {
		if (h <= fullHealth)
			this.health = h;
		else {
			Global.errLog(Tags.GAME, "Trying to set " + this + "'s health to " + h + ", but its full health is "
					+ fullHealth + ", hence clamping it.");
			this.health = fullHealth;
		}
	}

	@Override
	public void setInventory(IInventory i) {
		assert i != null;
		this.inventory = i;
	}

	@Override
	public void setLevel(Level<?, ?> level) {
		this.level = level;
	}

	@Override
	public void setTeam(Team team) {
		this.team = team;
	}

	@Override
	public boolean setX(int x) {
		this.x = x;
		return true;
	}

	@Override
	public void setXY(int x, int y) {
		this.x = x;
		this.y = y;
	}

	@Override
	public boolean setY(int y) {
		this.y = y;
		return true;
	}

	@Override
	public final Coord toCoord() {
		return Coord.get(getX(), getY());
	}

	@Override
	public final Object toFGColorProvider() {
		return this;
	}

	@Override
	public/* @Nullable */IGuardable toIGuardable() {
		return isDead() ? IGuardable.GUARDABLE_CORPSE : null;
	}

	@Override
	public String toString() {
		final StringBuilder result = new StringBuilder();
		result.append(getMonsterKind());
		result.append(" (");
		result.append(getSymbol());
		result.append(") at ");
		result.append(x);
		result.append(",");
		result.append(y);
		result.append(" [");
		result.append(health);
		result.append("/");
		result.append(fullHealth);
		result.append("]");
		result.append(" at depth " + (level == null ? "?" : String.valueOf(level.getIdentifier())) + " ");
		result.append("(ai:" + ai.toString() + ")");
		result.append(" ");
		if (Global.EXTRA_DEBUG) {
			final List<Coord> path = ai.getPath();
			if (path != null)
				result.append(" " + path.toString() + " ");
		}
		result.append(Integer.toHexString(hashCode()));
		return result.toString();
	}

	@Override
	public boolean triggersTelepathy() {
		return !isDead() && getMonsterKind() != MKind.PLAYER;
	}

	private /* @Nullable */ AnimateLightSourceKind getLightSourceKind(boolean considerNegation) {
		AnimateLightSourceKind alsk = getMonsterKind().getLightSourceKind();
		if (alsk != null && considerNegation && alsk.isRemovedByNegation() && Animates.isNegated(this))
			alsk = null;
		return alsk;
	}

}