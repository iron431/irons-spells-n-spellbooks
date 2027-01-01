package io.redspace.ironsspellbooks.config.spell_config;

import com.google.common.collect.ImmutableMap;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.events.config.ModifyDefaultConfigValuesEvent;
import io.redspace.ironsspellbooks.events.config.RegisterConfigParametersEvent;
import io.redspace.ironsspellbooks.registries.SchoolRegistry;
import io.redspace.ironsspellbooks.spells.SchoolType;
import io.redspace.ironsspellbooks.registries.SpellRegistry;
import io.redspace.ironsspellbooks.spells.AbstractSpell;
import io.redspace.ironsspellbooks.network.SyncJsonConfigPacket;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import javax.annotation.Nullable;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@EventBusSubscriber
public class SpellConfigManager extends SimpleJsonResourceReloadListener {

    /*
     * API Accessible
     */
    public static final String SUBCONFIG_FOLDER = "irons_spellbooks_spell_config";
    public static final String GLOBAL_CONFIG_FILE = "global_config.json";
    public static SpellConfigManager INSTANCE = new SpellConfigManager();

    public static SpellConfigManager getInstance() {
        return INSTANCE;
    }

    /**
     * @return The spell's active configuration value for this world, or the parameter's default if none is defined.
     */
    public static <T> T getSpellConfigValue(AbstractSpell spell, SpellConfigParameter<T> parameterType) {
        if (!INSTANCE.config.containsKey(spell)) {
            return parameterType.defaultValue().get();
        }
        return INSTANCE.config.get(spell).get(parameterType);
    }

    /**
     * @return The spell's default preset configuration value for this parameter, or the parameter's default if none is defined.
     */
    public static <T> T getSpellDefaultConfigValue(AbstractSpell spell, SpellConfigParameter<T> parameterType) {
        if (!INSTANCE.config.containsKey(spell)) {
            return parameterType.defaultValue().get();
        }
        return INSTANCE.config.get(spell).getDefaultValue(parameterType).orElse(parameterType.defaultValue().get());
    }

    public static List<SpellConfigParameter<?>> getNonDefaultParameters(AbstractSpell spell) {
        List<SpellConfigParameter<?>> parameters = new ArrayList<>();
        for (SpellConfigParameter<?> param : ALL_TYPES) {
            if (!getSpellConfigValue(spell, param).equals(getSpellDefaultConfigValue(spell, param))) {
                parameters.add(param);
            }
        }
        return parameters;
    }

    /*
     * Implementation
     */
    private final Gson gson;
    @Nullable
    private Map<ResourceLocation, JsonElement> datapackOverride = null;
    /**
     * A non-sparse map containing all spells and their fully defined config holders
     */
    private ImmutableMap<AbstractSpell, SpellConfigHolder> config = ImmutableMap.of();

    public SpellConfigManager() {
        super(new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create(), "irons_spellbooks_spell_config");
        this.gson = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> object, ResourceManager resourceManager, ProfilerFiller profiler) {
        if (!object.isEmpty()) {
            Map<ResourceLocation, JsonElement> data = new HashMap<>(object.size());
            for (var entry : object.entrySet()) {
                // Map file ids to spell ids by omitting intermediary directories
                ResourceLocation key = entry.getKey();
                if (key.getPath().contains("/")) {
                    var path = key.getPath().split("/");
                    key = ResourceLocation.fromNamespaceAndPath(key.getNamespace(), path[path.length - 1]);
                }
                data.put(key, entry.getValue());
            }
            datapackOverride = data;
        }
        handleServerConfigUpdate();
    }


    public void handleServerConfigUpdate() {
        registerConfigParameterTypes();
        initiateDefaultFiles(gson);
        dirty = true;
    }

    public void handleClientSync(SyncJsonConfigPacket packet) {
        IronsSpellbooks.LOGGER.info("Handling spell config sync {} files", packet.data.size());
        // An integrated server shares this instance, so marking it dirty here would discard its datapack overrides
        registerConfigParameterTypes();
        buildConfigManager(toJson(packet.data), false);
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        INSTANCE.buildIfDirty(event.getServer());
    }

