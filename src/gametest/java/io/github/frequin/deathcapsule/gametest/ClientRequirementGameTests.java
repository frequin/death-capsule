package io.github.frequin.deathcapsule.gametest;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;

import io.github.frequin.deathcapsule.ClientRequirement;

/** The mod is required on the client: a client that does not announce it is refused with a clear message. */
public class ClientRequirementGameTests {

	@GameTest
	public void aClientWithoutTheModIsRefusedWithAClearMessage(GameTestHelper helper) {
		Component message = ClientRequirement.refusal(false).orElse(null);
		helper.assertTrue(message != null, "a client without the mod must be refused");
		helper.assertTrue(message.getContents() instanceof TranslatableContents t
				&& t.getKey().equals("death_capsule.disconnect.client_required")
				&& "Death Capsule must be installed on the client to join this server.".equals(t.getFallback()),
				"the refusal must use the death_capsule key with an English fallback, got " + message);
		helper.succeed();
	}

	@GameTest
	public void aClientWithTheModIsLetIn(GameTestHelper helper) {
		helper.assertTrue(ClientRequirement.refusal(true).isEmpty(), "a client with the mod must be let in");
		helper.succeed();
	}

}
