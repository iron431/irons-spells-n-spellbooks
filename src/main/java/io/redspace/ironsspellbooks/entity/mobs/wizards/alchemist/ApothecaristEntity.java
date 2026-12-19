package io.redspace.ironsspellbooks.entity.mobs.wizards.alchemist;

import com.google.common.collect.Sets;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.AbstractSpellCastingMob;
import io.redspace.ironsspellbooks.entity.mobs.abstract_spell_casting_mob.NeutralWizard;
import io.redspace.ironsspellbooks.entity.mobs.goals.AlchemistAttackGoal;
import io.redspace.ironsspellbooks.entity.mobs.goals.FocusOnTradingPlayerGoal;
import io.redspace.ironsspellbooks.entity.mobs.goals.PatrolNearLocationGoal;
import io.redspace.ironsspellbooks.entity.mobs.goals.WizardRecoverGoal;
import io.redspace.ironsspellbooks.entity.mobs.wizards.IMerchantWizard;
import io.redspace.ironsspellbooks.item.InkItem;
import io.redspace.ironsspellbooks.loot.SpellFilter;
import io.redspace.ironsspellbooks.player.AdditionalWanderingTrades;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.goal.target.ResetUniversalAngerTargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.entity.monster.piglin.PiglinAi;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;

import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.*;

public class ApothecaristEntity extends NeutralWizard implements IMerchantWizard {

    public ApothecaristEntity(EntityType<? extends AbstractSpellCastingMob> pEntityType, Level pLevel) {
        super(pEntityType, pLevel);
        xpReward = 25;
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FocusOnTradingPlayerGoal<>(this));
        this.goalSelector.addGoal(1, new FloatGoal(this));
        this.goalSelector.addGoal(2, new AlchemistAttackGoal(this, 1.25f, 30, 70, 12, 0.5f)
                .setSpells(
                        List.of(SpellRegistry.FANG_STRIKE_SPELL.get(), SpellRegistry.FANG_STRIKE_SPELL.get(), SpellRegistry.ACID_ORB_SPELL.get(), SpellRegistry.POISON_BREATH_SPELL.get(), SpellRegistry.STOMP_SPELL.get(), SpellRegistry.POISON_ARROW_SPELL.get()),
                        List.of(SpellRegistry.ROOT_SPELL.get()),
                        List.of(),
                        List.of(SpellRegistry.OAKSKIN_SPELL.get(), SpellRegistry.STOMP_SPELL.get())
                )
                .setDrinksPotions()
                .setSingleUseSpell(SpellRegistry.FIREFLY_SWARM_SPELL.get(), 80, 200, 4, 6)
                .setSpellQuality(.25f, .60f)
        );
        this.goalSelector.addGoal(3, new PatrolNearLocationGoal(this, 30, .75f));
        this.goalSelector.addGoal(8, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(10, new WizardRecoverGoal(this));

        //this.goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        //this.goalSelector.addGoal(6, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, AbstractPiglin.class, true));
        this.targetSelector.addGoal(3, new NearestAttackableTargetGoal<>(this, Player.class, 10, true, false, (target, serverLevel) -> this.isAngryAt(target, serverLevel)));
        this.targetSelector.addGoal(5, new ResetUniversalAngerTargetGoal<>(this, false));

    }

