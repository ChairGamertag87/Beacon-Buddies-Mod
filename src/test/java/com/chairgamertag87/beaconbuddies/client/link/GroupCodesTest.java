package com.chairgamertag87.beaconbuddies.client.link;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import java.util.Locale;

class GroupCodesTest {
	@Test
	void generatedCodesSurviveLowercase() {
		for (int i = 0; i < 1000; i++) {
			String code = GroupCodes.generate();
			assertEquals(GroupCodes.LENGTH, code.length());
			assertEquals(code, GroupCodes.normalize(code.toLowerCase(Locale.ROOT)));
		}
		assertNotEquals(GroupCodes.generate(), GroupCodes.generate());
	}

	@Test
	void alphabetHasNoAmbiguousCharacter() {
		for (char c : "01ILO".toCharArray()) {
			assertTrue(GroupCodes.ALPHABET.indexOf(c) < 0);
		}
	}

	@Test
	void normalizeAcceptsSpacesAndDashes() {
		assertEquals("ABCD2345", GroupCodes.normalize(" abcd-2345 "));
	}

	@Test
	void normalizeRejectsInvalidCodes() {
		assertNull(GroupCodes.normalize(null));
		assertNull(GroupCodes.normalize(""));
		assertNull(GroupCodes.normalize("ABCD234"));
		assertNull(GroupCodes.normalize("ABCD23456"));
		assertNull(GroupCodes.normalize("ABCD234O"));
		assertNull(GroupCodes.normalize("ABCD#345"));
	}

	@Test
	void roomIsLowercaseAndNeverTruncated() {
		assertEquals("play.example.net:25565#abcd2345", GroupCodes.room("play.example.net:25565", "ABCD2345"));
		String longest = "a".repeat(GroupCodes.MAX_ROOM_LENGTH - 1 - GroupCodes.LENGTH);
		assertTrue(GroupCodes.fits(longest));
		assertEquals(GroupCodes.MAX_ROOM_LENGTH, GroupCodes.room(longest, "ABCD2345").length());
		assertFalse(GroupCodes.fits(longest + "a"));
	}
}
