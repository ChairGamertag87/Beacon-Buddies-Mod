package com.chairgamertag87.beaconbuddies.client.relay;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Set;

final class RelaySecurity {
	private static final String CHALLENGE_PREFIX = "beaconbuddies:";
	private static final Set<String> LOCAL_HOSTS = Set.of("localhost", "127.0.0.1", "[::1]");

	private RelaySecurity() {
	}

	static URI parseUrl(String url) {
		URI uri = URI.create(url.trim());
		if ("ws".equalsIgnoreCase(uri.getScheme()) && !LOCAL_HOSTS.contains(String.valueOf(uri.getHost()))) {
			throw new IllegalArgumentException("ws:// is only allowed on localhost, use wss://");
		}
		return uri;
	}

	// Signing the raw challenge would let a relay pass the server id of a real login and join a server as this player.
	static String serverId(String challenge) {
		try {
			MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
			return HexFormat.of().formatHex(sha1.digest((CHALLENGE_PREFIX + challenge).getBytes(StandardCharsets.UTF_8)));
		} catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException(e);
		}
	}
}
