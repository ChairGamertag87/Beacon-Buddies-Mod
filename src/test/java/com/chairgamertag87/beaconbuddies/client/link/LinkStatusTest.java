package com.chairgamertag87.beaconbuddies.client.link;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import com.chairgamertag87.beaconbuddies.client.link.LinkStatus.Context;
import com.chairgamertag87.beaconbuddies.client.link.LinkStatus.Policy;

import org.junit.jupiter.api.Test;

class LinkStatusTest {
	private static LinkStatus resolve(Policy policy, boolean serverHasMod, boolean waited, boolean address, boolean relay, boolean group, boolean enabled) {
		return LinkStatus.resolve(new Context(false, policy, serverHasMod, waited, address, relay, group, enabled));
	}

	@Test
	void relayNeedsEveryCondition() {
		assertEquals(LinkStatus.RELAY, resolve(Policy.NONE, false, true, true, true, true, true));
		assertEquals(LinkStatus.WAITING, resolve(Policy.NONE, false, false, true, true, true, true));
		assertEquals(LinkStatus.NO_SERVER_MOD, resolve(Policy.NONE, false, true, false, true, true, true));
		assertEquals(LinkStatus.RELAY_OFF, resolve(Policy.NONE, false, true, true, false, true, true));
		assertEquals(LinkStatus.NO_GROUP, resolve(Policy.NONE, false, true, true, true, false, true));
		assertEquals(LinkStatus.OFF, resolve(Policy.NONE, false, true, true, true, true, false));
	}

	@Test
	void moddedServerNeverFallsBackToTheRelay() {
		assertEquals(LinkStatus.WAITING, resolve(Policy.NONE, true, true, true, true, true, true));
		for (Policy policy : new Policy[] {Policy.ACCEPTED, Policy.BLOCKED, Policy.INCOMPATIBLE}) {
			assertNotEquals(LinkStatus.RELAY, resolve(policy, false, true, true, true, true, true));
		}
	}

	@Test
	void latePolicyReplacesTheRelay() {
		assertEquals(LinkStatus.SERVER, resolve(Policy.ACCEPTED, true, true, true, true, true, true));
	}

	@Test
	void soloShowsNothing() {
		for (Policy policy : Policy.values()) {
			assertEquals(LinkStatus.SOLO, LinkStatus.resolve(new Context(true, policy, true, true, true, true, true, true)));
		}
	}

	@Test
	void policyIsReadFromTheServerAnswer() {
		assertEquals(Policy.ACCEPTED, Policy.of(1, 1, true));
		assertEquals(Policy.INCOMPATIBLE, Policy.of(2, 1, true));
		assertEquals(Policy.BLOCKED, Policy.of(1, 1, false));
		assertEquals(Policy.BLOCKED, Policy.of(2, 1, false));
	}
}
