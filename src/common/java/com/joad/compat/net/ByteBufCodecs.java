package com.joad.compat.net;

//? <1.20.5
import io.netty.buffer.ByteBuf;
import net.minecraft.network.FriendlyByteBuf;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.function.IntFunction;

/** 1.20–1.20.4: los códecs de ByteBufCodecs que usa Joad, con el mismo formato en el cable que 1.20.5+. */
public final class ByteBufCodecs {
    private ByteBufCodecs() {}

    private static FriendlyByteBuf f(ByteBuf b) { return b instanceof FriendlyByteBuf fb ? fb : new FriendlyByteBuf(b); }

    public static final StreamCodec<ByteBuf, Boolean> BOOL = new StreamCodec<>() {
        public Boolean decode(ByteBuf b) { return b.readBoolean(); }
        public void encode(ByteBuf b, Boolean v) { b.writeBoolean(v); }
    };
    public static final StreamCodec<ByteBuf, Integer> VAR_INT = new StreamCodec<>() {
        public Integer decode(ByteBuf b) { return f(b).readVarInt(); }
        public void encode(ByteBuf b, Integer v) { f(b).writeVarInt(v); }
    };
    public static final StreamCodec<ByteBuf, Long> VAR_LONG = new StreamCodec<>() {
        public Long decode(ByteBuf b) { return f(b).readVarLong(); }
        public void encode(ByteBuf b, Long v) { f(b).writeVarLong(v); }
    };
    public static final StreamCodec<ByteBuf, UUID> UUID_CODEC = new StreamCodec<>() {
        public UUID decode(ByteBuf b) { return new UUID(b.readLong(), b.readLong()); }
        public void encode(ByteBuf b, UUID v) { b.writeLong(v.getMostSignificantBits()); b.writeLong(v.getLeastSignificantBits()); }
    };

    public static StreamCodec<ByteBuf, String> stringUtf8(int max) {
        return new StreamCodec<>() {
            public String decode(ByteBuf b) { return f(b).readUtf(max); }
            public void encode(ByteBuf b, String v) { f(b).writeUtf(v, max); }
        };
    }

    public static <B extends ByteBuf, V, C extends Collection<V>> StreamCodec<B, C> collection(
            IntFunction<C> factory, StreamCodec<? super B, V> codec, int max) {
        return new StreamCodec<>() {
            public C decode(B b) {
                int n = f(b).readVarInt();
                if (n > max) throw new io.netty.handler.codec.DecoderException(n + " elements exceeded max size of: " + max);
                C c = factory.apply(Math.min(n, 65536));
                for (int i = 0; i < n; i++) c.add(codec.decode(b));
                return c;
            }
            public void encode(B b, C v) {
                if (v.size() > max) throw new io.netty.handler.codec.EncoderException(v.size() + " elements exceeded max size of: " + max);
                f(b).writeVarInt(v.size());
                for (V e : v) codec.encode(b, e);
            }
        };
    }

    public static <B extends ByteBuf, K, V, M extends Map<K, V>> StreamCodec<B, M> map(
            IntFunction<? extends M> factory, StreamCodec<? super B, K> kc, StreamCodec<? super B, V> vc, int max) {
        return new StreamCodec<>() {
            public M decode(B b) {
                int n = f(b).readVarInt();
                if (n > max) throw new io.netty.handler.codec.DecoderException(n + " elements exceeded max size of: " + max);
                M m = factory.apply(Math.min(n, 65536));
                for (int i = 0; i < n; i++) { K k = kc.decode(b); V v = vc.decode(b); m.put(k, v); }
                return m;
            }
            public void encode(B b, M v) {
                if (v.size() > max) throw new io.netty.handler.codec.EncoderException(v.size() + " elements exceeded max size of: " + max);
                f(b).writeVarInt(v.size());
                v.forEach((k, x) -> { kc.encode(b, k); vc.encode(b, x); });
            }
        };
    }
}
//? end
