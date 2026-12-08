package com.sleepydylon.foodoverload.client;

import com.sleepydylon.foodoverload.kitchen.Cookware;
import com.sleepydylon.foodoverload.kitchen.Ing;
import com.sleepydylon.foodoverload.kitchen.KitchenRecipes;
import com.sleepydylon.foodoverload.kitchen.StoveRecipe;
import com.sleepydylon.foodoverload.menu.StoveMenu;
import com.sleepydylon.foodoverload.block.entity.StoveBlockEntity;
import com.sleepydylon.foodoverload.registry.Registration;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Furnace-like stove screen: fuel on the left, a grid of meals in the middle (greyed out when the kitchen is missing
 * something), finished food on the right. Click a meal to cook one, shift-click for eight, right-click to stop.
 */
public class StoveScreen extends AbstractContainerScreen<StoveMenu> {

    private static final Identifier BACKGROUND = Registration.id("textures/gui/container/stove.png");
    private static final Identifier LIT_SPRITE = Identifier.withDefaultNamespace("container/furnace/lit_progress");
    private static final Identifier BURN_SPRITE = Identifier.withDefaultNamespace("container/furnace/burn_progress");
    private static final Identifier RECIPE_SPRITE = Identifier.withDefaultNamespace("container/stonecutter/recipe");
    private static final Identifier RECIPE_SELECTED_SPRITE = Identifier.withDefaultNamespace("container/stonecutter/recipe_selected");
    private static final Identifier RECIPE_HIGHLIGHTED_SPRITE = Identifier.withDefaultNamespace("container/stonecutter/recipe_highlighted");

    public static final int GRID_X = 40;
    public static final int GRID_Y = 15;
    public static final int COLUMNS = 4;
    public static final int ROWS = 3;
    private static final int CELL_W = 16;
    private static final int CELL_H = 18;
    public static final int ARROW_X = 122;
    public static final int ARROW_Y = 34;
    public static final int FLAME_X = 18;
    public static final int FLAME_Y = 36;

    private int scrollRow;

    public StoveScreen(StoveMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.titleLabelY--;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractBackground(graphics, mouseX, mouseY, a);
        int x = this.leftPos;
        int y = this.topPos;
        graphics.blit(RenderPipelines.GUI_TEXTURED, BACKGROUND, x, y, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
        if (this.menu.isLit()) {
            int height = Mth.ceil(this.menu.litProgress() * 13.0F) + 1;
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, LIT_SPRITE, 14, 14, 0, 14 - height, x + FLAME_X, y + FLAME_Y + 14 - height, 14, height);
        }
        int width = Mth.ceil(this.menu.cookProgress() * 24.0F);
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, BURN_SPRITE, 24, 16, 0, 0, x + ARROW_X, y + ARROW_Y, width, 16);

