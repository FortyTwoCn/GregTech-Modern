package com.gregtechceu.gtceu.common.machine.storage;

import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.machines.GTMachineUtils;
import com.gregtechceu.gtceu.gametest.util.TestUtils;
import com.gregtechceu.gtceu.integration.jade.provider.GTFluidStorageProvider;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import snownee.jade.api.fluid.JadeFluidObject;
import snownee.jade.impl.BlockAccessorImpl;

@GameTestHolder("gtceu_regression")
@PrefixGameTestTemplate(false)
public class JadeTankTest {

    @GameTest(template = "empty_5x5")
    public static void quantumTankReportsStoredAmountUntilDrained(GameTestHelper helper) {
        int[] tiers = GTMachineUtils.HIGH_TIERS;
        var tank = (QuantumTankMachine) TestUtils.setMachine(helper, new BlockPos(1, 1, 1),
                GTMachines.QUANTUM_TANK[tiers[tiers.length - 1]]);
        var accessor = new BlockAccessorImpl.Builder().level(helper.getLevel()).blockEntity(() -> tank).build();
        var handler = tank.getFluidHandlerCap(null, false);
        // Two fills exceed the signed int range when high tiers are enabled.
        int batch = (int) Math.min(1_500_000_000L, tank.getMaxAmount() / 2);
        handler.fill(new FluidStack(Fluids.WATER, batch), FluidAction.EXECUTE);
        handler.fill(new FluidStack(Fluids.WATER, batch), FluidAction.EXECUTE);
        tank.setLocked(true);

        var filled = GTFluidStorageProvider.INSTANCE.getGroups(accessor).getFirst().views.getFirst();
        var fluid = JadeFluidObject.CODEC.parse(NbtOps.INSTANCE, filled.get("fluid")).getOrThrow();
        helper.assertTrue(fluid.getAmount() == 2L * batch && !filled.contains("zero"),
                "Jade must report the full stored amount even when the tank is locked");

        handler.drain(batch, FluidAction.EXECUTE);
        handler.drain(batch, FluidAction.EXECUTE);
        var drained = GTFluidStorageProvider.INSTANCE.getGroups(accessor).getFirst().views.getFirst();
        var locked = JadeFluidObject.CODEC.parse(NbtOps.INSTANCE, drained.get("fluid")).getOrThrow();
        helper.assertTrue(drained.getBoolean("zero") && !drained.contains("creative") && locked.getType() == Fluids.WATER,
                "An empty locked tank must show zero with its locked fluid");
        helper.succeed();
    }

    @GameTest(template = "empty_5x5")
    public static void creativeTankReportsInfiniteCapacity(GameTestHelper helper) {
        var tank = (CreativeTankMachine) TestUtils.setMachine(helper, new BlockPos(1, 1, 1), GTMachines.CREATIVE_FLUID);
        var accessor = new BlockAccessorImpl.Builder().level(helper.getLevel()).blockEntity(() -> tank).build();
        helper.assertTrue(GTFluidStorageProvider.INSTANCE.getGroups(accessor).isEmpty(),
                "A creative tank without a configured fluid must be hidden");
        tank.stored = new FluidStack(Fluids.WATER, 1000);
        var tag = GTFluidStorageProvider.INSTANCE.getGroups(accessor).getFirst().views.getFirst();
        helper.assertTrue(tag.getBoolean("creative") && !tag.contains("zero"),
                "A configured creative tank must request the infinity display");
        helper.succeed();
    }
}
