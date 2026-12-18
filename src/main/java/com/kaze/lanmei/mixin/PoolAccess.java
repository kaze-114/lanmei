package com.kaze.lanmei.mixin;
import net.minecraft.world.level.levelgen.structure.pools.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
@Mixin(StructureTemplatePool.class)
public interface PoolAccess {
    @Accessor("templates")
    it.unimi.dsi.fastutil.objects.ObjectArrayList<StructurePoolElement> lanmeiTemplates();
}