    @SubscribeEvent
    public static void onDatapackSync(OnDatapackSyncEvent event) {
        var server = event.getPlayerList().getServer();
        var player = event.getPlayer();
        boolean noErrors = INSTANCE.buildIfDirty(server);
        if (INSTANCE.config != null) {
            if (player != null) {
                // individual player sync (such as logging in)
                PacketDistributor.sendToPlayer(player, new SyncJsonConfigPacket(INSTANCE.createNetworkData()));
                if (!noErrors) {
                    player.displayClientMessage(Component.translatable("commands.irons_spellbooks.config_load_errors").withStyle(ChatFormatting.RED), false);
                }
            } else {
                // global sync (such as /reload command)
                PacketDistributor.sendToAllPlayers(new SyncJsonConfigPacket(INSTANCE.createNetworkData()));
                if (!noErrors) {
                    for (Player p : server.getPlayerList().getPlayers()) {
                        p.displayClientMessage(Component.translatable("commands.irons_spellbooks.config_load_errors").withStyle(ChatFormatting.RED), false);
                    }
                }
            }
        } else {
            IronsSpellbooks.LOGGER.warn("Failed to sync config to players, instance is null");
        }
    }

    /**
     * @return <code>false</code> if this build had entries with errors
     */
    private boolean buildIfDirty(MinecraftServer server) {
        if (!dirty) {
            return true;
        }
        dirty = false;
        if (datapackOverride != null) {
            boolean noErrors = buildConfigManager(datapackOverride, true);
            datapackOverride = null;
            return noErrors;
        }
        return buildConfigManager(toJson(readConfigFiles(resolveConfigDirectory(server))), true);
    }

    private static File resolveConfigDirectory(MinecraftServer server) {
        return FMLPaths.CONFIGDIR.get().resolve(SUBCONFIG_FOLDER).toFile();
    }

    private static byte[] readBytes(File file) {
        try (FileReader reader = new FileReader(file)) {
            StringBuilder sb = new StringBuilder();
            char[] buf = new char[4096];
            int n;
            while ((n = reader.read(buf)) != -1) {
                sb.append(buf, 0, n);
            }
            return sb.toString().replaceAll("[ \n]", "").getBytes(StandardCharsets.UTF_8);
        } catch (Exception e) {
            IronsSpellbooks.LOGGER.error("Failed to read config file: {}", e);
            return new byte[]{};
        }
    }

    private static List<File> expandAllJsonFiles(File directory) {
        List<File> files = new ArrayList<>();
        File[] sub = directory.listFiles();
        if (sub == null) {
            return List.of();
        }
        for (File file : sub) {
            if (file.getName().endsWith(".json")) {
                files.add(file);
            } else if (file.isDirectory()) {
                files.addAll(expandAllJsonFiles(file));
            }
        }
        return files;
    }

    private static Map<ResourceLocation, byte[]> readConfigFiles(File directory) {
        HashMap<ResourceLocation, byte[]> contents = new HashMap<>();
        long milis = System.currentTimeMillis();
        getConfigFiles(directory).forEach((spellId, file) -> contents.put(spellId, readBytes(file)));
        if (!contents.isEmpty()) {
            IronsSpellbooks.LOGGER.info("Read {} spell config files ({} ms)", contents.size(), System.currentTimeMillis() - milis);
        }
        return contents;
    }

    private static Map<ResourceLocation, File> getConfigFiles(File directory) {
        HashMap<ResourceLocation, File> files = new HashMap<>();
        File[] namespacedDirectories = directory.listFiles();
        if (namespacedDirectories != null) {
            for (File namespacedDir : namespacedDirectories) {
                if (namespacedDir.isDirectory()) {
                    String namespace = namespacedDir.getName();
                    // use the topmost directory as the namespace. traverse and ignore all other subdirectories. use endpoint filename as spellid.
                    List<File> entries = expandAllJsonFiles(namespacedDir);
                    for (File entry : entries) {
                        String spellName = entry.getName().split("\\.")[0];
                        ResourceLocation spellId = ResourceLocation.fromNamespaceAndPath(namespace, spellName);
                        if (SpellRegistry.containsKey(spellId)) {
                            if (files.containsKey(spellId)) {
                                IronsSpellbooks.LOGGER.warn("Duplicate spell config for spell {}! Overriding config.", spellId);
                            }
                            files.put(spellId, entry);
                        } else {
                            IronsSpellbooks.LOGGER.warn("Unknown Spell for Configuration file \"{}:{}\", will be ignored!", namespace, spellName);
                        }
                    }
                } else if (namespacedDir.getName().endsWith(".json") && !namespacedDir.getName().equals("global_config.json")) {
                    IronsSpellbooks.LOGGER.warn("Spell Configuration file \"{}\", outside of namespaced directory, will be ignored!", namespacedDir.getName());
                }
            }
        }
        return files;
    }

