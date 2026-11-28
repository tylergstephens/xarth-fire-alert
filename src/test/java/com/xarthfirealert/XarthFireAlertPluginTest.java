package com.xarthfirealert;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class XarthFireAlertPluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(XarthFireAlertPlugin.class);
		RuneLite.main(args);
	}
}
