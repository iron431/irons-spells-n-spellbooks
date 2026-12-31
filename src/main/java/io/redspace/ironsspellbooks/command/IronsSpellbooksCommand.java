package io.redspace.ironsspellbooks.command;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic2CommandExceptionType;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.JsonOps;
import io.redspace.ironsspellbooks.config.spell_config.SpellConfigManager;
import io.redspace.ironsspellbooks.config.spell_config.SpellConfigParameter;
import io.redspace.ironsspellbooks.data.UpgradeData;
import io.redspace.ironsspellbooks.spells.AbstractSpell;
import io.redspace.ironsspellbooks.data.CameraShakeData;
import io.redspace.ironsspellbooks.data.CameraShakeManager;
import io.redspace.skillcasting.summon.SummonManager;
import io.redspace.skillcasting.cast.CasterId;
import io.redspace.ironsspellbooks.item.armor.UpgradeOrbType;
import io.redspace.ironsspellbooks.registries.SpellRegistry;
import io.redspace.ironsspellbooks.registries.UpgradeOrbTypeRegistry;
import io.redspace.ironsspellbooks.util.UpgradeUtils;
import io.redspace.skillcasting.summon.SummonHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceArgument;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.loading.FMLLoader;

import java.io.File;
import java.util.Collection;
import java.util.List;

public class IronsSpellbooksCommand {

    private static final String CONFIG_CLEAN_COMMAND = "/irons_spellbooks config clean";
    private static final SimpleCommandExceptionType ERROR_NO_UPGRADE_ITEM = new SimpleCommandExceptionType(Component.translatable("commands.irons_spellbooks.upgrade.failed"));
    private static final Dynamic2CommandExceptionType ERROR_LEVEL_TOO_HIGH = new Dynamic2CommandExceptionType((spell, maxLevel) ->
            Component.translatableEscape("commands.irons_spellbooks.create_spell.failed_max_level", spell, maxLevel));
    private static final DynamicCommandExceptionType ERROR_NO_OWNER = new DynamicCommandExceptionType(summon ->
            Component.translatableEscape("commands.irons_spellbooks.summons.get_owner.failed", summon));

    @FunctionalInterface
    interface PlayersCommand {
        int run(CommandContext<CommandSourceStack> context, Collection<ServerPlayer> players) throws CommandSyntaxException;
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext buildContext) {
        var command = Commands.literal("irons_spellbooks")
                .requires(source -> source.hasPermission(2))
                .then(LearnSpellCommand.command())
                .then(ClearCooldownCommand.command())
                .then(Commands.literal("create")
                        .then(CreateScrollCommand.command())
                        .then(CreateSpellBookCommand.command()))
                .then(ImbueCommand.command())
                .then(upgradeCommand(buildContext))
                .then(summonsCommand())
                .then(OpenMenuCommand.inscriptionTable())
                .then(OpenMenuCommand.scrollForge())
                .then(OpenMenuCommand.arcaneAnvil())
                .then(cameraShakeCommand())
                .then(configCommand());
        if (!FMLLoader.isProduction()) {
            command.then(IronsDebugCommand.command());
        }
        dispatcher.register(command);
    }

    /**
     * Ends a command with an optional player selector that defaults to the player running it
     */
    static <T extends ArgumentBuilder<CommandSourceStack, T>> T withPlayers(T builder, PlayersCommand command) {
        return builder
                .executes(context -> command.run(context, List.of(context.getSource().getPlayerOrException())))
                .then(Commands.argument("players", EntityArgument.players())
                        .executes(context -> command.run(context, EntityArgument.getPlayers(context, "players"))));
    }

    static Component describe(Collection<ServerPlayer> players) {
        if (players.size() == 1) {
            return players.iterator().next().getDisplayName();
        }
        return Component.translatable("commands.irons_spellbooks.players", players.size());
    }

    static void checkSpellLevel(AbstractSpell spell, int level) throws CommandSyntaxException {
        if (level > spell.getMaxLevel()) {
            throw ERROR_LEVEL_TOO_HIGH.create(spell.getDisplayName(null), spell.getMaxLevel());
        }
    }

