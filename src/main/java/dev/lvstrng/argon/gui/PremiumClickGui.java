package dev.lvstrng.argon.gui;

import dev.lvstrng.argon.Argon;
import dev.lvstrng.argon.module.Category;
import dev.lvstrng.argon.module.modules.client.ClickGUI;
import dev.lvstrng.argon.utils.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import static dev.lvstrng.argon.Argon.mc;

/**
 * Premium ClickGui with modern sidebar design, glassmorphism, and smooth animations
 */
public final class PremiumClickGui extends Screen {
    // UI Constants
    private static final int SIDEBAR_WIDTH = 180;
    private static final int HEADER_HEIGHT = 50;
    private static final int CATEGORY_ITEM_HEIGHT = 40;
    private static final int CONTENT_PADDING = 24;
    private static final int MODULE_CARD_WIDTH = 280;
    private static final int MODULE_CARD_HEIGHT = 50;
    private static final int SETTING_PANEL_WIDTH = 320;
    
    // UI State
    private Category selectedCategory = Category.COMBAT;
    private String searchQuery = "";
    private boolean isSearching = false;
    private int scrollOffset = 0;
    private int maxScroll = 0;
    
    // Animations
    private PremiumAnimations.AnimatedValue sidebarAnimation;
    private PremiumAnimations.AnimatedValue contentAnimation;
    private PremiumAnimations.AnimatedColor backgroundColor;
    private PremiumAnimations.FadeAnimation searchBarFade;
    
    // Components
    private List<PremiumModuleCard> moduleCards = new ArrayList<>();
    private PremiumAnimations.AnimatedValue categorySwitchAnimation;
    
    // Mouse state
    private double lastMouseX, lastMouseY;
    private boolean isDraggingScroll = false;
    private int dragStartY;
    
    public PremiumClickGui() {
        super(Text.empty());
        
        // Initialize animations
        sidebarAnimation = new PremiumAnimations.AnimatedValue(-SIDEBAR_WIDTH, 0.2);
        contentAnimation = new PremiumAnimations.AnimatedValue(mc.getWindow().getWidth(), 0.15);
        backgroundColor = new PremiumAnimations.AnimatedColor(new Color(0, 0, 0, 0), 0.08f);
        searchBarFade = new PremiumAnimations.FadeAnimation(0);
        categorySwitchAnimation = new PremiumAnimations.AnimatedValue(0, 0.25);
        
        // Start animations
        sidebarAnimation.setTarget(0);
        contentAnimation.setTarget(0);
        backgroundColor.setTarget(new Color(0, 0, 0, ClickGUI.background.getValue() ? 180 : 0));
        
        // Initialize module cards for selected category
        updateModuleCards();
    }
    
    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        lastMouseX = mouseX;
        lastMouseY = mouseY;
        
        // Update animations
        updateAnimations(delta);
        
        // Render background
        renderBackground(context, delta);
        
        // Apply unscaled projection for crisp UI
        RenderUtils.unscaledProjection(context);
        
        // Scale mouse coordinates
        int scaledMouseX = mouseX * (int) MinecraftClient.getInstance().getWindow().getScaleFactor();
        int scaledMouseY = mouseY * (int) MinecraftClient.getInstance().getWindow().getScaleFactor();
        
        // Render UI components
        renderSidebar(context, scaledMouseX, scaledMouseY, delta);
        renderContentArea(context, scaledMouseX, scaledMouseY, delta);
        renderSearchBar(context, scaledMouseX, scaledMouseY, delta);
        
        // Render module cards
        renderModuleCards(context, scaledMouseX, scaledMouseY, delta);
        
        // Restore scaled projection
        RenderUtils.scaledProjection(context);
        