    private int swingTime;
    @Override
    public void tick() {
        super.tick();
        if (level.isClientSide() && swingTime > 0) swingTime--;
    }
    public void swing(InteractionHand pHand, boolean updateSelf) { swingTime = 10; }
    public int getSwingTime() { return swingTime; }

    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor pLevel, DifficultyInstance pDifficulty, EntitySpawnReason pReason, @Nullable SpawnGroupData pSpawnData) {
        RandomSource randomsource = Utils.random;
        this.populateDefaultEquipmentSlots(randomsource, pDifficulty);
        return super.finalizeSpawn(pLevel, pDifficulty, pReason, pSpawnData);
    }

    @Override
    protected void populateDefaultEquipmentSlots(RandomSource pRandom, DifficultyInstance pDifficulty) {
        //this.setItemSlot(EquipmentSlot.HEAD, new ItemStack(ItemRegistry.PLAGUED_HELMET.get()));
        this.setItemSlot(EquipmentSlot.CHEST, new ItemStack(ItemRegistry.PLAGUED_CHESTPLATE.get()));
        //this.setDropChance(EquipmentSlot.HEAD, 0.0F);
        this.setDropChance(EquipmentSlot.CHEST, 0.0F);
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource pSource, float pAmount) {
        if (pSource.is(DamageTypes.INDIRECT_MAGIC) && pSource.getEntity() == this) {
            //prevent our own harm potions from affecting us
            return false;
        }
        return super.hurtServer(serverLevel, pSource, pAmount);
    }

    @Override
    public boolean canBeAffected(MobEffectInstance pEffectInstance) {
        return !AlchemistAttackGoal.ATTACK_POTIONS.contains(pEffectInstance.getEffect());
    }

    public static AttributeSupplier.Builder prepareAttributes() {
        return LivingEntity.createLivingAttributes()
                .add(Attributes.ATTACK_DAMAGE, 3.0)
                .add(Attributes.ATTACK_KNOCKBACK, 0.0)
                .add(Attributes.MAX_HEALTH, 60.0)
                .add(Attributes.FOLLOW_RANGE, 24.0)
                .add(Attributes.MOVEMENT_SPEED, .25);
    }

    @Override
    protected void customServerAiStep(ServerLevel serverLevel) {
        super.customServerAiStep(serverLevel);
        if (this.tickCount % 60 == 0) {
            serverLevel.getEntitiesOfClass(AbstractPiglin.class, this.getBoundingBox().inflate(this.getAttributeValue(Attributes.FOLLOW_RANGE))).forEach((piggy) -> {
                if (PiglinAi.getAngerTarget(piggy).isEmpty() && TargetingConditions.forCombat().test(serverLevel, piggy, this)) {
                    piggy.setTarget(this);
                }
            });
        }
    }

    /**
     * Merchant implementations
     */

    @Nullable
    private Player tradingPlayer;
    @Nullable
    protected MerchantOffers offers;

    //Serialized
    private long lastRestockGameTime;
    private int numberOfRestocksToday;
    //Not Serialized
    private long lastRestockCheckDayTime;

    @Override
    protected InteractionResult mobInteract(Player pPlayer, InteractionHand pHand) {
        boolean preventTrade = isTrading() || isAggressive() || (!this.level.isClientSide() && this.getOffers().isEmpty());
        if (!preventTrade) {
            if (!this.level.isClientSide() && !this.getOffers().isEmpty()) {
                if (shouldRestock()) {
                    restock();
                }
                this.startTrading(pPlayer);
            }
            return (this.level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.SUCCESS_SERVER);
        }
        return super.mobInteract(pPlayer, pHand);
    }

    private void startTrading(Player pPlayer) {
        this.setTradingPlayer(pPlayer);
        this.openTradingScreen(pPlayer, this.getDisplayName(), 0);
    }

    @Override
    public int getRestocksToday() {
        return numberOfRestocksToday;
    }

    @Override
    public void setRestocksToday(int restocks) {
        this.numberOfRestocksToday = restocks;
    }

    @Override
    public long getLastRestockGameTime() {
        return lastRestockGameTime;
    }

    @Override
    public void setLastRestockGameTime(long time) {
        this.lastRestockGameTime = time;
    }

    @Override
    public long getLastRestockCheckDayTime() {
        return lastRestockCheckDayTime;
    }

    @Override
    public void setLastRestockCheckDayTime(long time) {
        this.lastRestockCheckDayTime = time;
    }