        List<StoveRecipe> recipes = KitchenRecipes.stove();
        for (int cell = 0; cell < COLUMNS * ROWS; cell++) {
            int index = this.scrollRow * COLUMNS + cell;
            if (index >= recipes.size()) {
                break;
            }
            int cx = x + GRID_X + cell % COLUMNS * CELL_W;
            int cy = y + GRID_Y + cell / COLUMNS * CELL_H;
            boolean hovered = mouseX >= cx && mouseY >= cy && mouseX < cx + CELL_W && mouseY < cy + CELL_H;
            Identifier sprite = index == this.menu.selectedRecipe() && this.menu.queued() > 0 ? RECIPE_SELECTED_SPRITE
                    : hovered ? RECIPE_HIGHLIGHTED_SPRITE : RECIPE_SPRITE;
            graphics.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, cx, cy, CELL_W, CELL_H);
            graphics.item(recipes.get(index).makeResult(), cx, cy + 1);
            if (!this.canCook(recipes.get(index), index)) {
                // Dim meals the kitchen can't make right now.
                graphics.fill(cx, cy, cx + CELL_W, cy + CELL_H, 0xA0303030);
            }
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        super.extractLabels(graphics, mouseX, mouseY);
        int queued = this.menu.queued();
        if (queued > 0) {
            graphics.text(this.font, Component.literal("×" + queued), ARROW_X + 4, ARROW_Y + 18, 0xFF404040, false);
        }
        Cookware cookware = this.menu.cookware();
        Component status = cookware == null
                ? Component.translatable("container.foodoverload.stove.no_cookware").withStyle(ChatFormatting.DARK_RED)
                : cookware.displayName();
        graphics.text(this.font, status, this.imageWidth - 8 - this.font.width(status), this.titleLabelY, 0xFF404040, false);
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        super.extractTooltip(graphics, mouseX, mouseY);
        int index = this.recipeAt(mouseX, mouseY);
        if (index < 0) {
            return;
        }
        StoveRecipe recipe = KitchenRecipes.stove().get(index);
        ItemStack result = recipe.makeResult();
        List<Component> lines = new ArrayList<>();
        lines.add(result.getHoverName());
        lines.add(Component.translatable("container.foodoverload.stove.cookware", recipe.cookware().displayName()).withStyle(ChatFormatting.GRAY));
        for (Ing ingredient : recipe.ingredients()) {
            lines.add(Component.literal(" • ").append(ingredient.describe()).withStyle(ChatFormatting.GRAY));
        }
        if (this.menu.cookware() != recipe.cookware()) {
            lines.add(Component.translatable("container.foodoverload.stove.needs_cookware", recipe.cookware().displayName())
                    .withStyle(ChatFormatting.RED));
        } else if (!this.menu.isAvailable(index)) {
            lines.add(Component.translatable("container.foodoverload.stove.missing").withStyle(ChatFormatting.RED));
        } else {
            lines.add(Component.translatable("container.foodoverload.stove.hint").withStyle(ChatFormatting.DARK_GRAY));
        }
        graphics.setComponentTooltipForNextFrame(this.font, lines, mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int index = this.recipeAt(event.x(), event.y());
        if (index >= 0) {
            int id;
            if (event.button() == 1) {
                id = StoveBlockEntity.BUTTON_CANCEL;
            } else if (this.canCook(KitchenRecipes.stove().get(index), index)) {
                id = event.hasShiftDown() ? StoveBlockEntity.BUTTON_QUEUE_MANY + index : index;
            } else {
                return true;
            }
            this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_STONECUTTER_SELECT_RECIPE, 1.0F));
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, id);
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        int extraRows = Math.max(0, Mth.positiveCeilDiv(KitchenRecipes.stove().size(), COLUMNS) - ROWS);
        if (extraRows > 0 && this.isOverGrid(x, y)) {
            this.scrollRow = Mth.clamp(this.scrollRow - (int) Math.signum(scrollY), 0, extraRows);
            return true;
        }
        return super.mouseScrolled(x, y, scrollX, scrollY);
    }

    private boolean canCook(StoveRecipe recipe, int index) {
        return this.menu.cookware() == recipe.cookware() && this.menu.isAvailable(index);
    }

    private boolean isOverGrid(double mouseX, double mouseY) {
        double gx = mouseX - this.leftPos - GRID_X;
        double gy = mouseY - this.topPos - GRID_Y;
        return gx >= 0 && gy >= 0 && gx < COLUMNS * CELL_W && gy < ROWS * CELL_H;
    }

    /** Recipe index under the mouse, or -1. */
    private int recipeAt(double mouseX, double mouseY) {
        if (!this.isOverGrid(mouseX, mouseY)) {
            return -1;
        }
        int column = (int) (mouseX - this.leftPos - GRID_X) / CELL_W;
        int row = (int) (mouseY - this.topPos - GRID_Y) / CELL_H;
        int index = (this.scrollRow + row) * COLUMNS + column;
        return index < KitchenRecipes.stove().size() ? index : -1;
    }
}
