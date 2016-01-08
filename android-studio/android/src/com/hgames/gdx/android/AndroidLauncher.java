package com.hgames.gdx.android;

import android.os.Bundle;

import com.badlogic.gdx.backends.android.AndroidApplication;
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration;
import com.hgames.gdx.AndroidOrDesktopPlatformDependent;
import com.hgames.gdx.GdxApplicationAdapter;
import com.hgames.gdx.IPlatformDependent;

public class AndroidLauncher extends AndroidApplication {
	@Override
	protected void onCreate (Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		AndroidApplicationConfiguration config = new AndroidApplicationConfiguration();
		final IPlatformDependent ipd = new AndroidOrDesktopPlatformDependent("ama");
		initialize(new GdxApplicationAdapter(ipd), config);
	}
}
