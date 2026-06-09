package dev.lvstrng.argon.gui;

import dev.lvstrng.argon.Argon;
import dev.lvstrng.argon.gui.components.settings.*;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.*;
import dev.lvstrng.argon.utils.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Premium module card with modern styling, animations, and settings panel
 */
public class PremiumModuleCard {
    private final Module module;
    private final List<PremiumSettingComponent> settings = new ArrayList<>();
    
    // Position and size
    private int x, y, width, height;
    
    // State
    private boolean expanded = false;
    private boolean hovered = false;
    private boolean draggingSetting = false;
    
    // Animations
    private PremiumAnimations.AnimatedValue expandAnimation;
    private PremiumAnimations.AnimatedColor cardColor;
    private PremiumAnimations.FadeAnimation hoverAnimation;
    private PremiumAnimations.ScaleAnimation toggleAnimation;
    
    // Settings animation
    private PremiumAnimations.AnimatedValue settingsHeight;
    
    public PremiumModuleCard(Module module) {
        this.module = module;
        
        // Initialize animations
        this.expandAnimation = new PremiumAnimations.AnimatedValue(0, 0.2);
        this.cardColor = new PremiumAnimations.AnimatedColor(PremiumUI.SECONDARY_DARK, 0.15f);
        this.hoverAnimation = new PremiumAnimations.FadeAnimation(0, 0.2f);
        this.toggleAnimation = new PremiumAnimations.ScaleAnimation(1.0f);
        this.settingsHeight = new PremiumAnimations.AnimatedValue(0, 0.15);
        
        // Initialize settings components
        initializeSettings();
    }
    
    private void initializeSettings() {
        int settingY = height;
        for (Setting<?> setting : module.getSettings()) {
            PremiumSettingComponent component = createSettingComponent(setting, settingY);
            if (component != null) {
                settings.add(component);
                settingY += component.getHeight();
            }
        }
        
        // Update settings height target
        if (!settings.isEmpty()) {
            settingsHeight.setTarget(calculateSettingsHeight());
        }
    }
    
    private PremiumSettingComponent createSettingComponent(Setting<?> setting, int yOffset) {
        if (setting instanceof BooleanSetting booleanSetting) {
            return new PremiumCheckBox(booleanSetting, yOffset);
        } else if (setting instanceof NumberSetting numberSetting) {
            return new PremiumSlider(numberSetting, yOffset);
        } else if (setting instanceof ModeSetting<?> modeSetting) {
            return new PremiumModeBox(modeSetting, yOffset);
        } else if (setting instanceof KeybindSetting keybindSetting) {
            return new PremiumKeybindBox(keybindSetting, yOffset);
        } else if (setting instanceof StringSetting stringSetting) {
            return new PremiumStringBox(stringSetting, yOffset);
        } else if (setting instanceof MinMaxSetting minMaxSetting) {
            return new PremiumMinMaxSlider(minMaxSetting, yOffset);
        }
        return null;
    }
    
    private int calculateSettingsHeight() {
        int totalHeight = 0;
        for (PremiumSettingComponent setting : settings) {
            totalHeight += setting.getHeight() + PremiumUI.PADDING_SMALL;
        }
        return Math.max(0, totalHeight - PremiumUI.PADDING_SMALL);
    }
    
    public void updateAnimations() {
        expandAnimation.update();
        cardColor.update();
        hoverAnimation.update();
        toggleAnimation.update();
        settingsHeight.update();
        
        // Update card color based on module state
        Color targetColor;
        if (module.isEnabled()) {
            targetColor = PremiumUI.ACCENT_COLOR;
        } else if (hovered) {
            targetColor = PremiumUI.SECONDARY_DARK.brighter();
        } else {
            targetColor = PremiumUI.SECONDARY_DARK;
        }
        cardColor.setTarget(targetColor);
        
        // Update toggle animation based on module state
        float targetScale = module.isEnabled() ? 1.1f : 1.0f;
        toggleAnimation.setTarget(targetScale);
        toggleAnimation.update();
        
        // Update settings animations
        for (PremiumSettingComponent setting : settings) {
            setting.updateAnimations();
        }
    }
    
    public void render(DrawContext context, int x, int y, int width, int height, 
                      int mouseX, int mouseY, float delta) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        
        // Update hover state
        hovered = isMouseOver(mouseX, mouseY);
        
        // Calculate expanded height
        int expandedHeight = height + (int) settingsHeight.getValue();
        
        // Render card background with glassmorphism
        PremiumUI.renderGlassPanel(context, x, y, width, expandedHeight, 
            PremiumUI.CORNER_RADIUS_LARGE);
        
