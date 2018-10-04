package com.hgames.core.persistent;

/* Don't rename me, names are used in values of preferences */
public enum BloodSpatterLevel {
	A_BIT,
	FULL,
	NONE;

	public String getPreferenceValue() {
		return name();
	}

	public static BloodSpatterLevel getDefault() {
		return BloodSpatterLevel.FULL;
	}
}
