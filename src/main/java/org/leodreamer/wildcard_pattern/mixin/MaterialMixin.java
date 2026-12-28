package org.leodreamer.wildcard_pattern.mixin;

import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlag;
import com.gregtechceu.gtceu.api.data.chemical.material.info.MaterialFlags;
import java.util.Set;
import org.jetbrains.annotations.NotNull;
import org.leodreamer.wildcard_pattern.api.IMaterial;
import org.leodreamer.wildcard_pattern.api.IMaterialFlags;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin({Material.class})
public class MaterialMixin implements IMaterial {
    @Shadow(
        remap = false
    )
    @Final
    @NotNull
    private MaterialFlags flags;

    @Unique
    @Override
    public Set<MaterialFlag> wildcard$getFlags() {
        return ((IMaterialFlags)this.flags).wildcard$getFlags();
    }
}
