package com.gregtechceu.gtceu.api.mui.modular_item;

import com.gregtechceu.gtceu.common.data.GTItems;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import brachy.modularui.api.RecipeViewerSettings;
import brachy.modularui.factory.PlayerInventoryGuiData;
import brachy.modularui.factory.inventory.InventoryTypes;
import brachy.modularui.screen.UISettings;
import brachy.modularui.value.sync.ModularSyncManager;
import brachy.modularui.value.sync.PanelSyncManager;

@GameTestHolder("gtceu_regression")
@PrefixGameTestTemplate(false)
public class ModularManagerUITest {

    // GuiManager.open skips fake players. Exercise the server panel factories directly.
    @GameTest(template = "empty_5x5")
    public static void armorPanelLoadsOnServer(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        var factory = ModularArmorUIFactory.INSTANCE;
        var data = new ModularArmorUIFactory.ArmorGuiData(player);
        var panel = factory.createPanel(data, serverSync(), new UISettings(RecipeViewerSettings.DUMMY));
        helper.assertTrue("modularArmor".equals(panel.getName()), "Open armor settings even with empty slots");

        player.setItemSlot(EquipmentSlot.CHEST, GTItems.NANO_CHESTPLATE.asStack());
        helper.assertFalse(factory.canInteractWith(player, data), "Changing equipment invalidates the old menu");
        var equipped = new ModularArmorUIFactory.ArmorGuiData(player);
        var updated = factory.createPanel(equipped, serverSync(), new UISettings(RecipeViewerSettings.DUMMY));
        helper.assertTrue("modularArmor".equals(updated.getName()), "Open armor settings with a modular chestplate");
        helper.succeed();
    }

    @GameTest(template = "empty_5x5")
    public static void itemPanelLoadsOnServer(GameTestHelper helper) {
        var player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, GTItems.NANO_CHESTPLATE.asStack());
        var data = PlayerInventoryGuiData.of(player, InventoryTypes.PLAYER, null, player.getInventory().selected);
        var panel = ModularItemUIFactory.INSTANCE.createPanel(data, serverSync(),
                new UISettings(RecipeViewerSettings.DUMMY));
        helper.assertTrue("modularItem".equals(panel.getName()), "Open the held item's module settings");
        helper.succeed();
    }

    private static PanelSyncManager serverSync() {
        return new PanelSyncManager(new ModularSyncManager(false), true);
    }
}