    private static LiteralArgumentBuilder<CommandSourceStack> upgradeCommand(CommandBuildContext buildContext) {
        var amount = Commands.argument("amount", IntegerArgumentType.integer(1));
        var type = Commands.argument("type", ResourceArgument.resource(buildContext, UpgradeOrbTypeRegistry.UPGRADE_ORB_REGISTRY_KEY))
                .then(withPlayers(amount, (context, players) -> upgradeHeldItem(context, players, IntegerArgumentType.getInteger(context, "amount"))));
        return Commands.literal("upgrade")
                .then(withPlayers(type, (context, players) -> upgradeHeldItem(context, players, 1)));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> summonsCommand() {
        return Commands.literal("summons")
                .then(Commands.literal("get_owner")
                        .then(Commands.argument("summon", EntityArgument.entity())
                                .executes(IronsSpellbooksCommand::getSummonOwner)))
                .then(Commands.literal("set_owner")
                        .then(Commands.argument("summons", EntityArgument.entities())
                                .then(Commands.argument("owner", EntityArgument.entity())
                                        .executes(IronsSpellbooksCommand::setSummonOwner))));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> cameraShakeCommand() {
        return Commands.literal("camera_shake")
                .then(Commands.argument("pos", Vec3Argument.vec3())
                        .then(Commands.argument("radius", DoubleArgumentType.doubleArg(0))
                                .then(Commands.argument("ticks", IntegerArgumentType.integer(0))
                                        .executes(IronsSpellbooksCommand::createCameraShake))));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> configCommand() {
        return Commands.literal("config")
                .requires(source -> source.hasPermission(3))
                .then(Commands.literal("parameters").executes(context -> {
                    SpellConfigManager.ALL_TYPES.forEach(param -> context.getSource()
                            .sendSystemMessage(Component.literal(param.key().toString())));
                    return SpellConfigManager.ALL_TYPES.size();
                }))
                .then(Commands.literal("list").executes(IronsSpellbooksCommand::listNonDefaultSpells))
                .then(Commands.literal("clean").executes(IronsSpellbooksCommand::cleanSpellConfigs))
                .then(Commands.literal("generate")
                        .then(Commands.argument("spell", SpellArgument.spellArgument())
                                .then(Commands.literal("full")
                                        .executes(context -> generateSpellConfigFile(context, true, false))
                                        .then(Commands.literal("override").executes(context -> generateSpellConfigFile(context, true, true))))
                                .then(Commands.literal("skeleton")
                                        .executes(context -> generateSpellConfigFile(context, false, false))
                                        .then(Commands.literal("override").executes(context -> generateSpellConfigFile(context, false, true))))))
                .then(Commands.literal("convert_legacy").executes(LegacyConfigConverter::runCommand));
    }

    private static int upgradeHeldItem(CommandContext<CommandSourceStack> context, Collection<ServerPlayer> players, int amount) throws CommandSyntaxException {
        Holder<UpgradeOrbType> type = ResourceArgument.getResource(context, "type", UpgradeOrbTypeRegistry.UPGRADE_ORB_REGISTRY_KEY);
        List<ServerPlayer> holders = players.stream().filter(player -> !player.getMainHandItem().isEmpty()).toList();
        if (holders.isEmpty()) {
            throw ERROR_NO_UPGRADE_ITEM.create();
        }
        for (ServerPlayer player : holders) {
            ItemStack stack = player.getMainHandItem();
            String slot = UpgradeUtils.getRelevantEquipmentSlot(stack);
            for (int i = 0; i < amount; i++) {
                UpgradeData.set(stack, UpgradeData.getUpgradeData(stack).addUpgrade(stack, type, slot));
            }
        }
        context.getSource().sendSuccess(() -> Component.translatable("commands.irons_spellbooks.upgrade.success", amount, type.getRegisteredName(), describe(holders)), true);
        return holders.size();
    }

    private static int getSummonOwner(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Entity summon = EntityArgument.getEntity(context, "summon");
        Entity owner = SummonHelper.getOwner(summon);
        if (owner == null) {
            throw ERROR_NO_OWNER.create(summon.getDisplayName());
        }
        context.getSource().sendSuccess(() -> Component.translatable("commands.irons_spellbooks.summons.get_owner.success", summon.getDisplayName(), owner.getDisplayName(), owner.getStringUUID()), false);
        return 1;
    }

    private static int setSummonOwner(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Entity owner = EntityArgument.getEntity(context, "owner");
        var summons = EntityArgument.getEntities(context, "summons").stream()
                .filter(entity -> !(entity instanceof Player))
                .toList();
        if (summons.isEmpty()) {
            throw EntityArgument.NO_ENTITIES_FOUND.create();
        }
        for (Entity summon : summons) {
            SummonManager.setOwner(summon, CasterId.entity(owner));
        }
        context.getSource().sendSuccess(() -> Component.translatable("commands.irons_spellbooks.summons.set_owner.success", owner.getDisplayName(), summons.size()), true);
        return summons.size();
    }

    private static int createCameraShake(CommandContext<CommandSourceStack> source) throws CommandSyntaxException {
        Vec3 pos = Vec3Argument.getVec3(source, "pos");
        double radius = DoubleArgumentType.getDouble(source, "radius");
        int ticks = IntegerArgumentType.getInteger(source, "ticks");
        CameraShakeManager.addCameraShake(new CameraShakeData(source.getSource().getLevel(), ticks, pos, (float) radius));
        return ticks;
    }

    private static int listNonDefaultSpells(CommandContext<CommandSourceStack> context) {
        var source = context.getSource();
        List<AbstractSpell> spells = SpellRegistry.getAllSpells().stream()
                .filter(spell -> !SpellConfigManager.getNonDefaultParameters(spell).isEmpty())
                .toList();
        source.sendSuccess(() -> Component.translatable("commands.irons_spellbooks.config.list", spells.size()), false);
        for (AbstractSpell spell : spells) {
            source.sendSystemMessage(Component.translatable("commands.irons_spellbooks.config.list.spell", spell.getSkillId().toString())
                    .withStyle(style -> style.withColor(ChatFormatting.GRAY)
                            .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, describeNonDefaultParameters(spell)))));
        }
        int redundantSpells = SpellConfigManager.getInstance().countSpellsWithRedundantEntries();
        if (redundantSpells > 0) {
            source.sendSystemMessage(Component.translatable("commands.irons_spellbooks.config.list.redundant", redundantSpells, CONFIG_CLEAN_COMMAND)
                    .withStyle(style -> style.withColor(ChatFormatting.YELLOW)
                            .withClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, CONFIG_CLEAN_COMMAND))));
        }
        return spells.size();
    }

    private static Component describeNonDefaultParameters(AbstractSpell spell) {
        List<Component> lines = SpellConfigManager.getNonDefaultParameters(spell).stream()
                .map(param -> describeParameter(spell, param))
                .toList();
        return ComponentUtils.formatList(lines, CommonComponents.NEW_LINE);
    }

    private static <T> Component describeParameter(AbstractSpell spell, SpellConfigParameter<T> param) {
        T value = SpellConfigManager.getSpellConfigValue(spell, param);
        String json = param.datatype().encodeStart(JsonOps.INSTANCE, value).getOrThrow().toString();
        return Component.translatable("commands.irons_spellbooks.config.list.parameter", param.key().toString(), json);
    }

    private static int cleanSpellConfigs(CommandContext<CommandSourceStack> context) {
        int removed = SpellConfigManager.getInstance().removeRedundantEntries();
        context.getSource().sendSuccess(() -> Component.translatable("commands.irons_spellbooks.config.clean", removed), true);
        return removed;
    }

    private static int generateSpellConfigFile(CommandContext<CommandSourceStack> context, boolean full, boolean override) {
        var source = context.getSource();
        AbstractSpell spell = SpellArgument.getSpell(context, "spell");
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        Pair<Boolean, File> result = SpellConfigManager.generateSpellConfigFile(gson, spell, full, override);
        if (result.getFirst()) {
            source.sendSuccess(
                    () -> Component.translatable("commands.irons_spellbooks.generic.create_file",
                            Component.literal(result.getSecond().getName())
                                    .withStyle(Style.EMPTY.withUnderlined(true).withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_FILE, result.getSecond().getPath()))))
                    , true);
            return 1;
        } else if (result.getSecond() != null) {
            source.sendFailure(Component.translatable("commands.irons_spellbooks.config.cant_override", Component.literal(result.getSecond().getName()).withStyle(ChatFormatting.UNDERLINE)));
            return 0;
        } else {
            source.sendFailure(Component.translatable("command.failed"));
            return 0;
        }
    }
}
