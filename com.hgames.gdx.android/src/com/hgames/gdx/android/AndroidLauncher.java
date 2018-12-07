package com.hgames.gdx.android;

import android.os.Bundle;

import com.badlogic.gdx.backends.android.AndroidApplication;
import com.badlogic.gdx.backends.android.AndroidApplicationConfiguration;
import com.hgames.gdx.closed.AndroidOrDesktopPlatformDependent;
import com.hgames.gdx.closed.GdxApplicationAdapter;
import com.hgames.gdx.closed.PlatformDependent;

public class AndroidLauncher extends AndroidApplication {
	@Override
	protected void onCreate (Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		AndroidApplicationConfiguration config = new AndroidApplicationConfiguration();

		final String[] cmdLine = null;
		final PlatformDependent ipd = new AndroidOrDesktopPlatformDependent(cmdLine);
		initialize(new GdxApplicationAdapter(ipd, cmdLine), config);
	}
}
