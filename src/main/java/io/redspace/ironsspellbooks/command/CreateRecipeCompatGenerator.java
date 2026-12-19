package io.redspace.ironsspellbooks.command;

import net.minecraft.core.registries.BuiltInRegistries;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.serialization.JsonOps;
import io.redspace.ironsspellbooks.IronsSpellbooks;
import io.redspace.ironsspellbooks.registries.RecipeRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeManager;

import java.io.File;
import java.io.FileWriter;

public class CreateRecipeCompatGenerator {


    private static Object invoke(Object target, String method) {
        try {
            return target.getClass().getMethod(method).invoke(target);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Unable to read alchemist recipe field: " + method, exception);
        }
    }
    public static int run(CommandContext<CommandSourceStack> context) {
        RecipeManager recipeManager = (net.minecraft.world.item.crafting.RecipeManager) Minecraft.getInstance().level.recipeAccess();
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        new File("create_compat").mkdir();
        recipeManager.getRecipes().stream().filter(holder -> holder.value().getType() == RecipeRegistry.ALCHEMIST_CAULDRON_EMPTY_TYPE.get())
                .forEach(
                        recipeHolder -> {
                            Object recipe = recipeHolder.value();
                            ItemStack resultStack = (ItemStack) invoke(recipe, "result");
                            FluidStack fluidStack = (FluidStack) invoke(recipe, "fluid");
                            Ingredient inputIngredient = (Ingredient) invoke(recipe, "input");
                            Identifier resultId = BuiltInRegistries.ITEM.getKey(resultStack.getItem());
                            if (resultId.getNamespace().equals("irons_spellbooks")) {
                                String stringJson = String.format(FILL_FORMAT,
                                        Ingredient.CODEC.encodeStart(JsonOps.INSTANCE, inputIngredient).getOrThrow().toString(),
                                        BuiltInRegistries.FLUID.getKey(fluidStack.getFluid()).toString(),
                                        fluidStack.getAmount(),
                                        BuiltInRegistries.ITEM.getKey(resultStack.getItem()).toString()
                                );
                                String outputFilepath = String.format("create_compat/create_fill_%s.json", recipeHolder.id().identifier().getPath().split("/", 2)[1].split("_", 2)[1]);
                                var file = new File(outputFilepath);
                                try (FileWriter writer = new FileWriter(file)) {
                                    writer.write(stringJson);
                                } catch (Exception e) {
                                    IronsSpellbooks.LOGGER.debug("Failed to generate recipe \"{}\": {}", outputFilepath, e.getMessage());
                                }
                            }
                        }
                );
        recipeManager.getRecipes().stream().filter(holder -> holder.value().getType() == RecipeRegistry.ALCHEMIST_CAULDRON_FILL_TYPE.get())
                .forEach(
                        recipeHolder -> {
                            Object recipe = recipeHolder.value();
                            FluidStack resultFluid = (FluidStack) invoke(recipe, "result");
                            ItemStack returnedStack = (ItemStack) invoke(recipe, "returned");
                            Ingredient inputIngredient = (Ingredient) invoke(recipe, "input");
                            Identifier inputId = BuiltInRegistries.FLUID.getKey(resultFluid.getFluid());
                            if (inputId.getNamespace().equals("irons_spellbooks")) {
                                String stringJson = String.format(EMPTY_FORMAT,
                                        Ingredient.CODEC.encodeStart(JsonOps.INSTANCE, inputIngredient).getOrThrow().toString(),
                                        BuiltInRegistries.ITEM.getKey(returnedStack.getItem()).toString(),
                                        BuiltInRegistries.FLUID.getKey(resultFluid.getFluid()).toString(),
                                        resultFluid.getAmount()
                                );
                                new File("create_compat").mkdir();
                                String outputFilepath = String.format("create_compat/create_empty_%s.json", recipeHolder.id().identifier().getPath().split("/", 2)[1].split("_", 2)[1]);
                                var file = new File(outputFilepath);
                                try (FileWriter writer = new FileWriter(file)) {
                                    writer.write(stringJson);
                                } catch (Exception e) {
                                    IronsSpellbooks.LOGGER.debug("Failed to generate recipe \"{}\": {}", outputFilepath, e.getMessage());
                                }
                            }
                        }
                );
        return 1;
    }

    private static final String EMPTY_FORMAT =
            """
                    {
                      "neoforge:conditions": [
                        {
                          "type": "neoforge:mod_loaded",
                          "modid": "create"
                        }
                      ],
                      "type": "create:emptying",
                      "ingredients": [
                        %s
                      ],
                      "results": [
                        {
                          "id": "%s"
                        },
                        {
                          "id": "%s",
                          "amount": %s
                        }
                      ]
                    }
                    """;
    private static final String FILL_FORMAT =
            """
                    {
                      "neoforge:conditions": [
                        {
                          "type": "neoforge:mod_loaded",
                          "modid": "create"
                        }
                      ],
                      "type": "create:filling",
                      "ingredients": [
                        %s,
                        {
                          "type": "neoforge:single",
                          "fluid": "%s",
                          "amount": %s
                        }
                      ],
                      "results": [
                        {
                          "id": "%s"
                        }
                      ]
                    }
                    """;
}