    private Map<ResourceLocation, byte[]> createNetworkData() {
        Map<ResourceLocation, byte[]> data = new HashMap<>();
        for (var entry : config.entrySet()) {
            JsonObject json = entry.getValue().toJson(gson);
            if (!json.isEmpty()) {
                data.put(entry.getKey().getSkillId(), json.toString().getBytes(StandardCharsets.UTF_8));
            }
        }
        return data;
    }


    public static final Set<SpellConfigParameter<?>> ALL_TYPES = new HashSet<>();
    private static boolean registered = false;
    private boolean dirty = true;
    private boolean parseFailed = false;

    private static void registerConfigParameterTypes() {
        if (!registered) {
            registered = true;
            ALL_TYPES.add(SpellConfigParameter.SCHOOL);
            ALL_TYPES.add(SpellConfigParameter.MIN_RARITY);
            ALL_TYPES.add(SpellConfigParameter.MAX_LEVEL);
            ALL_TYPES.add(SpellConfigParameter.ENABLED);
            ALL_TYPES.add(SpellConfigParameter.COOLDOWN_IN_SECONDS);
            ALL_TYPES.add(SpellConfigParameter.ALLOW_CRAFTING);
            ALL_TYPES.add(SpellConfigParameter.MANA_MULTIPLIER);
            ALL_TYPES.add(SpellConfigParameter.POWER_MULTIPLIER);
            NeoForge.EVENT_BUS.post(new RegisterConfigParametersEvent(ALL_TYPES::add));
        }
    }


    private Map<ResourceLocation, JsonElement> toJson(Map<ResourceLocation, byte[]> filestreams) {
        Map<ResourceLocation, JsonElement> configEntries = new HashMap<>();
        parseFailed = false;
        for (var entry : filestreams.entrySet()/*JsonElement elem : array*/) {
            var id = entry.getKey();
            var file = entry.getValue();
            try {
                JsonObject obj = gson.fromJson(new InputStreamReader(new ByteArrayInputStream(file)), JsonObject.class);
                if (obj == null) {
                    IronsSpellbooks.LOGGER.error("Failed to parse config file \"{}\": file is empty", id);
                    parseFailed = true;
                    continue;
                }
                configEntries.put(id, obj);
            } catch (Exception e) {
                IronsSpellbooks.LOGGER.error("Failed to parse config file \"{}\": {}", id, e.getMessage());
                parseFailed = true;
            }
        }
        return configEntries;
    }

