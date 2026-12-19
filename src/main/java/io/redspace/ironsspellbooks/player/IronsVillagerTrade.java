package io.redspace.ironsspellbooks.player;

import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.trading.MerchantOffer;

@FunctionalInterface
public interface IronsVillagerTrade {
    MerchantOffer getOffer(Entity trader, RandomSource random);
}