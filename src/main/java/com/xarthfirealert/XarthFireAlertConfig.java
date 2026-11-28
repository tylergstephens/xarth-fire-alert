package com.xarthfirealert;

import java.awt.Color;
import net.runelite.client.config.Alpha;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Range;

@ConfigGroup(XarthFireAlertConfig.GROUP)
public interface XarthFireAlertConfig extends Config
{
	String GROUP = "xarthfirealert";

	enum AlertSound
	{
		BEEP,
		BELL,
		CUSTOM
	}

	@ConfigSection(
		name = "Sound",
		description = "Sound alert settings",
		position = 0
	)
	String soundSection = "sound";

	@ConfigSection(
		name = "Pop-up",
		description = "On-screen warning settings",
		position = 1
	)
	String popupSection = "popup";

	// ---- Sound ----

	@ConfigItem(
		keyName = "playSound",
		name = "Play sound",
		description = "Play a sound when you step into fire",
		position = 0,
		section = soundSection
	)
	default boolean playSound()
	{
		return true;
	}

	@ConfigItem(
		keyName = "sound",
		name = "Sound",
		description = "Beep or Bell use in-game sounds. Custom plays your own .wav file (see 'Custom sound file')",
		position = 1,
		section = soundSection
	)
	default AlertSound sound()
	{
		return AlertSound.BEEP;
	}

	@ConfigItem(
		keyName = "customSoundFile",
		name = "Custom sound file",
		description = "Name of a .wav file placed in .runelite/plugin-data/xarthfirealert/ (e.g. alert.wav). Used when Sound is set to Custom",
		position = 2,
		section = soundSection
	)
	default String customSoundFile()
	{
		return "alert.wav";
	}

	@Range(min = 0, max = 100)
	@ConfigItem(
		keyName = "volume",
		name = "Volume (%)",
		description = "Volume of the alert sound",
		position = 3,
		section = soundSection
	)
	default int volume()
	{
		return 80;
	}

	@ConfigItem(
		keyName = "repeatSound",
		name = "Repeat sound",
		description = "Keep playing the sound while you stay in fire, instead of once per step in",
		position = 4,
		section = soundSection
	)
	default boolean repeatSound()
	{
		return false;
	}

	@Range(min = 1, max = 10)
	@ConfigItem(
		keyName = "repeatInterval",
		name = "Repeat interval (ticks)",
		description = "How often to repeat the sound while in fire. 1 tick = 0.6 seconds",
		position = 5,
		section = soundSection
	)
	default int repeatInterval()
	{
		return 2;
	}

	// ---- Pop-up ----

	@ConfigItem(
		keyName = "showPopup",
		name = "Show pop-up",
		description = "Show an on-screen warning above the chatbox while you are standing in fire. Hold Alt and drag it to move it",
		position = 0,
		section = popupSection
	)
	default boolean showPopup()
	{
		return true;
	}

	@Range(min = 10, max = 48)
	@ConfigItem(
		keyName = "popupTextSize",
		name = "Text size",
		description = "Size of the pop-up text. The box grows with it",
		position = 1,
		section = popupSection
	)
	default int popupTextSize()
	{
		return 18;
	}

	@ConfigItem(
		keyName = "popupTextColor",
		name = "Text color",
		description = "Color of the pop-up text",
		position = 2,
		section = popupSection
	)
	default Color popupTextColor()
	{
		return Color.WHITE;
	}

	@Alpha
	@ConfigItem(
		keyName = "popupBackgroundColor",
		name = "Background color",
		description = "Color (and transparency) of the pop-up box",
		position = 3,
		section = popupSection
	)
	default Color popupBackgroundColor()
	{
		return new Color(170, 20, 20, 210);
	}
}
