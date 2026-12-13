package net.goldenstack.loot.util.predicate;

import net.goldenstack.loot.LootContext;
import net.goldenstack.loot.util.LootNumberRange;
import net.minestom.server.MinecraftServer;
import net.minestom.server.codec.StructCodec;
import net.minestom.server.instance.Instance;
import net.minestom.server.instance.block.predicate.DataComponentPredicates;
import net.minestom.server.item.ItemStack;
import net.minestom.server.item.Material;
import net.minestom.server.registry.HolderSet;
import net.minestom.server.registry.Registries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@SuppressWarnings("UnstableApiUsage")
public record ItemPredicate(@Nullable HolderSet<Material> items, @NotNull LootNumberRange count, @NotNull DataComponentPredicates predicate) {

    public static final @NotNull StructCodec<ItemPredicate> CODEC = StructCodec.struct(
            "items", HolderSet.codec(Registries::material).optional(), ItemPredicate::items,
            "count", LootNumberRange.CODEC.optional(new LootNumberRange(null, null)), ItemPredicate::count,
            StructCodec.INLINE, DataComponentPredicates.CODEC, ItemPredicate::predicate,
            ItemPredicate::new
    );

    public boolean test(@NotNull ItemStack itemStack, @NotNull LootContext context) {

        if (items != null && !items.contains(Material.staticRegistry(), itemStack.material().registryKey())) return false;

        Instance world = context.get(LootContext.WORLD);
        var registries = world != null ? world.registries() : MinecraftServer.getRegistries();

        return count.check(context, itemStack.amount()) && predicate.test(itemStack, registries);
    }

}
