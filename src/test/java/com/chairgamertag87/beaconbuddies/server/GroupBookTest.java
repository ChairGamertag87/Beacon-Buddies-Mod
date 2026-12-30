package com.chairgamertag87.beaconbuddies.server;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GroupBookTest {
	private static final UUID ANN = new UUID(0, 1);
	private static final UUID BOB = new UUID(0, 2);
	private static final UUID CAT = new UUID(0, 3);
	private static final UUID DAN = new UUID(0, 4);

	private final GroupBook book = new GroupBook();

	private void annInvitesBobAndCat() {
		assertTrue(book.invite(ANN, "Ann", BOB, 0));
		assertTrue(book.invite(ANN, "Ann", CAT, 0));
		assertTrue(book.accept(BOB, "Bob", ANN, 1));
		assertTrue(book.accept(CAT, "Cat", ANN, 1));
	}

	@Test
	void acceptingCreatesThenGrowsTheGroup() {
		assertTrue(book.invite(ANN, "Ann", BOB, 0));
		assertEquals(List.of("Ann"), book.inviteNames(BOB));
		assertFalse(book.isInGroup(ANN));
		annInvitesBobAndCat();
		assertEquals(List.of("Ann", "Bob", "Cat"), book.memberNames(BOB));
		assertEquals(List.of(), book.inviteNames(BOB));
		assertTrue(book.areTogether(BOB, CAT));
	}

	@Test
	void refusesUselessInvitesAndAcceptsWithoutInvite() {
		assertFalse(book.invite(ANN, "Ann", ANN, 0));
		assertFalse(book.accept(BOB, "Bob", ANN, 0));
		annInvitesBobAndCat();
		assertFalse(book.invite(BOB, "Bob", CAT, 0));
		assertFalse(book.accept(BOB, "Bob", ANN, 1));
	}

	@Test
	void invitesExpire() {
		book.invite(ANN, "Ann", BOB, 0);
		book.expireInvites(GroupBook.INVITE_MILLIS - 1);
		assertEquals(List.of("Ann"), book.inviteNames(BOB));
		assertFalse(book.accept(BOB, "Bob", ANN, GroupBook.INVITE_MILLIS));
		book.invite(ANN, "Ann", BOB, 0);
		book.expireInvites(GroupBook.INVITE_MILLIS);
		assertEquals(List.of(), book.inviteNames(BOB));
	}

	@Test
	void joiningAnotherGroupLeavesTheFirst() {
		annInvitesBobAndCat();
		book.invite(DAN, "Dan", BOB, 2);
		assertTrue(book.accept(BOB, "Bob", DAN, 3));
		assertEquals(List.of("Dan", "Bob"), book.memberNames(BOB));
		assertEquals(List.of("Ann", "Cat"), book.memberNames(ANN));
		assertFalse(book.areTogether(ANN, BOB));
	}

	@Test
	void onlyTheOwnerKicks() {
		annInvitesBobAndCat();
		assertFalse(book.kick(BOB, "Cat"));
		assertFalse(book.kick(DAN, "Cat"));
		assertFalse(book.kick(ANN, "Ann"));
		assertFalse(book.kick(ANN, "Dan"));
		assertTrue(book.kick(ANN, "cat"));
		assertEquals(List.of("Ann", "Bob"), book.memberNames(ANN));
		assertFalse(book.isInGroup(CAT));
	}

	@Test
	void ownershipPassesOnAndLonelyGroupsEnd() {
		annInvitesBobAndCat();
		assertTrue(book.leave(ANN));
		assertTrue(book.kick(BOB, "Cat"));
		assertFalse(book.isInGroup(BOB));
		assertFalse(book.leave(BOB));
	}

	@Test
	void invitesDieWithTheMembershipThatAllowedThem() {
		annInvitesBobAndCat();
		book.invite(BOB, "Bob", DAN, 2);
		book.kick(ANN, "Bob");
		assertFalse(book.accept(DAN, "Dan", BOB, 3));
	}

	@Test
	void pendingInvitesFromNewGroupMatesAreHidden() {
		annInvitesBobAndCat();
		book.invite(ANN, "Ann", DAN, 2);
		book.invite(BOB, "Bob", DAN, 2);
		assertEquals(List.of("Ann", "Bob"), book.inviteNames(DAN));
		book.accept(DAN, "Dan", ANN, 3);
		assertEquals(List.of(), book.inviteNames(DAN));
	}

	@Test
	void exportAndRestoreKeepOwnerAndNames() {
		annInvitesBobAndCat();
		assertTrue(book.rename(BOB, "Bobby"));
		assertFalse(book.rename(BOB, "Bobby"));
		assertFalse(book.rename(DAN, "Dan"));
		GroupBook restored = new GroupBook();
		restored.restore(book.export());
		assertEquals(List.of("Ann", "Bobby", "Cat"), restored.memberNames(CAT));
		assertTrue(restored.kick(ANN, "Bobby"));
	}

	@Test
	void restoreIgnoresBrokenEntries() {
		GroupBook.Member ann = new GroupBook.Member(ANN, "Ann");
		GroupBook.Member bob = new GroupBook.Member(BOB, "Bob");
		book.restore(Arrays.asList(null, List.of(), List.of(ann, bob, new GroupBook.Member(null, "x")),
				List.of(ann, new GroupBook.Member(CAT, "Cat"))));
		assertEquals(List.of("Ann", "Bob"), book.memberNames(ANN));
		assertFalse(book.isInGroup(CAT));
	}
}
