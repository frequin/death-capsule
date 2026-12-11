package io.github.frequin.deathcapsule;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

/** The refusal message is translated into English and French; the fallback is the English text. */
class ClientRequirementLangTest {

	@ParameterizedTest
	@ValueSource(strings = {"en_us", "fr_fr"})
	void theRefusalMessageIsTranslated(String lang) throws IOException {
		String path = "/assets/death_capsule/lang/" + lang + ".json";
		try (InputStream in = getClass().getResourceAsStream(path)) {
			assertTrue(in != null, path + " is missing");
			String json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
			assertTrue(json.contains("\"" + ClientRequirement.REFUSAL_KEY + "\""),
					path + " has no entry for " + ClientRequirement.REFUSAL_KEY);
		}
	}

	@Test
	void theFallbackIsTheEnglishText() throws IOException {
		try (InputStream in = getClass().getResourceAsStream("/assets/death_capsule/lang/en_us.json")) {
			Map<String, String> english = new Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8),
					new TypeToken<Map<String, String>>() { }.getType());
			assertEquals(english.get(ClientRequirement.REFUSAL_KEY), ClientRequirement.REFUSAL_FALLBACK);
		}
	}

}
