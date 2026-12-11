package io.github.frequin.deathcapsule.gametest;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.commands.CommandSource;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;

/** Command feedback receiver that records what a command tells its caller. */
final class CapturedMessages implements CommandSource {

	private final List<Component> messages = new ArrayList<>();

	@Override
	public void sendSystemMessage(Component message) {
		messages.add(message);
	}

	@Override
	public boolean acceptsSuccess() {
		return true;
	}

	@Override
	public boolean acceptsFailure() {
		return true;
	}

	@Override
	public boolean shouldInformAdmins() {
		return false;
	}

	/** Whether the command told its caller nothing. */
	boolean isEmpty() {
		return messages.isEmpty();
	}

	/** Whether a recorded message uses the translation key {@code key}, anywhere in its tree. */
	boolean contains(String key) {
		return messages.stream().anyMatch(message -> uses(message, key));
	}

	private static boolean uses(Component component, String key) {
		if (component.getContents() instanceof TranslatableContents translatable && translatable.getKey().equals(key)) {
			return true;
		}
		return component.getSiblings().stream().anyMatch(sibling -> uses(sibling, key));
	}
}
