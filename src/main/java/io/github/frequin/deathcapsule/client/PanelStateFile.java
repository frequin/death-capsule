package io.github.frequin.deathcapsule.client;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.UUID;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import io.github.frequin.deathcapsule.DeathCapsule;

/**
 * Client-side state file remembering, per player, whether the Capsule panel is collapsed. Not a setting: a small
 * properties file (player UUID to {@code true} when collapsed), read once at client start and rewritten on each
 * change. A missing, corrupt or unwritable file never fails: the panel is then expanded, and a change still holds
 * for the session.
 */
@Environment(EnvType.CLIENT)
public final class PanelStateFile {

	private static final Logger LOGGER = LogManager.getLogger(DeathCapsule.MOD_ID);

	private final Path file;
	private final Properties collapsed;

	private PanelStateFile(Path file, Properties collapsed) {
		this.file = file;
		this.collapsed = collapsed;
	}

	/** The state stored in {@code file}; all panels expanded if the file is missing or unreadable. */
	public static PanelStateFile read(Path file) {
		Properties collapsed = new Properties();
		if (Files.exists(file)) {
			try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
				collapsed.load(reader);
			} catch (IOException | IllegalArgumentException e) {
				LOGGER.warn("Ignoring unreadable Capsule panel state file {}: {}", file, e.toString());
				collapsed.clear();
			}
		}
		return new PanelStateFile(file, collapsed);
	}

	/** Whether {@code player} collapsed the panel. */
	public boolean isCollapsed(UUID player) {
		return Boolean.parseBoolean(collapsed.getProperty(player.toString()));
	}

	/** Remembers whether {@code player} collapsed the panel, and saves the file. */
	public void setCollapsed(UUID player, boolean isCollapsed) {
		if (isCollapsed) {
			collapsed.setProperty(player.toString(), "true");
		} else {
			collapsed.remove(player.toString());
		}
		try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
			collapsed.store(writer, "Death Capsule: collapsed Capsule panels (client state, not a setting)");
		} catch (IOException e) {
			LOGGER.warn("Could not save the Capsule panel state file {}: {}", file, e.toString());
		}
	}
}
