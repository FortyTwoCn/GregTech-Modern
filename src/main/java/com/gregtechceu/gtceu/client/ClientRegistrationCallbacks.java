package com.gregtechceu.gtceu.client;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.chemical.material.Material;
import com.gregtechceu.gtceu.api.item.IGTTool;
import com.gregtechceu.gtceu.api.item.MaterialBlockItem;
import com.gregtechceu.gtceu.api.item.TagPrefixItem;
import com.gregtechceu.gtceu.api.registry.registrate.entry.MaterialRegistryEntry;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.item.GTBucketItem;
import com.gregtechceu.gtceu.config.ConfigHolder;

import net.minecraft.client.color.block.BlockColor;
import net.minecraft.client.color.item.ItemColor;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;

import java.util.function.Supplier;

/**
 * Keep generated color and model lambdas off the common classes reflected by Rhino.
 * Registrate requests the inner suppliers on the physical client only.
 */
@OnlyIn(Dist.CLIENT)
public final class ClientRegistrationCallbacks {

    private ClientRegistrationCallbacks() {}

    public static Supplier<BlockColor> fluidBlock() {
        return () -> (state, level, pos, index) -> IClientFluidTypeExtensions.of(state.getFluidState())
                .getTintColor(state.getFluidState(), level, pos);
    }

    public static Supplier<ItemColor> bucket() {
        return () -> GTBucketItem::color;
    }

    public static Supplier<ItemColor> blockItem(Material material) {
        return () -> MaterialBlockItem.tintColor(material);
    }

    public static Supplier<ItemColor> materialItem(Material material) {
        return () -> TagPrefixItem.tintColor(material);
    }

    public static Supplier<ItemColor> tool() {
        return () -> IGTTool::tintColor;
    }

    public static Supplier<ItemColor> transformer(int tier) {
        return () -> (stack, index) -> switch (index) {
            case 1 -> ConfigHolder.INSTANCE.client.getDefaultPaintingColor();
            case 2 -> GTValues.VC[tier + 1];
            case 3 -> GTValues.VC[tier];
            default -> -1;
        };
    }

    public static Supplier<ItemColor> container(boolean wooden, MaterialRegistryEntry material) {
        return () -> (stack, index) -> wooden ? 0xFFFFFF : material.getMaterialRGB();
    }

    public static void registerProperty(Item item, ResourceLocation id, GTItems.StackProperty property) {
        ItemProperties.register(item, id, (stack, level, entity, seed) -> property.apply(stack));
    }
}
