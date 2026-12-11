package io.github.frequin.deathcapsule.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Room for the Panel beside the inventory when the recipe book is open on its left. */
class RecipeBookLayoutTest {

	@Test
	void onAWideScreenTheBookInventoryAndPanelAreCentredTogether() {
		int width = 483;
		int shift = RecipeBookLayout.shift(width);
		int left = RecipeBookLayout.bookLeft(width) - shift;
		int right = RecipeBookLayout.panelRight(width) - shift;
		assertTrue(left >= 0, "the recipe book tabs go off the left edge");
		assertTrue(right <= width, "the Panel goes off the right edge");
		assertTrue(Math.abs(left - (width - right)) <= 1, "not centred: " + left + " left, " + (width - right) + " right");
	}

	@ParameterizedTest
	@ValueSource(ints = {200, 378, 379, 400, 424})
	void whenTheGroupIsWiderThanTheScreenThePanelDoesNotFit(int width) {
		assertFalse(RecipeBookLayout.fits(width));
		assertEquals(0, RecipeBookLayout.shift(width));
	}

	@ParameterizedTest
	@ValueSource(ints = {425, 483, 640, 960})
	void fromTheWidthOfTheGroupThePanelFits(int width) {
		assertTrue(RecipeBookLayout.fits(width));
		assertTrue(RecipeBookLayout.panelRight(width) - RecipeBookLayout.shift(width) <= width);
	}
}
