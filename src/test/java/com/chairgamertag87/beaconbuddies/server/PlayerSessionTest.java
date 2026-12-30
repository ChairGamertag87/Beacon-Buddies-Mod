package com.chairgamertag87.beaconbuddies.server;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlayerSessionTest {
	private final PlayerSession session = new PlayerSession(new Object());

	@Test
	void staysOutUntilTheClientAsksToBeVisible() {
		session.welcome();
		assertFalse(session.takesPart(false));
		session.setVisible(true);
		assertTrue(session.takesPart(false));
	}

	@Test
	void staysOutWhenTheClientTurnedTheModOff() {
		session.welcome();
		session.setVisible(true);
		session.setVisible(false);
		assertFalse(session.takesPart(false));
	}

	@Test
	void staysOutWithoutWelcome() {
		session.setVisible(true);
		assertFalse(session.takesPart(false));
	}

	@Test
	void staysOutWhileHidden() {
		session.welcome();
		session.setVisible(true);
		assertFalse(session.takesPart(true));
	}
}
