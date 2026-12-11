package io.github.frequin.deathcapsule;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.Test;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import io.github.frequin.deathcapsule.capsule.Capsule;
import io.github.frequin.deathcapsule.capsule.CapsuleCommand;
import io.github.frequin.deathcapsule.capsule.CapsulePanel;
import io.github.frequin.deathcapsule.capsule.CapsuleSlot;

/** Every text of the mod goes through a {@code death_capsule.} key, in English and in French. */
class TranslationsTest {

	/** Gamerule names and descriptions: keys built by vanilla from the gamerule id, in the mod's namespace. */
	private static final String GAMERULE_PREFIX = "gamerule.death_capsule.";

	private static Map<String, String> load(String language) throws IOException {
		String path = "/assets/death_capsule/lang/" + language + ".json";
		try (InputStream in = TranslationsTest.class.getResourceAsStream(path)) {
			assertNotNull(in, path + " is missing");
			return new Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), new TypeToken<Map<String, String>>() { }.getType());
		}
	}

	@Test
	void englishAndFrenchHaveTheSameKeys() throws IOException {
		assertEquals(load("en_us").keySet(), load("fr_fr").keySet());
	}

	@ParameterizedTest
	@ValueSource(strings = {"en_us", "fr_fr"})
	void allKeysArePrefixedAndTranslated(String language) throws IOException {
		for (Map.Entry<String, String> entry : load(language).entrySet()) {
			assertTrue(entry.getKey().startsWith("death_capsule.") || entry.getKey().startsWith(GAMERULE_PREFIX), entry.getKey());
			assertFalse(entry.getValue().isBlank(), entry.getKey());
		}
	}

	@ParameterizedTest
	@ValueSource(strings = {CapsuleCommand.TITLE_KEY, CapsuleCommand.SPECTATOR_KEY, CapsuleCommand.HARDCORE_KEY, Capsule.CONTAINER_REFUSED_KEY})
	void keysUsedByTheCodeExist(String key) throws IOException {
		assertTrue(load("en_us").containsKey(key), key);
	}

	@Test
	void gameModeRefusalsAreTranslatedIntoFrench() throws IOException {
		assertEquals("La Capsule est inaccessible en spectateur", load("fr_fr").get(CapsuleCommand.SPECTATOR_KEY));
		assertEquals("La Capsule est inactive en hardcore", load("fr_fr").get(CapsuleCommand.HARDCORE_KEY));
	}

	@Test
	void theCollapseButtonTooltipsAreTranslated() throws IOException {
		assertEquals("Masquer la Capsule", load("fr_fr").get(CapsulePanel.HIDE_KEY));
		assertEquals("Afficher la Capsule", load("fr_fr").get(CapsulePanel.SHOW_KEY));
		assertEquals("Hide the Capsule", load("en_us").get(CapsulePanel.HIDE_KEY));
		assertEquals("Show the Capsule", load("en_us").get(CapsulePanel.SHOW_KEY));
	}

	@Test
	void theLockedSlotTooltipIsTranslated() throws IOException {
		assertTrue(load("en_us").containsKey(CapsuleSlot.LOCKED_TOOLTIP_KEY), CapsuleSlot.LOCKED_TOOLTIP_KEY);
	}

	@ParameterizedTest
	@ValueSource(strings = {"slots_peaceful", "slots_easy", "slots_normal", "slots_hard"})
	void everyGameruleHasANameAndADescription(String gamerule) throws IOException {
		Map<String, String> english = load("en_us");
		assertTrue(english.containsKey(GAMERULE_PREFIX + gamerule), gamerule);
		assertTrue(english.containsKey(GAMERULE_PREFIX + gamerule + ".description"), gamerule + ".description");
	}
}
