package net.galak.vohasar.component;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.galak.vohasar.Vohasar;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;

public class ModDataComponents {

    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENT_TYPES = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, Vohasar.MOD_ID);

    /** Byte layout of the charge list: one length byte followed by that many longs. */
    private static final StreamCodec<ByteBuf, List<Long>> LONG_LIST_STREAM_CODEC = StreamCodec.of(
            (ByteBuf buffer, List<Long> values) -> {
                buffer.writeByte(values.size());
                for (long value : values) {
                    buffer.writeLong(value);
                }
            },
            (ByteBuf buffer) -> {
                int size = buffer.readUnsignedByte();
                List<Long> values = new ArrayList<>(size);
                for (int i = 0; i < size; i++) {
                    values.add(buffer.readLong());
                }
                return List.copyOf(values);
            });

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<BlockPos>> COORDINATES =
            register("coordinates", builder -> builder.persistent(BlockPos.CODEC));

    /** Absolute game times at which each blink wand charge becomes ready again. */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<Long>>> DASH_RECHARGES =
            DATA_COMPONENT_TYPES.register("dash_recharges", () -> DataComponentType.<List<Long>>builder()
                    .persistent(Codec.LONG.listOf())
                    .networkSynchronized(LONG_LIST_STREAM_CODEC)
                    .build());

    /**
     * Game time at which the last blink wand dash started. Synced so the client can pick the dash
     * sprite frame; the server keeps the real dash in {@code BlinkWandHandler}.
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Long>> DASH_STARTED_AT =
            DATA_COMPONENT_TYPES.register("dash_started_at", () -> DataComponentType.<Long>builder()
                    .persistent(Codec.LONG)
                    .networkSynchronized(StreamCodec.of(ByteBuf::writeLong, ByteBuf::readLong))
                    .build());

    private static <T>DeferredHolder<DataComponentType<?>, DataComponentType<T>>
    register(
            String name, UnaryOperator<DataComponentType.Builder<T>> builderOperator){
                    return DATA_COMPONENT_TYPES.register(name, () -> builderOperator.apply(DataComponentType.builder()).build());
            }

    public static void register(IEventBus eventBus){
        DATA_COMPONENT_TYPES.register(eventBus);
    }
}
