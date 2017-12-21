package com.hgames.core.effect;

/**
 * @author smelC
 */
public class Effects {

	public static final ContextualEffect MASTER_OF_RATS_POISONOUS_EFFECT = new NOPContextualEffect(
			EffectKind.MASTER_OF_RATS_POISONOUS);

	/**
	 * The singleton value associated to {@link EffectKind#TOTEM_FURY} in
	 * {@link Attributes}.
	 */
	public static final ContextualEffect TOTEM_FURY_EFFECT = new NOPContextualEffect(EffectKind.TOTEM_FURY);
	public static final ContextualEffect TOTEM_REGENERATION_EFFECT = new NOPContextualEffect(
			EffectKind.TOTEM_REGENERATION);
	public static final ContextualEffect TOTEM_SLOWNESS_EFFECT = new NOPContextualEffect(EffectKind.TOTEM_SLOWNESS);
	public static final ContextualEffect TOTEM_HASTE_EFFECT = new NOPContextualEffect(EffectKind.TOTEM_HASTE);
	public static final ContextualEffect TOTEM_TOUGHNESS_EFFECT = new NOPContextualEffect(EffectKind.TOTEM_TOUGHNESS);

}
