package dev.ftb.mods.ftbteams.api.property;

import net.minecraft.network.FriendlyByteBuf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * Minecraft 26.3 removed the collection helpers from {@link FriendlyByteBuf}
 * ({@code readList}, {@code writeCollection}, {@code readMap}, {@code writeMap}, {@code readCollection}).
 * The wire format itself is unchanged, so these are re-implementations with the exact same encoding:
 * a VarInt element count followed by the elements.
 */
public final class TeamBufCompat {
    private TeamBufCompat() {
    }

    public static <T> void writeCollection(FriendlyByteBuf buf, Collection<T> collection, BiConsumer<FriendlyByteBuf, T> writer) {
        buf.writeVarInt(collection.size());
        for (T value : collection) {
            writer.accept(buf, value);
        }
    }

    public static <T> List<T> readList(FriendlyByteBuf buf, Function<FriendlyByteBuf, T> reader) {
        int count = buf.readVarInt();
        List<T> list = new ArrayList<>(Math.min(count, 65536));
        for (int i = 0; i < count; i++) {
            list.add(reader.apply(buf));
        }
        return list;
    }

    public static <K, V> void writeMap(FriendlyByteBuf buf, Map<K, V> map,
                                       BiConsumer<FriendlyByteBuf, K> keyWriter,
                                       BiConsumer<FriendlyByteBuf, V> valueWriter) {
        buf.writeVarInt(map.size());
        map.forEach((k, v) -> {
            keyWriter.accept(buf, k);
            valueWriter.accept(buf, v);
        });
    }

    public static <K, V> Map<K, V> readMap(FriendlyByteBuf buf,
                                          Function<FriendlyByteBuf, K> keyReader,
                                          Function<FriendlyByteBuf, V> valueReader) {
        int size = buf.readVarInt();
        Map<K, V> map = new HashMap<>();
        for (int i = 0; i < size; i++) {
            map.put(keyReader.apply(buf), valueReader.apply(buf));
        }
        return map;
    }
}
