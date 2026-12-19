package io.redspace.ironsspellbooks.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.IdentifierArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Clearable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.StructureBlock;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.StructureMode;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public class PlaceStructureTemplatesCommand {
    private static final int DEFAULT_SPACING = 4;
    private static final int PLACE_FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    private static final SuggestionProvider<CommandSourceStack> DIRECTORY_SUGGESTIONS = (context, builder) -> {
        Set<String> directories = new TreeSet<>();
        context.getSource().getLevel().getStructureTemplateManager().listTemplates().forEach(id -> {
            String path = id.getPath();
            for (int slash = path.indexOf('/'); slash >= 0; slash = path.indexOf('/', slash + 1)) {
                directories.add(id.getNamespace() + ":" + path.substring(0, slash + 1));
            }
        });
        return SharedSuggestionProvider.suggest(directories, builder);
    };

    public static LiteralArgumentBuilder<CommandSourceStack> command() {
        return Commands.literal("placeStructures")
                .then(Commands.argument("directory", IdentifierArgument.id())
                        .suggests(DIRECTORY_SUGGESTIONS)
                        .executes(context -> place(context, DEFAULT_SPACING, 0))
                        .then(Commands.argument("spacing", IntegerArgumentType.integer(0))
                                .executes(context -> place(context, IntegerArgumentType.getInteger(context, "spacing"), 0))
                                .then(Commands.argument("columns", IntegerArgumentType.integer(1))
                                        .executes(context -> place(context, IntegerArgumentType.getInteger(context, "spacing"), IntegerArgumentType.getInteger(context, "columns"))))));
    }

    private static int place(CommandContext<CommandSourceStack> context, int spacing, int columns) {
        CommandSourceStack source = context.getSource();
        ServerLevel level = source.getLevel();
        StructureTemplateManager manager = source.getLevel().getStructureTemplateManager();
        Identifier directory = IdentifierArgument.getId(context, "directory");
        String prefix = templatePathPrefix(directory.getPath());

        List<Identifier> ids = manager.listTemplates()
                .filter(id -> id.getNamespace().equals(directory.getNamespace()) && id.getPath().startsWith(prefix))
                .sorted()
                .toList();
        if (ids.isEmpty()) {
            source.sendFailure(Component.literal("No structure templates in " + directory.getNamespace() + ":" + prefix));
            return 0;
        }
        if (columns == 0) {
            columns = (int) Math.ceil(Math.sqrt(ids.size()));
        }

        BlockPos origin = BlockPos.containing(source.getPosition());
        List<String> oversized = new ArrayList<>();
        int x = 0;
        int z = 0;
        int rowDepth = 0;
        int placed = 0;
        for (int i = 0; i < ids.size(); i++) {
            if (i > 0 && i % columns == 0) {
                x = 0;
                z += rowDepth + spacing;
                rowDepth = 0;
            }
            Identifier id = ids.get(i);
            StructureTemplate template = manager.get(id).orElse(null);
            if (template == null) {
                source.sendFailure(Component.literal("Could not load " + id));
                continue;
            }
            Vec3i size = template.getSize();
            BlockPos corner = origin.offset(x, 0, z);
            placeTemplate(level, template, corner);
            placeStructureBlock(level, id, template, corner);
            if (size.getX() > StructureBlockEntity.MAX_SIZE_PER_AXIS || size.getY() > StructureBlockEntity.MAX_SIZE_PER_AXIS || size.getZ() > StructureBlockEntity.MAX_SIZE_PER_AXIS) {
                oversized.add(id.toString());
            }
            x += size.getX() + spacing;
            rowDepth = Math.max(rowDepth, size.getZ());
            placed++;
        }

        int count = placed;
        source.sendSuccess(() -> Component.literal(String.format("Placed %d structure templates from %s:%s at %s", count, directory.getNamespace(), prefix, origin.toShortString())), true);
        if (!oversized.isEmpty()) {
            source.sendFailure(Component.literal("Larger than " + StructureBlockEntity.MAX_SIZE_PER_AXIS + " on an axis, the structure block cannot save these whole: " + String.join(", ", oversized)));
        }
        return count;
    }

    private static String templatePathPrefix(String path) {
        for (String root : List.of("structure/", "structures/")) {
            if (path.startsWith(root)) {
                path = path.substring(root.length());
                break;
            }
        }
        return path.isEmpty() || path.endsWith("/") ? path : path + "/";
    }

    private static void placeTemplate(ServerLevel level, StructureTemplate template, BlockPos corner) {
        // Templates omit void cells, so prefill keeps them void on re-save
        BlockState structureVoid = Blocks.STRUCTURE_VOID.defaultBlockState();
        for (BlockPos pos : BlockPos.betweenClosed(corner, corner.offset(template.getSize()).offset(-1, -1, -1))) {
            if (level.getBlockEntity(pos) instanceof Clearable clearable) {
            clearable.clearContent();
        }
            level.setBlock(pos, structureVoid, PLACE_FLAGS);
        }
        StructurePlaceSettings settings = new StructurePlaceSettings().setKnownShape(true);
        template.placeInWorld(level, corner, corner, settings, level.getRandom(), PLACE_FLAGS);
    }

    private static void placeStructureBlock(ServerLevel level, Identifier id, StructureTemplate template, BlockPos corner) {
        BlockPos pos = corner.below();
        if (level.getBlockEntity(pos) instanceof Clearable clearable) {
            clearable.clearContent();
        }
        level.setBlock(pos, Blocks.STRUCTURE_BLOCK.defaultBlockState().setValue(StructureBlock.MODE, StructureMode.SAVE), Block.UPDATE_ALL);
        if (!(level.getBlockEntity(pos) instanceof StructureBlockEntity structureBlock)) {
            return;
        }
        Vec3i size = template.getSize();
        boolean hasEntities = !template.save(new CompoundTag()).getList("entities").isEmpty();

        CompoundTag tag = new CompoundTag();
        tag.putString("name", id.toString());
        tag.putString("author", template.getAuthor());
        tag.putString("metadata", "");
        tag.putInt("posX", 0);
        tag.putInt("posY", 1);
        tag.putInt("posZ", 0);
        tag.putInt("sizeX", size.getX());
        tag.putInt("sizeY", size.getY());
        tag.putInt("sizeZ", size.getZ());
        tag.putString("rotation", Rotation.NONE.name());
        tag.putString("mirror", Mirror.NONE.name());
        tag.putString("mode", StructureMode.SAVE.name());
        tag.putBoolean("ignoreEntities", !hasEntities);
        tag.putBoolean("showboundingbox", true);
        tag.putFloat("integrity", 1.0F);
        structureBlock.loadCustomOnly(net.minecraft.world.level.storage.TagValueInput.create(net.minecraft.util.ProblemReporter.DISCARDING, level.registryAccess(), tag));
        structureBlock.setChanged();
        level.sendBlockUpdated(pos, structureBlock.getBlockState(), structureBlock.getBlockState(), Block.UPDATE_CLIENTS);
    }
}