    /**
     * @param applyGlobalConfig whether to read and apply the global config file (server-side only; clients receive global values pre-baked via sync)
     * @return <code>true</code> if all entries loaded successfully. <code>false</code> if any entries had errors loading
     */
    @SuppressWarnings("unchecked")
    private <T> boolean buildConfigManager(Map<ResourceLocation, JsonElement> configEntries, boolean applyGlobalConfig) {
        boolean hasErrors = parseFailed;
        parseFailed = false;
        ImmutableMap.Builder<AbstractSpell, SpellConfigHolder> builder = ImmutableMap.builder();
        RegistryOps<JsonElement> registryops = this.makeConditionalOps();
        Map<SpellConfigParameter<?>, Object> globalValues = applyGlobalConfig ?
                readGlobalConfig(registryops) : Collections.emptyMap();
        for (AbstractSpell spell : SpellRegistry.getAllSpells()) {
            // Manually build defaults from static data object
            SpellConfigHolder config = new SpellConfigHolder();
            DefaultConfig raw = spell.getDefaultConfig();
            ResourceLocation spellId = spell.getSkillId();
            SchoolType school = SchoolRegistry.getSchool(raw.schoolResource);
            if (school == null) {
                IronsSpellbooks.LOGGER.error("Spell \"{}\" declares unknown school \"{}\"; falling back to {}", spellId, raw.schoolResource, SchoolRegistry.EVOCATION_RESOURCE);
                hasErrors = true;
                school = SchoolRegistry.EVOCATION.get();
            }
            config.setDefaultValue(SpellConfigParameter.SCHOOL, school);
            config.setDefaultValue(SpellConfigParameter.MIN_RARITY, raw.minRarity);
            config.setDefaultValue(SpellConfigParameter.MAX_LEVEL, raw.maxLevel);
            config.setDefaultValue(SpellConfigParameter.ENABLED, raw.enabled);
            config.setDefaultValue(SpellConfigParameter.COOLDOWN_IN_SECONDS, raw.cooldownInSeconds);
            config.setDefaultValue(SpellConfigParameter.ALLOW_CRAFTING, raw.allowCrafting);
            // Handle user-specified Overrides
            JsonElement spellEntry = configEntries.get(spellId);
            if (spellEntry != null && !spellEntry.isJsonObject()) {
                IronsSpellbooks.LOGGER.error("Spell config \"{}\" is not a json object", spellId);
                hasErrors = true;
            } else if (spellEntry != null) {
                try {
                    JsonObject json = spellEntry.getAsJsonObject();
                    for (SpellConfigParameter<?> _paramType : ALL_TYPES) {
                        SpellConfigParameter<T> paramType = (SpellConfigParameter<T>) _paramType;
                        Optional<JsonElement> elem = resolveJsonElement(spellId, paramType, json);
                        if (elem.isPresent()) {
                            try {
                                T decoded = paramType.datatype().decode(registryops, elem.get()).getOrThrow().getFirst();
                                config.set(paramType, decoded);
                            } catch (Exception e) {
                                IronsSpellbooks.LOGGER.error("Parsing error loading spell config \"{}\" value for \"{}\": {}", spellId, paramType.key(), e.getLocalizedMessage());
                                hasErrors = true;
                            }
                        }
                    }
                } catch (RuntimeException e) {
                    IronsSpellbooks.LOGGER.error("Parsing error loading spell config {}: {}", spellId, e);
                    hasErrors = true;
                }
            }
            // Apply second pass for global config file
            for (var globalEntry : globalValues.entrySet()) {
                SpellConfigParameter<T> paramType = (SpellConfigParameter<T>) globalEntry.getKey();
                if (config.isDefault(paramType)) {
                    config.set(paramType, (T) globalEntry.getValue());
                }
            }
            builder.put(spell, config);
        }
        config = builder.build();
        // Second pass for events. Allows for full context (can reference existing default and modified config values)
        for (AbstractSpell spell : SpellRegistry.getAllSpells()) {
            NeoForge.EVENT_BUS.post(new ModifyDefaultConfigValuesEvent(spell, config.get(spell)));
        }
        // Schools and rarities may have changed; drop the registry's derived caches
        SpellRegistry.onConfigReload();
        return !hasErrors;
    }

    public static File getSpellConfigDir() {
        Path configDir = FMLPaths.CONFIGDIR.get();
        Path spellConfigDir = configDir.resolve(SUBCONFIG_FOLDER);
        File folder = spellConfigDir.toFile();
        if (!folder.exists()) {
            folder.mkdir();
        }
        return folder;
    }

    private static File initiateDefaultFiles(Gson gson) {
        File spellConfigDir = getSpellConfigDir();
        createDefaultGlobalConfig(gson, spellConfigDir);
        File spellbookDir = spellConfigDir.toPath().resolve("irons_spellbooks").toFile();
        if (!spellbookDir.exists()) {
            spellbookDir.mkdir();
            createExampleConfig(gson, spellbookDir.toPath().resolve("example.txt").toFile());
        }
        return spellbookDir;
    }

    public static Pair<Boolean, File> createDefaultGlobalConfig(Gson gson, File spellConfigDir) {
        File globalConfig = spellConfigDir.toPath().resolve(GLOBAL_CONFIG_FILE).toFile();
        if (globalConfig.exists()) {
            return Pair.of(false, globalConfig);
        }
        JsonObject json = new JsonObject();
        json.addProperty("_comment1", "Global spell configuration. Values here apply to ALL spells as fallback defaults.");
        json.addProperty("_comment2", "Per-spell config files OVERRIDE these values");
        json.addProperty("_comment3", "Hint: /irons_spellbooks config parameters shows all available parameter keys.");
        try (FileWriter writer = new FileWriter(globalConfig)) {
            gson.toJson(json, writer);
            return Pair.of(true, globalConfig);
        } catch (IOException e) {
            IronsSpellbooks.LOGGER.error("Failed to write global config file: {}", e.getMessage());
            return Pair.of(false, null);
        }
    }