        super.render(context, mouseX, mouseY, delta);
    }
    
    private void updateAnimations(float delta) {
        sidebarAnimation.update();
        contentAnimation.update();
        backgroundColor.update();
        searchBarFade.update();
        categorySwitchAnimation.update();
        
        // Update module card animations
        for (PremiumModuleCard card : moduleCards) {
            card.updateAnimations();
        }
    }
    
    private void renderBackground(DrawContext context, float delta) {
        if (mc.currentScreen == this) {
            if (Argon.INSTANCE.previousScreen != null) {
                Argon.INSTANCE.previousScreen.render(context, 0, 0, delta);
            }
            
            // Apply background color with animation
            Color bgColor = backgroundColor.getValue();
            context.fill(0, 0, mc.getWindow().getWidth(), mc.getWindow().getHeight(), bgColor.getRGB());
            
            // Apply blur effect (simulated with gradient overlay)
            if (bgColor.getAlpha() > 0) {
                context.fillGradient(0, 0, mc.getWindow().getWidth(), mc.getWindow().getHeight(),
                    0x20000000, 0x40000000);
            }
        }
    }
    
    private void renderSidebar(DrawContext context, int mouseX, int mouseY, float delta) {
        int sidebarX = (int) sidebarAnimation.getValue();
        int sidebarY = 0;
        int sidebarHeight = mc.getWindow().getHeight();
        
        // Render sidebar background with glassmorphism
        PremiumUI.renderGlassPanel(context, sidebarX, sidebarY, SIDEBAR_WIDTH, sidebarHeight, 
            PremiumUI.CORNER_RADIUS_LARGE);
        
        // Render sidebar header
        renderSidebarHeader(context, sidebarX, sidebarY, mouseX, mouseY);
        
        // Render category items
        renderCategoryItems(context, sidebarX, sidebarY, mouseX, mouseY);
        
        // Render sidebar accent line
        int accentLineX = sidebarX + SIDEBAR_WIDTH - 3;
        context.fill(accentLineX, 0, accentLineX + 3, sidebarHeight, PremiumUI.ACCENT_COLOR.getRGB());
    }
    
    private void renderSidebarHeader(DrawContext context, int sidebarX, int sidebarY, int mouseX, int mouseY) {
        int headerY = sidebarY + PremiumUI.PADDING_XLARGE;
        
        // Client title
        String title = "ARGON PREMIUM";
        int titleWidth = TextRenderer.getWidth(title);
        int titleX = sidebarX + (SIDEBAR_WIDTH - titleWidth) / 2;
        TextRenderer.drawString(title, context, titleX, headerY, PremiumUI.ACCENT_COLOR.getRGB());
        
        // Client version
        String version = "v" + Argon.INSTANCE.getVersion();
        int versionWidth = TextRenderer.getWidth(version);
        int versionX = sidebarX + (SIDEBAR_WIDTH - versionWidth) / 2;
        TextRenderer.drawString(version, context, versionX, headerY + 14, PremiumUI.TEXT_SECONDARY.getRGB());
        
        // Separator line
        int separatorY = headerY + 40;
        context.fill(sidebarX + PremiumUI.PADDING_LARGE, separatorY, 
                    sidebarX + SIDEBAR_WIDTH - PremiumUI.PADDING_LARGE, separatorY + 1,
                    new Color(255, 255, 255, 40).getRGB());
    }
    
    private void renderCategoryItems(DrawContext context, int sidebarX, int sidebarY, int mouseX, int mouseY) {
        int startY = sidebarY + HEADER_HEIGHT + PremiumUI.PADDING_XLARGE;
        
        Category[] categories = Category.values();
        for (int i = 0; i < categories.length; i++) {
            Category category = categories[i];
            int itemY = startY + (i * (CATEGORY_ITEM_HEIGHT + PremiumUI.PADDING_SMALL));
            
            boolean isSelected = category == selectedCategory;
            boolean isHovered = isMouseOverCategory(sidebarX, itemY, mouseX, mouseY);
            
            // Calculate animation offset for selected item highlight
            float highlightOffset = 0;
            if (isSelected) {
                highlightOffset = (float) Math.sin(System.currentTimeMillis() / 500.0) * 2;
            }
            
            // Render category item
            renderCategoryItem(context, sidebarX, itemY, category, isSelected, isHovered, highlightOffset);
        }
    }
    
    private void renderCategoryItem(DrawContext context, int x, int y, Category category, 
                                   boolean selected, boolean hovered, float highlightOffset) {
        int itemWidth = SIDEBAR_WIDTH - PremiumUI.PADDING_LARGE * 2;
        int itemX = x + PremiumUI.PADDING_LARGE;
        
        // Background
        Color bgColor;
        if (selected) {
            bgColor = PremiumUI.ACCENT_COLOR;
        } else if (hovered) {
            bgColor = PremiumUI.SECONDARY_DARK.brighter();
        } else {
            bgColor = PremiumUI.SECONDARY_DARK;
        }
        
        PremiumUI.renderGlassPanel(context, itemX, y, itemWidth, CATEGORY_ITEM_HEIGHT, 
            PremiumUI.CORNER_RADIUS_MEDIUM);
        
        // Add glow effect for selected item
        if (selected) {
            RenderUtils.renderRoundedQuadOutline(context, 
                new Color(PremiumUI.ACCENT_COLOR.getRed(), PremiumUI.ACCENT_COLOR.getGreen(),
                         PremiumUI.ACCENT_COLOR.getBlue(), 150),
                itemX - highlightOffset, y - highlightOffset,
                itemX + itemWidth + highlightOffset, y + CATEGORY_ITEM_HEIGHT + highlightOffset,
                PremiumUI.CORNER_RADIUS_MEDIUM + highlightOffset, PremiumUI.CORNER_RADIUS_MEDIUM + highlightOffset,
                PremiumUI.CORNER_RADIUS_MEDIUM + highlightOffset, PremiumUI.CORNER_RADIUS_MEDIUM + highlightOffset,
                2, 20);
        }
        
        // Category icon (placeholder - could be actual icons)
        int iconSize = 20;
        int iconX = itemX + PremiumUI.PADDING_MEDIUM;
        int iconY = y + (CATEGORY_ITEM_HEIGHT - iconSize) / 2;
        RenderUtils.renderCircle(context, 
            selected ? Color.WHITE : PremiumUI.TEXT_SECONDARY,
            iconX + iconSize / 2, iconY + iconSize / 2, iconSize / 2, 20);
        
        // Category name
        int textX = itemX + PremiumUI.PADDING_MEDIUM * 2 + iconSize;
        int textY = y + (CATEGORY_ITEM_HEIGHT - 8) / 2;
        Color textColor = selected ? Color.WHITE : PremiumUI.TEXT_PRIMARY;
        TextRenderer.drawString(category.name.toString(), context, textX, textY, textColor.getRGB());
        
        // Module count badge
        int moduleCount = Argon.INSTANCE.getModuleManager().getModulesInCategory(category).size();
        if (moduleCount > 0) {
            String countText = String.valueOf(moduleCount);
            int countWidth = TextRenderer.getWidth(countText);
            int countX = itemX + itemWidth - PremiumUI.PADDING_MEDIUM - countWidth;
            int countY = textY;
            
            Color countColor = selected ? Color.WHITE : PremiumUI.ACCENT_COLOR;
            TextRenderer.drawString(countText, context, countX, countY, countColor.getRGB());
        }
    }
    
    private void renderContentArea(DrawContext context, int mouseX, int mouseY, float delta) {
        int contentX = SIDEBAR_WIDTH + CONTENT_PADDING;
        int contentY = HEADER_HEIGHT;
        int contentWidth = mc.getWindow().getWidth() - contentX - CONTENT_PADDING;
        int contentHeight = mc.getWindow().getHeight() - contentY - CONTENT_PADDING;
        
        // Content area background
        PremiumUI.renderShadowPanel(context, contentX, contentY, contentWidth, contentHeight,
            PremiumUI.CORNER_RADIUS_XLARGE);
        
        // Category title
        String categoryTitle = selectedCategory.name.toString().toUpperCase();
        int titleWidth = TextRenderer.getWidth(categoryTitle);
        int titleX = contentX + PremiumUI.PADDING_XLARGE;
        int titleY = contentY + PremiumUI.PADDING_XLARGE;
        
        TextRenderer.drawString(categoryTitle, context, titleX, titleY, PremiumUI.TEXT_PRIMARY.getRGB());
        
        // Category description
        String description = getCategoryDescription(selectedCategory);
        int descWidth = TextRenderer.getWidth(description);
        int descX = titleX;
        int descY = titleY + 16;
        
        TextRenderer.drawString(description, context, descX, descY, PremiumUI.TEXT_SECONDARY.getRGB());
        
        // Module count
        int moduleCount = Argon.INSTANCE.getModuleManager().getModulesInCategory(selectedCategory).size();
        String countText = moduleCount + " MODULES";
        int countWidth = TextRenderer.getWidth(countText);
        int countX = contentX + contentWidth - PremiumUI.PADDING_XLARGE - countWidth;
        
        TextRenderer.drawString(countText, context, countX, descY, PremiumUI.ACCENT_COLOR.getRGB());
    }
    
    private void renderSearchBar(DrawContext context, int mouseX, int mouseY, float delta) {
        int searchBarWidth = 300;
        int searchBarHeight = 40;
        int searchBarX = mc.getWindow().getWidth() - searchBarWidth - CONTENT_PADDING;
        int searchBarY = PremiumUI.PADDING_XLARGE;
        
        // Animate search bar appearance
        float opacity = searchBarFade.getOpacity();
        if (opacity > 0) {
            // Search bar background
            Color bgColor = new Color(PremiumUI.PRIMARY_DARK.getRed(), PremiumUI.PRIMARY_DARK.getGreen(),
                PremiumUI.PRIMARY_DARK.getBlue(), (int)(PremiumUI.PRIMARY_DARK.getAlpha() * opacity));
            PremiumUI.renderGlassPanel(context, searchBarX, searchBarY, searchBarWidth, searchBarHeight,
                PremiumUI.CORNER_RADIUS_LARGE);
            
            // Search icon
            int iconSize = 20;
            int iconX = searchBarX + PremiumUI.PADDING_LARGE;
            int iconY = searchBarY + (searchBarHeight - iconSize) / 2;
            RenderUtils.renderCircle(context, 
                new Color(PremiumUI.TEXT_SECONDARY.getRed(), PremiumUI.TEXT_SECONDARY.getGreen(),
                         PremiumUI.TEXT_SECONDARY.getBlue(), (int)(PremiumUI.TEXT_SECONDARY.getAlpha() * opacity)),
                iconX + iconSize / 2, iconY + iconSize / 2, 6, 20);
            // Simple circle outline (draw another circle with different radius)
            RenderUtils.renderCircle(context,
                new Color(PremiumUI.TEXT_SECONDARY.getRed(), PremiumUI.TEXT_SECONDARY.getGreen(),
                         PremiumUI.TEXT_SECONDARY.getBlue(), (int)(PremiumUI.TEXT_SECONDARY.getAlpha() * opacity / 2)),
                iconX + iconSize / 2, iconY + iconSize / 2, 8, 20);
            
            // Search text
            String displayText = isSearching ? searchQuery : "Search modules...";
            Color textColor = new Color(
                isSearching ? PremiumUI.TEXT_PRIMARY.getRGB() : PremiumUI.TEXT_DISABLED.getRGB()
            );
            textColor = new Color(textColor.getRed(), textColor.getGreen(), textColor.getBlue(),
                (int)(textColor.getAlpha() * opacity));
            
            int textX = iconX + iconSize + PremiumUI.PADDING_MEDIUM;
            int textY = searchBarY + (searchBarHeight - 8) / 2;
            TextRenderer.drawString(displayText, context, textX, textY, textColor.getRGB());
            
            // Clear button if searching
            if (isSearching && !searchQuery.isEmpty()) {
                int clearSize = 16;
                int clearX = searchBarX + searchBarWidth - PremiumUI.PADDING_LARGE - clearSize;
                int clearY = searchBarY + (searchBarHeight - clearSize) / 2;
                boolean clearHovered = isMouseOver(clearX, clearY, clearSize, clearSize, mouseX, mouseY);
                
                Color clearColor = new Color(
                    clearHovered ? PremiumUI.ACCENT_COLOR.getRGB() : PremiumUI.TEXT_SECONDARY.getRGB()
                );
                clearColor = new Color(clearColor.getRed(), clearColor.getGreen(), clearColor.getBlue(),
                    (int)(clearColor.getAlpha() * opacity));
                
                // X icon using fill for lines (simplified)
                context.fill(clearX, clearY, clearX + clearSize, clearY + 1, clearColor.getRGB());
                context.fill(clearX + clearSize - 1, clearY, clearX + clearSize, clearY + clearSize, clearColor.getRGB());
            }
        }
    }
    
    private void renderModuleCards(DrawContext context, int mouseX, int mouseY, float delta) {
        int contentX = SIDEBAR_WIDTH + CONTENT_PADDING;
        int contentY = HEADER_HEIGHT + 80; // Below title area
        int contentWidth = mc.getWindow().getWidth() - contentX - CONTENT_PADDING;
        
        // Calculate visible area
        int visibleStartY = contentY;
        int visibleEndY = mc.getWindow().getHeight() - CONTENT_PADDING;
        int visibleHeight = visibleEndY - visibleStartY;
        
        // Enable scissor for scrolling
        context.enableScissor(contentX, visibleStartY, contentX + contentWidth, visibleEndY);
        
        // Calculate card positions with scroll offset
        int cardY = visibleStartY - scrollOffset;
        int cardsPerRow = Math.max(1, (contentWidth + PremiumUI.PADDING_MEDIUM) / 
            (MODULE_CARD_WIDTH + PremiumUI.PADDING_MEDIUM));
        
        for (int i = 0; i < moduleCards.size(); i++) {
            PremiumModuleCard card = moduleCards.get(i);
            
            // Calculate card position in grid
            int row = i / cardsPerRow;
            int col = i % cardsPerRow;
            int cardX = contentX + PremiumUI.PADDING_MEDIUM + 
                col * (MODULE_CARD_WIDTH + PremiumUI.PADDING_MEDIUM);
            int currentCardY = cardY + row * (MODULE_CARD_HEIGHT + PremiumUI.PADDING_MEDIUM);
            
            // Only render if card is visible
            if (currentCardY + MODULE_CARD_HEIGHT > visibleStartY && currentCardY < visibleEndY) {
                card.render(context, cardX, currentCardY, MODULE_CARD_WIDTH, MODULE_CARD_HEIGHT,
                    mouseX, mouseY, delta);
            }
            
            // Update card position for interaction
            card.setPosition(cardX, currentCardY);
        }
        
        context.disableScissor();
        
        // Render scrollbar if needed
        if (maxScroll > 0) {
            renderScrollbar(context, contentX + contentWidth - 8, visibleStartY, 
                visibleHeight, mouseX, mouseY);
        }
    }
    
    private void renderScrollbar(DrawContext context, int x, int y, int height, int mouseX, int mouseY) {
        int scrollbarWidth = 6;
        int scrollbarX = x - scrollbarWidth - 4;
        
        // Scrollbar track
        PremiumUI.renderGlassPanel(context, scrollbarX, y, scrollbarWidth, height,
            PremiumUI.CORNER_RADIUS_SMALL);
        
        // Calculate thumb size and position
        float visibleRatio = (float) height / (height + maxScroll);
        int thumbHeight = Math.max(20, (int)(height * visibleRatio));
        float scrollRatio = (float) scrollOffset / maxScroll;
        int thumbY = y + (int)((height - thumbHeight) * scrollRatio);
        
        // Thumb color based on hover/drag
        boolean thumbHovered = isMouseOver(scrollbarX, thumbY, scrollbarWidth, thumbHeight, mouseX, mouseY);
        Color thumbColor = isDraggingScroll || thumbHovered ? 
            PremiumUI.ACCENT_COLOR.brighter() : PremiumUI.ACCENT_COLOR;
        
        // Scrollbar thumb
        PremiumUI.renderGlassPanel(context, scrollbarX, thumbY, scrollbarWidth, thumbHeight,
            PremiumUI.CORNER_RADIUS_SMALL);
        
        // Thumb highlight
        if (thumbHovered || isDraggingScroll) {
            RenderUtils.renderRoundedQuadOutline(context, 
                new Color(255, 255, 255, 80), scrollbarX, thumbY,
                scrollbarX + scrollbarWidth, thumbY + thumbHeight,
                PremiumUI.CORNER_RADIUS_SMALL, PremiumUI.CORNER_RADIUS_SMALL,
                PremiumUI.CORNER_RADIUS_SMALL, PremiumUI.CORNER_RADIUS_SMALL,
                1, 10);
        }
    }
    
    private void updateModuleCards() {
        moduleCards.clear();
        
        // Filter modules by search query
        List<dev.lvstrng.argon.module.Module> modules = new ArrayList<>(
            Argon.INSTANCE.getModuleManager().getModulesInCategory(selectedCategory));
        
        if (!searchQuery.isEmpty()) {
            modules.removeIf(module -> 
                !module.getName().toString().toLowerCase().contains(searchQuery.toLowerCase()) &&
                !module.getDescription().toString().toLowerCase().contains(searchQuery.toLowerCase())
            );
        }
        
        // Create premium module cards
        for (dev.lvstrng.argon.module.Module module : modules) {
            moduleCards.add(new PremiumModuleCard(module));
        }
        
        // Calculate max scroll
        int contentX = SIDEBAR_WIDTH + CONTENT_PADDING;
        int contentWidth = mc.getWindow().getWidth() - contentX - CONTENT_PADDING;
        int cardsPerRow = Math.max(1, (contentWidth + PremiumUI.PADDING_MEDIUM) / 
            (MODULE_CARD_WIDTH + PremiumUI.PADDING_MEDIUM));
        int rows = (int) Math.ceil((double) moduleCards.size() / cardsPerRow);
        int totalHeight = rows * (MODULE_CARD_HEIGHT + PremiumUI.PADDING_MEDIUM);
        int visibleHeight = mc.getWindow().getHeight() - HEADER_HEIGHT - 80 - CONTENT_PADDING;
        
        maxScroll = Math.max(0, totalHeight - visibleHeight);
        scrollOffset = Math.min(scrollOffset, maxScroll);
    }
    
    private String getCategoryDescription(Category category) {
        switch (category) {
            case COMBAT: return "Combat modules for PvP and survival";
            case MISC: return "Utility and miscellaneous features";
            case RENDER: return "Visual enhancements and rendering tweaks";
            case CLIENT: return "Client settings and configuration";
            default: return "Modules for " + category.name;
        }
    }
    
    private boolean isMouseOverCategory(int sidebarX, int itemY, int mouseX, int mouseY) {
        int itemX = sidebarX + PremiumUI.PADDING_LARGE;
        int itemWidth = SIDEBAR_WIDTH - PremiumUI.PADDING_LARGE * 2;
        return isMouseOver(itemX, itemY, itemWidth, CATEGORY_ITEM_HEIGHT, mouseX, mouseY);
    }
    
    private boolean isMouseOver(int x, int y, int width, int height, int mouseX, int mouseY) {
        return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
    }
    
    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();
        
        mouseX *= (int) MinecraftClient.getInstance().getWindow().getScaleFactor();
        mouseY *= (int) MinecraftClient.getInstance().getWindow().getScaleFactor();
        
        // Handle search bar click
        int searchBarWidth = 300;
        int searchBarHeight = 40;
        int searchBarX = mc.getWindow().getWidth() - searchBarWidth - CONTENT_PADDING;
        int searchBarY = PremiumUI.PADDING_XLARGE;
        
        if (isMouseOver(searchBarX, searchBarY, searchBarWidth, searchBarHeight, (int)mouseX, (int)mouseY)) {
            isSearching = true;
            searchBarFade.setTarget(1);
            return true;
        }
        
        // Handle category selection
        int sidebarX = (int) sidebarAnimation.getValue();
        int startY = HEADER_HEIGHT + PremiumUI.PADDING_XLARGE;
        
        Category[] categories = Category.values();
        for (int i = 0; i < categories.length; i++) {
            int itemY = startY + (i * (CATEGORY_ITEM_HEIGHT + PremiumUI.PADDING_SMALL));
            
            if (isMouseOverCategory(sidebarX, itemY, (int)mouseX, (int)mouseY)) {
                if (selectedCategory != categories[i]) {
                    selectedCategory = categories[i];
                    categorySwitchAnimation.setTarget(1);
                    updateModuleCards();
                    scrollOffset = 0;
                }
                return true;
            }
        }
        
        // Handle module card clicks
        for (PremiumModuleCard card : moduleCards) {
            if (card.mouseClicked(mouseX, mouseY, button)) {
                return true;
            }
        }
        
        // Handle scrollbar click
        int contentX = SIDEBAR_WIDTH + CONTENT_PADDING;
        int contentWidth = mc.getWindow().getWidth() - contentX - CONTENT_PADDING;
        int visibleStartY = HEADER_HEIGHT + 80;
        int visibleEndY = mc.getWindow().getHeight() - CONTENT_PADDING;
        int visibleHeight = visibleEndY - visibleStartY;
        
        if (maxScroll > 0) {
            int scrollbarWidth = 6;
            int scrollbarX = contentX + contentWidth - scrollbarWidth - 4;
            
            float visibleRatio = (float) visibleHeight / (visibleHeight + maxScroll);
            int thumbHeight = Math.max(20, (int)(visibleHeight * visibleRatio));
            float scrollRatio = (float) scrollOffset / maxScroll;
            int thumbY = visibleStartY + (int)((visibleHeight - thumbHeight) * scrollRatio);
            
            if (isMouseOver(scrollbarX, thumbY, scrollbarWidth, thumbHeight, (int)mouseX, (int)mouseY)) {
                isDraggingScroll = true;
                dragStartY = (int)mouseY - thumbY;
                return true;
            }
        }
        
        return super.mouseClicked(click, doubled);
    }
    
    @Override
    public boolean mouseReleased(Click click) {
        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();
        
        mouseX *= (int) MinecraftClient.getInstance().getWindow().getScaleFactor();
        mouseY *= (int) MinecraftClient.getInstance().getWindow().getScaleFactor();
        
        // Handle scrollbar release
        if (isDraggingScroll && button == 0) {
            isDraggingScroll = false;
            return true;
        }
        
        // Handle module card releases
        for (PremiumModuleCard card : moduleCards) {
            card.mouseReleased(mouseX, mouseY, button);
        }
        
        return super.mouseReleased(click);
    }
    
    @Override
    public boolean mouseDragged(Click click, double deltaX, double deltaY) {
        double mouseX = click.x();
        double mouseY = click.y();
        int button = click.button();
        
        mouseX *= (int) MinecraftClient.getInstance().getWindow().getScaleFactor();
        mouseY *= (int) MinecraftClient.getInstance().getWindow().getScaleFactor();
        
        // Handle scrollbar dragging
        if (isDraggingScroll && button == 0) {
            int contentX = SIDEBAR_WIDTH + CONTENT_PADDING;
            int visibleStartY = HEADER_HEIGHT + 80;
            int visibleEndY = mc.getWindow().getHeight() - CONTENT_PADDING;
            int visibleHeight = visibleEndY - visibleStartY;
            
            float visibleRatio = (float) visibleHeight / (visibleHeight + maxScroll);
            int thumbHeight = Math.max(20, (int)(visibleHeight * visibleRatio));
            
            // Calculate new thumb position
            int newThumbY = (int)mouseY - dragStartY;
            newThumbY = Math.max(visibleStartY, Math.min(newThumbY, visibleEndY - thumbHeight));
            
            // Convert thumb position to scroll offset
            float thumbRatio = (float)(newThumbY - visibleStartY) / (visibleHeight - thumbHeight);
            scrollOffset = (int)(thumbRatio * maxScroll);
            
            return true;
        }
        
        // Handle module card dragging
        for (PremiumModuleCard card : moduleCards) {
            card.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
        }
        
        return super.mouseDragged(click, deltaX, deltaY);
    }
    
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        // Handle mouse wheel scrolling
        scrollOffset -= verticalAmount * 20;
        scrollOffset = Math.max(0, Math.min(scrollOffset, maxScroll));
        return true;
    }
    
    @Override
    public boolean keyPressed(KeyInput keyInput) {
        int keyCode = keyInput.key();
        int scanCode = keyInput.scancode();
        int modifiers = keyInput.modifiers();
        
        // Handle search input
        if (isSearching) {
            if (keyCode == 256) { // ESCAPE
                isSearching = false;
                searchQuery = "";
                searchBarFade.setTarget(0);
                updateModuleCards();
                return true;
            } else if (keyCode == 259) { // BACKSPACE
                if (!searchQuery.isEmpty()) {
                    searchQuery = searchQuery.substring(0, searchQuery.length() - 1);
                    updateModuleCards();
                }
                return true;
            } else if (keyCode == 257) { // ENTER
                isSearching = false;
                searchBarFade.setTarget(0);
                return true;
            }
            
            // Handle text input (simplified)
            // In a real implementation, you'd use GLFW character callback
        }
        
        // Handle module card key presses
        for (PremiumModuleCard card : moduleCards) {
            card.keyPressed(keyCode, scanCode, modifiers);
        }
        
        return super.keyPressed(keyInput);
    }
    
    @Override
    public boolean shouldPause() {
        return false;
    }
    
    @Override
    public void close() {
        Argon.INSTANCE.getModuleManager().getModule(ClickGUI.class).setEnabledStatus(false);
        onGuiClose();
    }
    
    public void onGuiClose() {
        // Animate closing
        sidebarAnimation.setTarget(-SIDEBAR_WIDTH);
        contentAnimation.setTarget(mc.getWindow().getWidth());
        backgroundColor.setTarget(new Color(0, 0, 0, 0));
        
        // Wait for animations to complete (simplified)
        try {
            Thread.sleep(200);
        } catch (InterruptedException e) {
            // Ignore
        }
        
        mc.setScreenAndRender(Argon.INSTANCE.previousScreen);
        
        // Clean up module cards
        for (PremiumModuleCard card : moduleCards) {
            card.onGuiClose();
        }
        moduleCards.clear();
    }
    
    @Override
    public void tick() {
        super.tick();
        
        // Update search bar fade based on focus
        if (isSearching && searchBarFade.getOpacity() < 1) {
            searchBarFade.setTarget(1);
        } else if (!isSearching && searchBarFade.getOpacity() > 0) {
            searchBarFade.setTarget(0);
        }
        
        // Update category switch animation
        if (categorySwitchAnimation.getValue() > 0) {
            categorySwitchAnimation.setTarget(0);
        }
    }
}