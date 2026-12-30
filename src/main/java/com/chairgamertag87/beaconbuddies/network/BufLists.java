package com.chairgamertag87.beaconbuddies.network;

import net.minecraft.network.FriendlyByteBuf;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;

final class BufLists {
	private static final int MAX_SIZE = 1024;

	private BufLists() {
	}

	static <T> List<T> read(FriendlyByteBuf buf, Function<FriendlyByteBuf, T> reader) {
		int size = buf.readVarInt();
		if (size < 0 || size > MAX_SIZE) {
			throw new IllegalArgumentException("Invalid list size: " + size);
		}
		List<T> list = new ArrayList<>(size);
		for (int i = 0; i < size; i++) {
			list.add(reader.apply(buf));
		}
		return List.copyOf(list);
	}

	static <T> void write(FriendlyByteBuf buf, List<T> list, BiConsumer<FriendlyByteBuf, T> writer) {
		int size = Math.min(list.size(), MAX_SIZE);
		buf.writeVarInt(size);
		for (int i = 0; i < size; i++) {
			writer.accept(buf, list.get(i));
		}
	}
}
