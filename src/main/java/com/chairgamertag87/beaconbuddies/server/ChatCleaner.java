package com.chairgamertag87.beaconbuddies.server;

final class ChatCleaner {
	private static final char SECTION = '\u00a7';
	private static final String FORMAT_CODES = "0123456789abcdefklmnorxABCDEFKLMNORX";
	private static final int ZERO_WIDTH_NON_JOINER = 0x200C;
	private static final int ZERO_WIDTH_JOINER = 0x200D;

	private ChatCleaner() {
	}

	static String clean(String text) {
		StringBuilder cleaned = new StringBuilder(text.length());
		int i = 0;
		while (i < text.length()) {
			int c = text.codePointAt(i);
			i += Character.charCount(c);
			if (c == SECTION) {
				if (i < text.length() && FORMAT_CODES.indexOf(text.charAt(i)) >= 0) {
					i++;
				}
			} else if (isAllowed(c)) {
				cleaned.appendCodePoint(c);
			}
		}
		return cleaned.toString().strip();
	}

	private static boolean isAllowed(int c) {
		return switch (Character.getType(c)) {
			case Character.CONTROL, Character.LINE_SEPARATOR, Character.PARAGRAPH_SEPARATOR, Character.SURROGATE -> false;
			case Character.FORMAT -> c == ZERO_WIDTH_NON_JOINER || c == ZERO_WIDTH_JOINER;
			default -> true;
		};
	}
}
