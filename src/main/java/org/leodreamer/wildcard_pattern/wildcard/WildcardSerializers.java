package org.leodreamer.wildcard_pattern.wildcard;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import org.leodreamer.wildcard_pattern.wildcard.feature.IWildcardFilterComponent;
import org.leodreamer.wildcard_pattern.wildcard.feature.IWildcardIOComponent;
import org.leodreamer.wildcard_pattern.wildcard.feature.IWildcardSerializable;
import org.leodreamer.wildcard_pattern.wildcard.impl.FlagFilterComponent;
import org.leodreamer.wildcard_pattern.wildcard.impl.PropertyFilterComponent;
import org.leodreamer.wildcard_pattern.wildcard.impl.SimpleFilterComponent;
import org.leodreamer.wildcard_pattern.wildcard.impl.SimpleIOComponent;
import org.leodreamer.wildcard_pattern.wildcard.impl.TagIOComponent;

@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class WildcardSerializers {
    public static final Map<String, IWildcardSerializable.IWildcardSerializer<IWildcardIOComponent>> IO_SERIALIZERS = new Object2ObjectOpenHashMap();
    public static final Map<String, IWildcardSerializable.IWildcardSerializer<IWildcardFilterComponent>> FILTER_SERIALIZERS = new Object2ObjectOpenHashMap();
    public static final IWildcardSerializable.IWildcardSerializer<IWildcardIOComponent> IO_SIMPLE = register(IO_SERIALIZERS, SimpleIOComponent.Serializer::new);
    public static final IWildcardSerializable.IWildcardSerializer<IWildcardIOComponent> IO_TAG = register(IO_SERIALIZERS, TagIOComponent.Serializer::new);
    public static final IWildcardSerializable.IWildcardSerializer<IWildcardFilterComponent> FILTER_SIMPLE = register(
        FILTER_SERIALIZERS, SimpleFilterComponent.Serializer::new
    );
    public static final IWildcardSerializable.IWildcardSerializer<IWildcardFilterComponent> FILTER_FLAG = register(
        FILTER_SERIALIZERS, FlagFilterComponent.Serializer::new
    );
    public static final IWildcardSerializable.IWildcardSerializer<IWildcardFilterComponent> FILTER_PROPERTY = register(
        FILTER_SERIALIZERS, PropertyFilterComponent.Serializer::new
    );

    public static <T> IWildcardSerializable.IWildcardSerializer<T> register(
        Map<String, IWildcardSerializable.IWildcardSerializer<T>> map, Supplier<IWildcardSerializable.IWildcardSerializer<T>> factory
    ) {
        IWildcardSerializable.IWildcardSerializer<T> serializer = factory.get();
        map.put(serializer.key(), serializer);
        return serializer;
    }

    public static <T> List<T> fromNbt(Map<String, IWildcardSerializable.IWildcardSerializer<T>> serializerMap, CompoundTag tag, String key, Provider registries) {
        return tag.get(key) instanceof ListTag listTag ? listTag.stream().map(nbt -> {
            if (nbt instanceof CompoundTag compound) {
                String type = compound.getString("type");
                IWildcardSerializable.IWildcardSerializer<T> serializer = serializerMap.get(type);
                if (serializer == null) {
                    throw new IllegalStateException("Unknown wildcard component type: " + type);
                } else {
                    return serializer.deserialize(compound.getCompound("data"), registries);
                }
            } else {
                return null;
            }
        }).filter(Objects::nonNull).toList() : List.of();
    }

    public static <T extends IWildcardSerializable<T>> void toNbt(List<T> components, CompoundTag tag, String key, Provider registries) {
        ListTag listTag = new ListTag();

        for (T component : components) {
            IWildcardSerializable.IWildcardSerializer<T> serializer = component.getSerializer();
            CompoundTag compound = new CompoundTag();
            compound.putString("type", serializer.key());
            compound.put("data", (Tag)serializer.serialize(component, registries));
            listTag.add(compound);
        }

        tag.put(key, listTag);
    }

    public static List<IWildcardIOComponent> fromNbtIO(WildcardPatternLogic.IO io, CompoundTag tag, Provider registries) {
        return fromNbt(IO_SERIALIZERS, tag, io.key, registries);
    }

    public static void toNbtIO(List<IWildcardIOComponent> components, WildcardPatternLogic.IO io, CompoundTag tag, Provider registries) {
        toNbt(components, tag, io.key, registries);
    }

    public static List<IWildcardFilterComponent> fromNbtFilter(CompoundTag tag, Provider registries) {
        return fromNbt(FILTER_SERIALIZERS, tag, "filter", registries);
    }

    public static void toNbtFilter(List<IWildcardFilterComponent> components, CompoundTag tag, Provider registries) {
        toNbt(components, tag, "filter", registries);
    }
}
