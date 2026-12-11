package io.github.frequin.deathcapsule.client;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** The client-side state file remembering, per player, whether the Capsule panel is collapsed. */
class PanelStateFileTest {

	private static final UUID ALEX = UUID.fromString("6ab43178-89fd-4905-97f6-0f67d9d76fd9");
	private static final UUID STEVE = UUID.fromString("853c80ef-3c37-49fd-aa49-938b674adae6");

	@TempDir
	Path dir;

	@Test
	void withoutAFileThePanelIsExpanded() {
		assertFalse(PanelStateFile.read(dir.resolve("state.properties")).isCollapsed(ALEX));
	}

	@Test
	void aCollapsedPanelStaysCollapsedAfterARestart() {
		Path file = dir.resolve("state.properties");
		PanelStateFile.read(file).setCollapsed(ALEX, true);

		assertTrue(PanelStateFile.read(file).isCollapsed(ALEX));
	}

	@Test
	void theStateIsKeptPerPlayer() {
		Path file = dir.resolve("state.properties");
		PanelStateFile.read(file).setCollapsed(ALEX, true);

		assertFalse(PanelStateFile.read(file).isCollapsed(STEVE));
	}

	@Test
	void anExpandedPanelStaysExpandedAfterARestart() {
		Path file = dir.resolve("state.properties");
		PanelStateFile state = PanelStateFile.read(file);
		state.setCollapsed(ALEX, true);
		state.setCollapsed(ALEX, false);

		assertFalse(PanelStateFile.read(file).isCollapsed(ALEX));
	}

	@Test
	void aCorruptFileReadsAsExpandedAndIsReplacedOnTheNextChange() throws IOException {
		Path file = dir.resolve("state.properties");
		Files.writeString(file, "6ab43178-89fd-4905-97f6-0f67d9d76fd9=\\uZZZZ\n\u0000\u00ff garbage");

		PanelStateFile state = PanelStateFile.read(file);
		assertFalse(state.isCollapsed(ALEX));

		state.setCollapsed(ALEX, true);
		assertTrue(PanelStateFile.read(file).isCollapsed(ALEX));
	}

	@Test
	void anUnreadableOrUnwritableFileNeverFailsAndKeepsTheStateForTheSession() {
		Path directory = dir.resolve("state.properties");
		assertDoesNotThrow(() -> Files.createDirectory(directory));

		PanelStateFile state = PanelStateFile.read(directory);
		assertFalse(state.isCollapsed(ALEX));

		state.setCollapsed(ALEX, true);
		assertTrue(state.isCollapsed(ALEX));
	}
}