    @SuppressWarnings("unchecked")
    private Map<SpellConfigParameter<?>, Object> readGlobalConfig(RegistryOps<JsonElement> registryops) {
        Map<SpellConfigParameter<?>, Object> result = new HashMap<>();
        File globalFile = getSpellConfigDir().toPath().resolve(GLOBAL_CONFIG_FILE).toFile();
        if (!globalFile.exists()) {
            return result;
        }
        try (FileReader reader = new FileReader(globalFile)) {
            JsonObject json = gson.fromJson(reader, JsonObject.class);
            if (json == null) return result;
            ResourceLocation globalId = ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "global_config");
            for (SpellConfigParameter<?> paramType : ALL_TYPES) {
                Optional<JsonElement> elem = resolveJsonElement(globalId, paramType, json);
                if (elem.isPresent()) {
                    try {
                        var decoded = paramType.datatype().decode(registryops, elem.get()).getOrThrow().getFirst();
                        result.put(paramType, decoded);
                    } catch (Exception e) {
                        IronsSpellbooks.LOGGER.error("Parsing error in global config for \"{}\": {}", paramType.key(), e.getLocalizedMessage());
                    }
                }
            }
            if (!result.isEmpty()) {
                IronsSpellbooks.LOGGER.info("Loaded {} global spell config parameters", result.size());
            }
        } catch (Exception e) {
            IronsSpellbooks.LOGGER.error("Failed to read global config: {}", e.getMessage());
        }
        return result;
    }

    public int countSpellsWithRedundantEntries() {
        RegistryOps<JsonElement> registryops = this.makeConditionalOps();
        Set<SpellConfigParameter<?>> globalParameters = readGlobalConfig(registryops).keySet();
        int spells = 0;
        for (var entry : getConfigFiles(getSpellConfigDir()).entrySet()) {
            JsonObject json = readConfigFile(entry.getValue());
            if (!getRedundantParameters(entry.getKey(), json, globalParameters, registryops).isEmpty()) {
                spells++;
            }
        }
        return spells;
    }

    /**
     * @return The number of entries removed
     */
    public int removeRedundantEntries() {
        RegistryOps<JsonElement> registryops = this.makeConditionalOps();
        Set<SpellConfigParameter<?>> globalParameters = readGlobalConfig(registryops).keySet();
        int removed = 0;
        for (var entry : getConfigFiles(getSpellConfigDir()).entrySet()) {
            File file = entry.getValue();
            JsonObject json = readConfigFile(file);
            List<SpellConfigParameter<?>> redundant = getRedundantParameters(entry.getKey(), json, globalParameters, registryops);
            if (redundant.isEmpty()) {
                continue;
            }
            for (SpellConfigParameter<?> param : redundant) {
                json.remove(param.key().toString());
                json.remove(param.key().getPath());
            }
            try {
                Files.writeString(file.toPath(), gson.toJson(json));
                removed += redundant.size();
            } catch (IOException e) {
                IronsSpellbooks.LOGGER.error("Failed to write config file \"{}\": {}", file.getPath(), e.getMessage());
            }
        }
        return removed;
    }

    private JsonObject readConfigFile(File file) {
        try {
            JsonObject json = gson.fromJson(Files.readString(file.toPath()), JsonObject.class);
            if (json != null) {
                return json;
            }
        } catch (IOException | JsonParseException e) {
            IronsSpellbooks.LOGGER.error("Failed to read config file \"{}\": {}", file.getPath(), e.getMessage());
        }
        return new JsonObject();
    }

    private static List<SpellConfigParameter<?>> getRedundantParameters(ResourceLocation spellId, JsonObject json, Set<SpellConfigParameter<?>> globalParameters, RegistryOps<JsonElement> registryops) {
        AbstractSpell spell = SpellRegistry.getSpell(spellId);
        List<SpellConfigParameter<?>> redundant = new ArrayList<>();
        for (SpellConfigParameter<?> param : ALL_TYPES) {
            // An entry equal to the spell's default still matters when it overrides a global value
            if (globalParameters.contains(param)) {
                continue;
            }
            Optional<?> value = resolveJsonElement(spellId, param, json)
                    .flatMap(element -> param.datatype().parse(registryops, element).result());
            if (value.isPresent() && value.get().equals(getSpellDefaultConfigValue(spell, param))) {
                redundant.add(param);
            }
        }
        return redundant;
    }

    private static Optional<JsonElement> resolveJsonElement(ResourceLocation spellId, SpellConfigParameter<?> dataType, JsonObject parent) {
        if (parent.has(dataType.key().toString())) {
            return Optional.of(parent.get(dataType.key().toString()));
        } else if (parent.has(dataType.key().getPath())) {
            if (!dataType.key().getNamespace().equals("irons_spellbooks")) {
                // Allow use of just path for irons_spellbooks namespaced entries. Give warning when other mods try to do it
                IronsSpellbooks.LOGGER.warn("Config for {} has ambiguous entry \"{}\", adapting to \"{}\"", spellId, dataType.key().getPath(), dataType.key());
            }
            return Optional.of(parent.get(dataType.key().getPath()));
        } else {
            return Optional.empty();
        }
    }

    public static <T> Pair<Boolean, File> createExampleConfig(Gson gson, File file) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("_comment1", "Config Files must be placed in a directory labeled with their mod id, and the file name must match the spell id!");
        jsonObject.addProperty("_comment2", "For global config: /config/irons_spellbooks_spell_config/<mod_id>/<spell_id>.json");
        jsonObject.addProperty("_comment3", "For datapacks: /data/<mod_id>/irons_spellbooks_spell_config/<spell_id>.json");
        for (SpellConfigParameter<?> _param : SpellConfigManager.ALL_TYPES) {
            SpellConfigParameter<T> param = (SpellConfigParameter<T>) _param;
            Codec<T> codec = param.datatype();
            DataResult<JsonElement> result = codec.encodeStart(JsonOps.INSTANCE, param.defaultValue().get());
            jsonObject.add(param.key().toString(), gson.toJsonTree(result.getOrThrow()));
//            extracted(gson, param, jsonObject);
        }
        try (FileWriter writer = new FileWriter(file)) {
            gson.toJson(jsonObject, writer);
            return Pair.of(true, file);
        } catch (IOException e) {
            IronsSpellbooks.LOGGER.error("Failed to write default config file {}: {}", file.getPath(), e.getMessage());
            return Pair.of(false, null);
        }
    }

    public static <T> Pair<Boolean, File> generateSpellConfigFile(Gson gson, AbstractSpell spell, boolean full, boolean override) {
        ResourceLocation resourceLocation = spell.getSkillId();
        try {
            File spellConfigDir = getSpellConfigDir();
            File modDir = spellConfigDir.toPath().resolve(resourceLocation.getNamespace()).toFile();
            if (!modDir.exists()) {
                modDir.mkdir();
            }
            File spellConfig = modDir.toPath().resolve(resourceLocation.getPath() + ".json").toFile();
            if (spellConfig.exists() && !override) {
                return Pair.of(false, spellConfig);
            }
            JsonObject json = new JsonObject();
            if (full) {
                for (SpellConfigParameter<?> _param : SpellConfigManager.ALL_TYPES) {
                    // fill file with spell's default values
                    SpellConfigParameter<T> param = (SpellConfigParameter<T>) _param;
                    Codec<T> codec = param.datatype();
                    DataResult<JsonElement> result = codec.encodeStart(JsonOps.INSTANCE, SpellConfigManager.getSpellDefaultConfigValue(spell, param));
                    json.add(param.key().toString(), gson.toJsonTree(result.getOrThrow()));
                }
            }
            try (FileWriter writer = new FileWriter(spellConfig)) {
                gson.toJson(json, writer);
            }
            return Pair.of(true, spellConfig);
        } catch (Exception e) {
            IronsSpellbooks.LOGGER.error("Could not generate config file: {}", e.getMessage());
            return Pair.of(false, null);
        }
    }
}
