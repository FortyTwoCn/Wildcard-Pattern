package org.leodreamer.wildcard_pattern.api;

import net.minecraft.core.HolderLookup.Provider;

public interface ICustomSerializable<SELF extends ICustomSerializable<SELF, DATA, SER>, DATA, SER extends ICustomSerializable.ISerializer<SELF, DATA>>
    extends ISerializable<SELF, DATA, SER> {
    SER getSerializer();

    @Override
    default DATA encode(Provider registries) {
        return this.getSerializer().serialize((SELF)this, registries);
    }

    public interface ISerializer<SELF, DATA> extends ISerializable.IDeserializer<SELF, DATA> {
        DATA serialize(SELF value, Provider registries);
    }
}
