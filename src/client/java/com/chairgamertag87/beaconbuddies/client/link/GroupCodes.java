package com.chairgamertag87.beaconbuddies.client.link;

import java.security.SecureRandom;
import java.util.Locale;

public final class GroupCodes {
	public static final int LENGTH = 8;
	public static final int MAX_ROOM_LENGTH = 255;

	static final String ALPHABET = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";

	private static final char SEPARATOR = '#';
	private static final SecureRandom RANDOM = new SecureRandom();

	private GroupCodes() {
	}

	public static String generate() {
		StringBuilder code = new StringBuilder(LENGTH);
		for (int i = 0; i < LENGTH; i++) {
			code.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
		}
		return code.toString();
	}

	public static String normalize(String input) {
		if (input == null) {
			return null;
		}
		String code = input.replaceAll("[\\s-]", "").toUpperCase(Locale.ROOT);
		if (code.length() != LENGTH || code.chars().anyMatch(c -> ALPHABET.indexOf(c) < 0)) {
			return null;
		}
		return code;
	}

	public static boolean fits(String address) {
		return address.length() + 1 + LENGTH <= MAX_ROOM_LENGTH;
	}

	public static String room(String address, String code) {
		return (address + SEPARATOR + code).toLowerCase(Locale.ROOT);
	}
}