        // Render accent border for enabled modules
        if (module.isEnabled()) {
            float pulse = (float) (0.5 + 0.5 * Math.sin(System.currentTimeMillis() / 500.0));
            Color pulseColor = new Color(
                PremiumUI.ACCENT_COLOR.getRed(),
                PremiumUI.ACCENT_COLOR.getGreen(),
                PremiumUI.ACCENT_COLOR.getBlue(),
                (int)(150 * pulse)
            );
            
            RenderUtils.renderRoundedQuadOutline(context, pulseColor, 
                x - 1, y - 1, x + width + 1, y + expandedHeight + 1,
                PremiumUI.CORNER_RADIUS_LARGE + 1, PremiumUI.CORNER_RADIUS_LARGE + 1,
                PremiumUI.CORNER_RADIUS_LARGE + 1, PremiumUI.CORNER_RADIUS_LARGE + 1,
                2, 30);
        }
        
        // Render module icon/indicator
        renderModuleIcon(context, x, y, width, height);
        
        // Render module name
        renderModuleName(context, x, y, width, height);
        
        // Render toggle switch
        renderToggleSwitch(context, x, y, width, height, mouseX, mouseY);
        
        // Render settings button
        renderSettingsButton(context, x, y, width, height, mouseX, mouseY);
        
        // Render expanded settings
        if (expanded && settingsHeight.getValue() > 0) {
            renderSettings(context, mouseX, mouseY, delta);
        }
        
