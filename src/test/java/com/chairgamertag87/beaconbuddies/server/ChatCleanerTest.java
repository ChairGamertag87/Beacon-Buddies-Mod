package com.chairgamertag87.beaconbuddies.server;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ChatCleanerTest {
	@Test
	void removesFormatCodes() {
		assertEquals("Hello", ChatCleaner.clean("\u00a7cHe\u00a7Lllo\u00a7"));
		assertEquals("a b", ChatCleaner.clean("a\u00a7\u00a7k b"));
		assertEquals("zoo", ChatCleaner.clean("\u00a7zoo"));
	}

	@Test
	void removesLineBreaksAndHiddenCharacters() {
		assertEquals("onetwo", ChatCleaner.clean("one\r\n\u2028\u001b\u007f\u202e\ud800two"));
		assertEquals("", ChatCleaner.clean(" \t\u0000 "));
	}

	@Test
	void keepsAccentsAndEmoji() {
		String text = "\u00e9t\u00e9 \ud83d\udc68\u200d\ud83d\udc69";
		assertEquals(text, ChatCleaner.clean("  " + text + "  "));
	}
}
