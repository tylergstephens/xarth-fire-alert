package com.xarthfirealert;

import com.google.inject.Provides;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ScheduledExecutorService;
import javax.inject.Inject;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.GameObject;
import net.runelite.api.GameState;
import net.runelite.api.Player;
import net.runelite.api.Point;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.events.GameObjectDespawned;
import net.runelite.api.events.GameObjectSpawned;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.client.audio.AudioPlayer;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.util.Filepath;

/**
 * Alerts the player while they are standing on an already-active Xarth arena fire.
 * It only reacts to fire that currently exists under the player; it never predicts
 * where fire will appear or spread.
 */
@Slf4j
@PluginDescriptor(
	name = "Xarth Fire Alert",
	internalName = "xarthfirealert",
	description = "Alerts you while you are standing in Xarth's arena fire",
	tags = {"xarth", "fire", "fractured archive", "raid", "alert", "burn"}
)
public class XarthFireAlertPlugin extends Plugin
{
	// TFA_XARTH_ARENAFIRE. Hardcoded until the gameval constant ships in a RuneLite release.
	private static final int XARTH_ARENA_FIRE = 62713;

	// In-game sound effect IDs (gameval SoundEffectID)
	private static final int SOUND_BEEP = 1041; // PIN_BEEP
	private static final int SOUND_BELL = 2192; // BELL

	@Inject
	private Client client;

	@Inject
	private XarthFireAlertConfig config;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private XarthFireAlertOverlay overlay;

	@Inject
	private AudioPlayer audioPlayer;

	@Inject
	private ScheduledExecutorService executor;

	// Fire objects currently in the scene, tracked via spawn/despawn events
	private final Set<GameObject> fires = new HashSet<>();

	@Getter
	private boolean standingInFire;
	private int ticksInFire;

	@Override
	protected void startUp()
	{
		overlayManager.add(overlay);
		// Create the custom sound folder so players can find it
		executor.execute(() ->
		{
			try
			{
				getPluginDirectory().createDirectories();
			}
			catch (Exception e)
			{
				log.debug("Could not create plugin directory", e);
			}
		});
	}

	@Override
	protected void shutDown()
	{
		overlayManager.remove(overlay);
		fires.clear();
		standingInFire = false;
		ticksInFire = 0;
	}

	@Subscribe
	public void onGameObjectSpawned(GameObjectSpawned event)
	{
		GameObject obj = event.getGameObject();
		if (obj.getId() == XARTH_ARENA_FIRE)
		{
			fires.add(obj);
		}
	}

	@Subscribe
	public void onGameObjectDespawned(GameObjectDespawned event)
	{
		fires.remove(event.getGameObject());
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		// Scene is rebuilt on loading; spawn events will re-add any fires still present
		if (event.getGameState() == GameState.LOADING || event.getGameState() == GameState.LOGIN_SCREEN)
		{
			fires.clear();
			standingInFire = false;
			ticksInFire = 0;
		}
	}

	@Subscribe
	public void onGameTick(GameTick tick)
	{
		standingInFire = isPlayerOnFire();

		if (!standingInFire)
		{
			ticksInFire = 0;
			return;
		}

		ticksInFire++;
		if (!config.playSound())
		{
			return;
		}

		boolean justEntered = ticksInFire == 1;
		boolean repeatDue = config.repeatSound() && (ticksInFire - 1) % config.repeatInterval() == 0;
		if (justEntered || repeatDue)
		{
			playAlert();
		}
	}

	private void playAlert()
	{
		int volume = config.volume();
		if (volume <= 0)
		{
			return;
		}

		switch (config.sound())
		{
			case BELL:
				client.playSoundEffect(SOUND_BELL, volume * 127 / 100);
				break;
			case CUSTOM:
				playCustomSound(volume);
				break;
			case BEEP:
			default:
				client.playSoundEffect(SOUND_BEEP, volume * 127 / 100);
				break;
		}
	}

	private void playCustomSound(int volume)
	{
		String fileName = config.customSoundFile().trim();
		// Convert 0-100% to decibels for the audio player
		float gain = (float) (20 * Math.log10(volume / 100.0));

		// Disk access must not happen on the client thread
		executor.execute(() ->
		{
			try
			{
				Filepath file = getPluginDirectory().joinSegment(fileName);
				if (!file.isFile())
				{
					log.debug("Custom sound not found: {}", file);
					return;
				}
				audioPlayer.play(file, gain);
			}
			catch (Exception e)
			{
				log.debug("Could not play custom sound {}", fileName, e);
			}
		});
	}

	private boolean isPlayerOnFire()
	{
		if (fires.isEmpty())
		{
			return false;
		}

		Player player = client.getLocalPlayer();
		if (player == null)
		{
			return false;
		}

		LocalPoint lp = player.getLocalLocation();
		if (lp == null)
		{
			return false;
		}

		int x = lp.getSceneX();
		int y = lp.getSceneY();
		int plane = client.getTopLevelWorldView().getPlane();

		for (GameObject fire : fires)
		{
			if (fire.getPlane() != plane)
			{
				continue;
			}

			Point min = fire.getSceneMinLocation();
			Point max = fire.getSceneMaxLocation();
			if (x >= min.getX() && x <= max.getX() && y >= min.getY() && y <= max.getY())
			{
				return true;
			}
		}
		return false;
	}

	@Provides
	XarthFireAlertConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(XarthFireAlertConfig.class);
	}
}
