package com.chairgamertag87.beaconbuddies.client.relay;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RelaySecurityTest {
	@Test
	void neverSignsTheRawChallenge() {
		assertEquals("f5126526183622e582352616185789bec2cbd648", RelaySecurity.serverId("abc"));
	}

	@Test
	void refusesPlainConnectionsToOtherMachines() {
		assertThrows(IllegalArgumentException.class, () -> RelaySecurity.parseUrl("ws://relay.example.com/x"));
		assertEquals("localhost", RelaySecurity.parseUrl(" ws://localhost:8080/x ").getHost());
		assertEquals("relay.example.com", RelaySecurity.parseUrl("wss://relay.example.com/x").getHost());
	}
}