@Override
    public void setTradingPlayer(@org.jetbrains.annotations.Nullable Player pTradingPlayer) {
        this.tradingPlayer = pTradingPlayer;
    }

    @Override
    public Player getTradingPlayer() {
        return tradingPlayer;
    }

    @Override
    public MerchantOffers getOffers() {
        if (this.offers == null) {
            this.offers = new MerchantOffers();

            this.offers.addAll(createRandomOffers(3, 4));

            if (this.random.nextFloat() < 0.25f) {
                this.offers.add(new AdditionalWanderingTrades.InkBuyTrade((InkItem) ItemRegistry.INK_UNCOMMON.get()).getOffer(this, this.random));
            }
            if (this.random.nextFloat() < 0.25f) {
                this.offers.add(new AdditionalWanderingTrades.InkBuyTrade((InkItem) ItemRegistry.INK_RARE.get()).getOffer(this, this.random));
            }
            if (this.random.nextFloat() < 0.25f) {
                this.offers.add(new AdditionalWanderingTrades.InkBuyTrade((InkItem) ItemRegistry.INK_EPIC.get()).getOffer(this, this.random));
            }
            if (this.random.nextFloat() < 0.5f) {
                this.offers.add(new AdditionalWanderingTrades.ExilirBuyTrade(true, false).getOffer(this, this.random));
            }
            int j = random.nextIntBetweenInclusive(1, 3);
            for (int i = 0; i < j; i++) {
                this.offers.add(random.nextBoolean() ? new AdditionalWanderingTrades.PotionSellTrade(null).getOffer(this, this.random) : new AdditionalWanderingTrades.ExilirSellTrade(true, false).getOffer(this, this.random));
            }
            this.offers.add(new AdditionalWanderingTrades.RandomScrollTrade(new SpellFilter(SchoolRegistry.NATURE.get()), 0f, .4f).getOffer(this, this.random));
            if (this.random.nextFloat() < .65f) {
                this.offers.add(new AdditionalWanderingTrades.RandomScrollTrade(new SpellFilter(SchoolRegistry.NATURE.get()), .5f, .9f).getOffer(this, this.random));
            }
            this.offers.add(new MerchantOffer(
                    new ItemCost(Items.EMERALD, 16),
                    Optional.empty(),
                    new ItemStack(ItemRegistry.NETHERWARD_TINCTURE.get(), 1),
                    0,
                    8,
                    5,
                    0.01f
            ));
            Item greaterElixir = List.of(ItemRegistry.GREATER_EVASION_ELIXIR, ItemRegistry.GREATER_OAKSKIN_ELIXIR, ItemRegistry.GREATER_INVISIBILITY_ELIXIR, ItemRegistry.GREATER_HEALING_POTION).get(random.nextInt(4)).get();
            this.offers.add(new MerchantOffer(
                    new ItemCost(greaterElixir, 4),
                    Optional.empty(),
                    ItemRegistry.NATURE_RUNE.get().getDefaultInstance(),
                    0,
                    1,
                    5,
                    0.1f
            ));
            this.offers.removeIf(Objects::isNull);

            //We count the creation of our stock as a restock so that we do not immediately refresh trades the same day.
            setLastRestockGameTime(level.getGameTime());
        }
        return this.offers;
    }

    private static final class FillerOffers {
        private static final List<MerchantOffer> VALUE = List.of(new MerchantOffer(
            new ItemCost(Items.EMERALD, 4),
            Optional.empty(),
            new ItemStack(Items.MAGMA_CREAM, 1),
            0,
            8,
            5,
            0.01f
    ), new MerchantOffer(
            new ItemCost(Items.EMERALD, 6),
            Optional.empty(),
            new ItemStack(Items.HONEY_BOTTLE, 2),
            0,
            8,
            5,
            0.01f
    ), new MerchantOffer(
            new ItemCost(Items.EMERALD, 10),
            Optional.empty(),
            new ItemStack(Items.NETHER_WART, 5),
            0,
            5,
            5,
            0.01f
    ), new MerchantOffer(
            new ItemCost(Items.EMERALD, 3),
            Optional.empty(),
            new ItemStack(Items.GLOWSTONE_DUST),
            0,
            8,
            5,
            0.01f
    ), new MerchantOffer(
            new ItemCost(Items.EMERALD, 3),
            Optional.empty(),
            new ItemStack(Items.REDSTONE),
            0,
            8,
            5,
            0.01f
    ), new MerchantOffer(
            new ItemCost(Items.EMERALD, 2),
            Optional.empty(),
            new ItemStack(Items.GLOW_INK_SAC),
            0,
            8,
            5,
            0.01f
    ), new MerchantOffer(
            new ItemCost(Items.EMERALD, 4),
            Optional.empty(),
            new ItemStack(Items.HONEYCOMB),
            0,
            8,
            5,
            0.01f
    ), new MerchantOffer(
            new ItemCost(Items.EMERALD, 7),
            Optional.empty(),
            new ItemStack(Items.FERMENTED_SPIDER_EYE, 2),
            0,
            8,
            5,
            0.01f
    ), new MerchantOffer(
            new ItemCost(Items.EMERALD, 12),
            Optional.empty(),
            new ItemStack(Items.RABBIT_FOOT, 1),
            0,
            3,
            5,
            0.01f
    ), new MerchantOffer(
            new ItemCost(Items.EMERALD, 9),
            Optional.empty(),
            new ItemStack(Items.GLISTERING_MELON_SLICE, 2),
            0,
            4,
            5,
            0.01f
    ), new MerchantOffer(
            new ItemCost(Items.EMERALD, 12),
            Optional.empty(),
            new ItemStack(Items.CRIMSON_FUNGUS, 4),
            0,
            4,
            5,
            0.01f
    ), new MerchantOffer(
            new ItemCost(Items.EMERALD, 12),
            Optional.empty(),
            new ItemStack(Items.WARPED_FUNGUS, 4),
            0,
            4,
            5,
            0.01f
    ), new MerchantOffer(
            new ItemCost(Items.APPLE, 12),
            Optional.empty(),
            new ItemStack(Items.EMERALD, 6),
            0,
            6,
            5,
            0.01f
    ), new MerchantOffer(
            new ItemCost(Items.BEETROOT, 10),
            Optional.empty(),
            new ItemStack(Items.EMERALD, 8),
            0,
            6,
            5,
            0.01f
    ), new MerchantOffer(
            new ItemCost(Items.CARROT, 6),
            Optional.empty(),
            new ItemStack(Items.EMERALD, 4),
            0,
            6,
            5,
            0.01f
    ), new MerchantOffer(
            new ItemCost(Items.PORKCHOP, 6),
            Optional.empty(),
            new ItemStack(Items.EMERALD, 6),
            0,
            6,
            5,
            0.01f
    ), new MerchantOffer(
            new ItemCost(Items.DRAGON_BREATH, 1),
            Optional.empty(),
            new ItemStack(ItemRegistry.ARCANE_ESSENCE.get(), 8),
            0,
            8,
            5,
            0.01f
    ), new MerchantOffer(
            new ItemCost(Items.AXOLOTL_BUCKET, 1),
            Optional.empty(),
            new ItemStack(Items.EMERALD, 16),
            0,
            1,
            5,
            0.01f
    ));
    }

    private Collection<MerchantOffer> createRandomOffers(int min, int max) {
        Set<Integer> set = Sets.newHashSet();
        int fillerTrades = random.nextIntBetweenInclusive(min, max);
        for (int i = 0; i < 10 && set.size() < fillerTrades; i++) {
            set.add(random.nextInt(FillerOffers.VALUE.size()));
        }
        Collection<MerchantOffer> offers = new ArrayList<>();
        for (Integer integer : set) {
            offers.add(FillerOffers.VALUE.get(integer));
        }
        return offers;
    }

    @Override
    public boolean stillValid(Player player) { return this.isAlive() && player.distanceToSqr(this) <= 64.0; }

    @Override
    public void overrideOffers(MerchantOffers pOffers) {

    }

    @Override
    public int getAmbientSoundInterval() {
        return 200;
    }

    @Override
    public void notifyTrade(MerchantOffer pOffer) {
        pOffer.increaseUses();
        this.ambientSoundTime = -this.getAmbientSoundInterval();
        //this.rewardTradeXp(pOffer);
    }

    @Override
    public void notifyTradeUpdated(ItemStack pStack) {
        if (!this.level.isClientSide() && this.ambientSoundTime > -this.getAmbientSoundInterval() + 20) {
            this.ambientSoundTime = -this.getAmbientSoundInterval();
            this.playSound(this.getTradeUpdatedSound(!pStack.isEmpty()), this.getSoundVolume(), this.getVoicePitch());
        }
    }

    protected SoundEvent getTradeUpdatedSound(boolean pIsYesSound) {
        return pIsYesSound ? SoundEvents.PIGLIN_ADMIRING_ITEM : SoundEvents.PIGLIN_JEALOUS;
    }

    public SoundEvent getNotifyTradeSound() {
        return SoundEvents.PIGLIN_ADMIRING_ITEM;
    }

    @Override
    public Optional<SoundEvent> getAngerSound() {
        return Optional.of(SoundEvents.PIGLIN_BRUTE_ANGRY);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.PIGLIN_AMBIENT;
    }

    protected SoundEvent getHurtSound(DamageSource pDamageSource) {
        return SoundEvents.PIGLIN_HURT;
    }

    protected SoundEvent getDeathSound() {
        return SoundEvents.PIGLIN_DEATH;
    }

    protected void playStepSound(BlockPos pPos, BlockState pBlock) {
        this.playSound(SoundEvents.PIGLIN_STEP, 0.15F, 1.0F);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        if (this.offers != null) output.store("Offers", MerchantOffers.CODEC, this.offers);
        output.putLong("LastRestockGameTime", this.lastRestockGameTime);
        output.putInt("NumberOfRestocksToday", this.numberOfRestocksToday);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        this.offers = input.read("Offers", MerchantOffers.CODEC).orElse(null);
        this.lastRestockGameTime = input.getLongOr("LastRestockGameTime", 0L);
        this.numberOfRestocksToday = input.getIntOr("NumberOfRestocksToday", 0);
    }
}