        // Render hover effect
        if (hoverAnimation.getOpacity() > 0) {
            Color hoverColor = new Color(255, 255, 255, (int)(15 * hoverAnimation.getOpacity()));
            RenderUtils.renderRoundedQuad(context, hoverColor, x, y, x + width, y + height,
                PremiumUI.CORNER_RADIUS_LARGE, PremiumUI.CORNER_RADIUS_LARGE,
                expanded ? 0 : PremiumUI.CORNER_RADIUS_LARGE, expanded ? 0 : PremiumUI.CORNER_RADIUS_LARGE, 30);
        }
    }
    
    private void renderModuleIcon(DrawContext context, int x, int y, int width, int height) {
        int iconSize = 24;
        int iconX = x + PremiumUI.PADDING_LARGE;
        int iconY = y + (height - iconSize) / 2;
        
        // Render icon background
        Color iconBg = module.isEnabled() ? PremiumUI.ACCENT_COLOR : PremiumUI.SECONDARY_DARK;
        RenderUtils.renderCircle(context, iconBg, 
            iconX + iconSize / 2, iconY + iconSize / 2, iconSize / 2, 20);
        
        // Render icon letter (first letter of module name)
        String iconText = module.getName().toString().substring(0, 1).toUpperCase();
        int textWidth = TextRenderer.getWidth(iconText);
        int textX = iconX + (iconSize - textWidth) / 2;
        int textY = iconY + (iconSize - 8) / 2;
        
        Color textColor = module.isEnabled() ? Color.WHITE : PremiumUI.TEXT_PRIMARY;
        TextRenderer.drawString(iconText, context, textX, textY, textColor.getRGB());
    }
    
    private void renderModuleName(DrawContext context, int x, int y, int width, int height) {
        String moduleName = module.getName().toString();
        int nameWidth = TextRenderer.getWidth(moduleName);
        
        int nameX = x + PremiumUI.PADDING_LARGE * 2 + 24; // Icon + padding
        int nameY = y + (height - 8) / 2;
        
        // Truncate name if too long
        int maxNameWidth = width - (PremiumUI.PADDING_LARGE * 3 + 24 + 80); // Icon + toggle + settings button
        if (nameWidth > maxNameWidth) {
            moduleName = truncateText(moduleName, maxNameWidth);
        }
        
        Color nameColor = module.isEnabled() ? PremiumUI.ACCENT_COLOR : PremiumUI.TEXT_PRIMARY;
        TextRenderer.drawString(moduleName, context, nameX, nameY, nameColor.getRGB());
        
        // Render description on hover
        if (hovered) {
            String description = module.getDescription().toString();
            if (!description.isEmpty()) {
                int descWidth = TextRenderer.getWidth(description);
                int descX = x + (width - descWidth) / 2;
                int descY = y + height + 4;
                
                // Tooltip background
                PremiumUI.renderGlassPanel(context, descX - 4, descY - 2, descWidth + 8, 12,
                    PremiumUI.CORNER_RADIUS_SMALL);
                
                TextRenderer.drawString(description, context, descX, descY, PremiumUI.TEXT_SECONDARY.getRGB());
            }
        }
    }
    
    private void renderToggleSwitch(DrawContext context, int x, int y, int width, int height, 
                                   int mouseX, int mouseY) {
        int toggleWidth = 40;
        int toggleHeight = 20;
        int toggleX = x + width - PremiumUI.PADDING_LARGE - toggleWidth - 40; // Leave space for settings button
        int toggleY = y + (height - toggleHeight) / 2;
        
        boolean toggleHovered = isMouseOver(toggleX, toggleY, toggleWidth, toggleHeight, mouseX, mouseY);
        
        // Apply scale animation
        float scale = toggleAnimation.getScale();
        int scaledToggleX = toggleX + (int)((toggleWidth * (1 - scale)) / 2);
        int scaledToggleY = toggleY + (int)((toggleHeight * (1 - scale)) / 2);
        int scaledToggleWidth = (int)(toggleWidth * scale);
        int scaledToggleHeight = (int)(toggleHeight * scale);
        
        PremiumUI.renderToggle(context, scaledToggleX, scaledToggleY, 
            scaledToggleWidth, scaledToggleHeight, module.isEnabled(), toggleHovered);
    }
    
    private void renderSettingsButton(DrawContext context, int x, int y, int width, int height, 
                                     int mouseX, int mouseY) {
        int buttonSize = 20;
        int buttonX = x + width - PremiumUI.PADDING_LARGE - buttonSize;
        int buttonY = y + (height - buttonSize) / 2;
        
        boolean buttonHovered = isMouseOver(buttonX, buttonY, buttonSize, buttonSize, mouseX, mouseY);
        
        // Button background
        Color buttonColor;
        if (expanded) {
            buttonColor = PremiumUI.ACCENT_COLOR;
        } else if (buttonHovered) {
            buttonColor = PremiumUI.SECONDARY_DARK.brighter();
        } else {
            buttonColor = PremiumUI.SECONDARY_DARK;
        }
        
        PremiumUI.renderGlassPanel(context, buttonX, buttonY, buttonSize, buttonSize,
            PremiumUI.CORNER_RADIUS_MEDIUM);
        
        // Settings icon (three dots)
        int dotSize = 2;
        int centerX = buttonX + buttonSize / 2;
        int centerY = buttonY + buttonSize / 2;
        
        Color dotColor = expanded ? Color.WHITE : PremiumUI.TEXT_SECONDARY;
        
        // Top dot
        RenderUtils.renderCircle(context, dotColor, centerX, centerY - 4, dotSize, 10);
        // Middle dot
        RenderUtils.renderCircle(context, dotColor, centerX, centerY, dotSize, 10);
        // Bottom dot
        RenderUtils.renderCircle(context, dotColor, centerX, centerY + 4, dotSize, 10);
        
        // Rotate dots when expanded
        if (expanded) {
            // Animate rotation
            float rotation = (float)(System.currentTimeMillis() % 2000) / 2000.0f * 360.0f;
            // Would need proper matrix transformations for actual rotation
        }
    }
    
    private void renderSettings(DrawContext context, int mouseX, int mouseY, float delta) {
        int settingsY = y + height;
        int settingsHeightValue = (int) settingsHeight.getValue();
        
        // Settings panel background
        PremiumUI.renderGlassPanel(context, x, settingsY, width, settingsHeightValue,
            PremiumUI.CORNER_RADIUS_LARGE);
        
        // Render settings separator
        context.fill(x + PremiumUI.PADDING_LARGE, settingsY, 
                    x + width - PremiumUI.PADDING_LARGE, settingsY + 1,
                    new Color(255, 255, 255, 40).getRGB());
        
        // Render individual settings
        int currentY = settingsY + PremiumUI.PADDING_MEDIUM;
        for (PremiumSettingComponent setting : settings) {
            setting.render(context, x, currentY, width - PremiumUI.PADDING_LARGE * 2, 
                setting.getHeight(), mouseX, mouseY, delta);
            currentY += setting.getHeight() + PremiumUI.PADDING_SMALL;
        }
    }
    
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // Check toggle switch click
        int toggleWidth = 40;
        int toggleHeight = 20;
        int toggleX = x + width - PremiumUI.PADDING_LARGE - toggleWidth - 40;
        int toggleY = y + (height - toggleHeight) / 2;
        
        if (isMouseOver(toggleX, toggleY, toggleWidth, toggleHeight, (int)mouseX, (int)mouseY)) {
            if (button == 0) {
                module.toggle();
                return true;
            }
        }
        
        // Check settings button click
        int buttonSize = 20;
        int buttonX = x + width - PremiumUI.PADDING_LARGE - buttonSize;
        int buttonY = y + (height - buttonSize) / 2;
        
        if (isMouseOver(buttonX, buttonY, buttonSize, buttonSize, (int)mouseX, (int)mouseY)) {
            if (button == 0 && !module.getSettings().isEmpty()) {
                expanded = !expanded;
                settingsHeight.setTarget(expanded ? calculateSettingsHeight() : 0);
                return true;
            }
        }
        
        // Check settings panel clicks
        if (expanded) {
            int settingsY = y + height;
            int currentY = settingsY + PremiumUI.PADDING_MEDIUM;
            
            for (PremiumSettingComponent setting : settings) {
                if (setting.mouseClicked(mouseX, mouseY, button, x + PremiumUI.PADDING_LARGE, currentY)) {
                    return true;
                }
                currentY += setting.getHeight() + PremiumUI.PADDING_SMALL;
            }
        }
        
        return false;
    }
    
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (expanded) {
            int settingsY = y + height;
            int currentY = settingsY + PremiumUI.PADDING_MEDIUM;
            
            for (PremiumSettingComponent setting : settings) {
                setting.mouseReleased(mouseX, mouseY, button, x + PremiumUI.PADDING_LARGE, currentY);
                currentY += setting.getHeight() + PremiumUI.PADDING_SMALL;
            }
        }
        
        draggingSetting = false;
        return false;
    }
    
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (expanded && draggingSetting) {
            int settingsY = y + height;
            int currentY = settingsY + PremiumUI.PADDING_MEDIUM;
            
            for (PremiumSettingComponent setting : settings) {
                if (setting.mouseDragged(mouseX, mouseY, button, deltaX, deltaY, 
                    x + PremiumUI.PADDING_LARGE, currentY)) {
                    return true;
                }
                currentY += setting.getHeight() + PremiumUI.PADDING_SMALL;
            }
        }
        return false;
    }
    
    public void keyPressed(int keyCode, int scanCode, int modifiers) {
        if (expanded) {
            for (PremiumSettingComponent setting : settings) {
                setting.keyPressed(keyCode, scanCode, modifiers);
            }
        }
    }
    
    public void onGuiClose() {
        expanded = false;
        settingsHeight.setImmediate(0);
        
        for (PremiumSettingComponent setting : settings) {
            setting.onGuiClose();
        }
    }
    
    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }
    
    private boolean isMouseOver(int mouseX, int mouseY) {
        int expandedHeight = height + (int) settingsHeight.getValue();
        return mouseX >= x && mouseX <= x + width && 
               mouseY >= y && mouseY <= y + expandedHeight;
    }
    
    private boolean isMouseOver(int x, int y, int width, int height, int mouseX, int mouseY) {
        return mouseX >= x && mouseX <= x + width && 
               mouseY >= y && mouseY <= y + height;
    }
    
    private String truncateText(String text, int maxWidth) {
        if (TextRenderer.getWidth(text) <= maxWidth) {
            return text;
        }
        
        String truncated = text + "...";
        while (TextRenderer.getWidth(truncated) > maxWidth && truncated.length() > 3) {
            truncated = truncated.substring(0, truncated.length() - 4) + "...";
        }
        
        return truncated;
    }
    
    // Abstract base class for premium setting components
    private abstract static class PremiumSettingComponent {
        protected final Setting<?> setting;
        protected final int baseHeight;
        
        protected PremiumSettingComponent(Setting<?> setting, int baseHeight) {
            this.setting = setting;
            this.baseHeight = baseHeight;
        }
        
        public abstract void render(DrawContext context, int x, int y, int width, int height,
                                   int mouseX, int mouseY, float delta);
        
        public abstract boolean mouseClicked(double mouseX, double mouseY, int button, int x, int y);
        public abstract void mouseReleased(double mouseX, double mouseY, int button, int x, int y);
        public abstract boolean mouseDragged(double mouseX, double mouseY, int button, 
                                           double deltaX, double deltaY, int x, int y);
        public abstract void keyPressed(int keyCode, int scanCode, int modifiers);
        public abstract void updateAnimations();
        public abstract void onGuiClose();
        
        public int getHeight() {
            return baseHeight;
        }
    }
    
    // Premium setting implementations would go here...
    // For now, I'll create placeholder classes
    
    private static class PremiumCheckBox extends PremiumSettingComponent {
        private final BooleanSetting booleanSetting;
        
        public PremiumCheckBox(BooleanSetting setting, int yOffset) {
            super(setting, 30);
            this.booleanSetting = setting;
        }
        
        @Override
        public void render(DrawContext context, int x, int y, int width, int height,
                          int mouseX, int mouseY, float delta) {
            // Render checkbox with premium styling
        }
        
        @Override public boolean mouseClicked(double mouseX, double mouseY, int button, int x, int y) { return false; }
        @Override public void mouseReleased(double mouseX, double mouseY, int button, int x, int y) {}
        @Override public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY, int x, int y) { return false; }
        @Override public void keyPressed(int keyCode, int scanCode, int modifiers) {}
        @Override public void updateAnimations() {}
        @Override public void onGuiClose() {}
    }
    
    private static class PremiumSlider extends PremiumSettingComponent {
        private final NumberSetting numberSetting;
        
        public PremiumSlider(NumberSetting setting, int yOffset) {
            super(setting, 40);
            this.numberSetting = setting;
        }
        
        @Override
        public void render(DrawContext context, int x, int y, int width, int height,
                          int mouseX, int mouseY, float delta) {
            // Render slider with premium styling
        }
        
        @Override public boolean mouseClicked(double mouseX, double mouseY, int button, int x, int y) { return false; }
        @Override public void mouseReleased(double mouseX, double mouseY, int button, int x, int y) {}
        @Override public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY, int x, int y) { return false; }
        @Override public void keyPressed(int keyCode, int scanCode, int modifiers) {}
        @Override public void updateAnimations() {}
        @Override public void onGuiClose() {}
    }
    
    // Other setting component classes would follow similar pattern...
    
    private static class PremiumModeBox extends PremiumSettingComponent {
        public PremiumModeBox(ModeSetting<?> setting, int yOffset) {
            super(setting, 35);
        }
        @Override public void render(DrawContext context, int x, int y, int width, int height, int mouseX, int mouseY, float delta) {}
        @Override public boolean mouseClicked(double mouseX, double mouseY, int button, int x, int y) { return false; }
        @Override public void mouseReleased(double mouseX, double mouseY, int button, int x, int y) {}
        @Override public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY, int x, int y) { return false; }
        @Override public void keyPressed(int keyCode, int scanCode, int modifiers) {}
        @Override public void updateAnimations() {}
        @Override public void onGuiClose() {}
    }
    
    private static class PremiumKeybindBox extends PremiumSettingComponent {
        public PremiumKeybindBox(KeybindSetting setting, int yOffset) {
            super(setting, 30);
        }
        @Override public void render(DrawContext context, int x, int y, int width, int height, int mouseX, int mouseY, float delta) {}
        @Override public boolean mouseClicked(double mouseX, double mouseY, int button, int x, int y) { return false; }
        @Override public void mouseReleased(double mouseX, double mouseY, int button, int x, int y) {}
        @Override public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY, int x, int y) { return false; }
        @Override public void keyPressed(int keyCode, int scanCode, int modifiers) {}
        @Override public void updateAnimations() {}
        @Override public void onGuiClose() {}
    }
    
    private static class PremiumStringBox extends PremiumSettingComponent {
        public PremiumStringBox(StringSetting setting, int yOffset) {
            super(setting, 30);
        }
        @Override public void render(DrawContext context, int x, int y, int width, int height, int mouseX, int mouseY, float delta) {}
        @Override public boolean mouseClicked(double mouseX, double mouseY, int button, int x, int y) { return false; }
        @Override public void mouseReleased(double mouseX, double mouseY, int button, int x, int y) {}
        @Override public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY, int x, int y) { return false; }
        @Override public void keyPressed(int keyCode, int scanCode, int modifiers) {}
        @Override public void updateAnimations() {}
        @Override public void onGuiClose() {}
    }
    
    private static class PremiumMinMaxSlider extends PremiumSettingComponent {
        public PremiumMinMaxSlider(MinMaxSetting setting, int yOffset) {
            super(setting, 45);
        }
        @Override public void render(DrawContext context, int x, int y, int width, int height, int mouseX, int mouseY, float delta) {}
        @Override public boolean mouseClicked(double mouseX, double mouseY, int button, int x, int y) { return false; }
        @Override public void mouseReleased(double mouseX, double mouseY, int button, int x, int y) {}
        @Override public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY, int x, int y) { return false; }
        @Override public void keyPressed(int keyCode, int scanCode, int modifiers) {}
        @Override public void updateAnimations() {}
        @Override public void onGuiClose() {}
    }
}