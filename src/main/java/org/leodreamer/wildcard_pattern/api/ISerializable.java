package org.leodreamer.wildcard_pattern.api;

import net.minecraft.core.HolderLookup.Provider;

public interface ISerializable<SELF extends ISerializable<SELF, DATA, DE>, DATA, DE extends ISerializable.IDeserializer<SELF, DATA>> {
    DATA encode(Provider registries);

    static <SELF, DATA, DE extends ISerializable.IDeserializer<SELF, DATA>> SELF decodeBy(DE deserializer, DATA data, Provider registries) {
        return deserializer.deserialize(data, registries);
    }

    @FunctionalInterface
    public interface IDeserializer<SELF, DATA> {
        SELF deserialize(DATA data, Provider registries);
    }
}
