package com.chairgamertag87.beaconbuddies.server;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

final class GroupBook {
	static final long INVITE_MILLIS = 300_000L;

	private final Map<UUID, Group> groups = new HashMap<>();
	private final Map<UUID, Map<UUID, Invite>> invites = new HashMap<>();

	record Member(UUID uuid, String name) {
	}

	private record Invite(String name, long expiresAt) {
	}

	private static final class Group {
		private final Map<UUID, String> members = new LinkedHashMap<>();

		private UUID owner() {
			return members.keySet().iterator().next();
		}
	}

	boolean invite(UUID inviter, String inviterName, UUID target, long now) {
		if (inviter.equals(target) || areTogether(inviter, target)) {
			return false;
		}
		invites.computeIfAbsent(target, key -> new LinkedHashMap<>())
				.put(inviter, new Invite(inviterName, now + INVITE_MILLIS));
		return true;
	}

	boolean accept(UUID player, String playerName, UUID inviter, long now) {
		Map<UUID, Invite> received = invites.get(player);
		Invite invite = received == null ? null : received.remove(inviter);
		if (invite == null || now >= invite.expiresAt || areTogether(player, inviter)) {
			return false;
		}
		leave(player);
		Group group = groups.get(inviter);
		if (group == null) {
			group = new Group();
			add(group, inviter, invite.name);
		}
		add(group, player, playerName);
		return true;
	}

	boolean kick(UUID owner, String memberName) {
		Group group = groups.get(owner);
		if (group == null || !group.owner().equals(owner)) {
			return false;
		}
		UUID member = PlayerNames.find(group.members, memberName);
		return member != null && !member.equals(owner) && leave(member);
	}

	boolean leave(UUID player) {
		Group group = groups.remove(player);
		if (group == null) {
			return false;
		}
		dropInvitesFrom(player);
		group.members.remove(player);
		if (group.members.size() == 1) {
			groups.remove(group.owner());
		}
		return true;
	}

	boolean rename(UUID player, String name) {
		Group group = groups.get(player);
		return group != null && !name.equals(group.members.replace(player, name));
	}

	void dropInvitesFrom(UUID inviter) {
		invites.values().forEach(received -> received.remove(inviter));
	}

	void expireInvites(long now) {
		invites.values().removeIf(received -> {
			received.values().removeIf(invite -> now >= invite.expiresAt);
			return received.isEmpty();
		});
	}

	boolean areTogether(UUID a, UUID b) {
		Group group = groups.get(a);
		return group != null && group == groups.get(b);
	}

	boolean isInGroup(UUID player) {
		return groups.containsKey(player);
	}

	List<String> memberNames(UUID player) {
		Group group = groups.get(player);
		return group == null ? List.of() : List.copyOf(group.members.values());
	}

	List<String> inviteNames(UUID player) {
		Map<UUID, Invite> received = invites.get(player);
		if (received == null) {
			return List.of();
		}
		List<String> names = new ArrayList<>();
		received.forEach((inviter, invite) -> {
			if (!areTogether(player, inviter)) {
				names.add(invite.name);
			}
		});
		return List.copyOf(names);
	}

	List<List<Member>> export() {
		Set<Group> unique = new LinkedHashSet<>(groups.values());
		List<List<Member>> exported = new ArrayList<>();
		for (Group group : unique) {
			List<Member> members = new ArrayList<>();
			group.members.forEach((uuid, name) -> members.add(new Member(uuid, name)));
			exported.add(members);
		}
		return exported;
	}

	void restore(List<List<Member>> saved) {
		groups.clear();
		for (List<Member> members : saved) {
			Group group = new Group();
			for (Member member : members == null ? List.<Member>of() : members) {
				if (member != null && member.uuid != null && member.name != null && !groups.containsKey(member.uuid)) {
					add(group, member.uuid, member.name);
				}
			}
			if (group.members.size() == 1) {
				groups.remove(group.owner());
			}
		}
	}

	private void add(Group group, UUID player, String name) {
		group.members.put(player, name);
		groups.put(player, group);
	}
}
