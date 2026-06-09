package dev.lvstrng.argon.utils;

import net.minecraft.client.gui.DrawContext;
import java.awt.*;

/**
 * Premium UI utility class for glassmorphism, shadows, gradients, and modern styling
 */
public class PremiumUI {
    
    // Premium color palette
    public static final Color PRIMARY_DARK = new Color(18, 18, 24, 240);
    public static final Color SECONDARY_DARK = new Color(28, 28, 36, 240);
    public static final Color ACCENT_COLOR = new Color(64, 156, 255, 255);
    public static final Color GLASS_EFFECT = new Color(255, 255, 255, 20);
    public static final Color SHADOW_COLOR = new Color(0, 0, 0, 120);
    
    // Typography colors
    public static final Color TEXT_PRIMARY = new Color(255, 255, 255, 255);
    public static final Color TEXT_SECONDARY = new Color(200, 200, 210, 255);
    public static final Color TEXT_DISABLED = new Color(150, 150, 160, 255);
    
    // Animation speeds
    public static final float ANIMATION_SPEED_FAST = 0.15f;
    public static final float ANIMATION_SPEED_MEDIUM = 0.1f;
    public static final float ANIMATION_SPEED_SLOW = 0.05f;
    
    // Spacing and sizing
    public static final int PADDING_SMALL = 4;
    public static final int PADDING_MEDIUM = 8;
    public static final int PADDING_LARGE = 16;
    public static final int PADDING_XLARGE = 24;
    
    public static final int CORNER_RADIUS_SMALL = 4;
    public static final int CORNER_RADIUS_MEDIUM = 8;
    public static final int CORNER_RADIUS_LARGE = 12;
    public static final int CORNER_RADIUS_XLARGE = 16;
    
    /**
     * Render a premium glassmorphism panel with rounded corners
     */
    public static void renderGlassPanel(DrawContext context, int x, int y, int width, int height, int cornerRadius) {
        // Main glass panel
        RenderUtils.renderRoundedQuad(context, PRIMARY_DARK, x, y, x + width, y + height, 
            cornerRadius, cornerRadius, cornerRadius, cornerRadius, 50);
        
        // Glass overlay effect
        RenderUtils.renderRoundedQuad(context, GLASS_EFFECT, x + 1, y + 1, x + width - 1, y + height - 1,
            cornerRadius - 1, cornerRadius - 1, cornerRadius - 1, cornerRadius - 1, 50);
        
        // Subtle border
        RenderUtils.renderRoundedQuadOutline(context, new Color(255, 255, 255, 30), x, y, x + width, y + height,
            cornerRadius, cornerRadius, cornerRadius, cornerRadius, 1, 50);
    }
    
    /**
     * Render a premium panel with subtle shadow
     */
    public static void renderShadowPanel(DrawContext context, int x, int y, int width, int height, int cornerRadius) {
        // Shadow layer (slightly larger and offset)
        RenderUtils.renderRoundedQuad(context, SHADOW_COLOR, x + 2, y + 2, x + width + 2, y + height + 2,
            cornerRadius, cornerRadius, cornerRadius, cornerRadius, 50);
        
        // Main panel
        renderGlassPanel(context, x, y, width, height, cornerRadius);
    }
    
    /**
     * Render a premium button with hover effects
     */
    public static void renderButton(DrawContext context, int x, int y, int width, int height, 
                                   String text, boolean hovered, boolean active, int cornerRadius) {
        Color bgColor;
        
        if (active) {
            bgColor = ACCENT_COLOR;
        } else if (hovered) {
            bgColor = SECONDARY_DARK.brighter();
        } else {
            bgColor = SECONDARY_DARK;
        }
        
        // Button background
        RenderUtils.renderRoundedQuad(context, bgColor, x, y, x + width, y + height,
            cornerRadius, cornerRadius, cornerRadius, cornerRadius, 50);
        
        // Button text
        int textWidth = TextRenderer.getWidth(text);
        int textX = x + (width - textWidth) / 2;
        int textY = y + (height - 8) / 2;
        
        Color textColor = active ? Color.WHITE : TEXT_PRIMARY;
        TextRenderer.drawString(text, context, textX, textY, textColor.getRGB());
        
        // Subtle border
        if (hovered || active) {
            RenderUtils.renderRoundedQuadOutline(context, ACCENT_COLOR, x, y, x + width, y + height,
                cornerRadius, cornerRadius, cornerRadius, cornerRadius, 1, 50);
        }
    }
    
    /**
     * Render a premium toggle switch
     */
    public static void renderToggle(DrawContext context, int x, int y, int width, int height, 
                                   boolean enabled, boolean hovered) {
        int toggleRadius = height / 2;
        int toggleX = enabled ? x + width - toggleRadius : x + toggleRadius;
        
        // Track background
        Color trackColor = hovered ? SECONDARY_DARK.brighter() : SECONDARY_DARK;
        RenderUtils.renderRoundedQuad(context, trackColor, x, y, x + width, y + height,
            toggleRadius, toggleRadius, toggleRadius, toggleRadius, 50);
        
        // Toggle thumb
        Color thumbColor = enabled ? ACCENT_COLOR : new Color(100, 100, 120, 255);
        RenderUtils.renderCircle(context, thumbColor, toggleX, y + toggleRadius, toggleRadius - 2, 30);
        
        // Glow effect when enabled
        if (enabled) {
            RenderUtils.renderCircle(context, new Color(ACCENT_COLOR.getRed(), ACCENT_COLOR.getGreen(), 
                ACCENT_COLOR.getBlue(), 100), toggleX, y + toggleRadius, toggleRadius, 20);
        }
    }
    
    /**
     * Render a premium slider
     */
    public static void renderSlider(DrawContext context, int x, int y, int width, int height,
                                   double value, double min, double max, boolean hovered, boolean dragging) {
        int sliderHeight = 6;
        int sliderY = y + (height - sliderHeight) / 2;
        int thumbSize = 16;
        
        // Calculate thumb position
        double percentage = (value - min) / (max - min);
        int thumbX = x + (int)((width - thumbSize) * percentage);
        
        // Track background
        RenderUtils.renderRoundedQuad(context, SECONDARY_DARK, x, sliderY, x + width, sliderY + sliderHeight,
            sliderHeight / 2, sliderHeight / 2, sliderHeight / 2, sliderHeight / 2, 50);
        
        // Filled track
        Color fillColor = dragging ? ACCENT_COLOR.brighter() : ACCENT_COLOR;
        RenderUtils.renderRoundedQuad(context, fillColor, x, sliderY, thumbX + thumbSize / 2, sliderY + sliderHeight,
            sliderHeight / 2, 0, sliderHeight / 2, 0, 50);
        
        // Slider thumb
        Color thumbColor = hovered || dragging ? ACCENT_COLOR.brighter() : ACCENT_COLOR;
        RenderUtils.renderCircle(context, thumbColor, thumbX + thumbSize / 2, sliderY + sliderHeight / 2, 
            thumbSize / 2 - 1, 30);
        
        // Thumb border
        RenderUtils.renderCircleOutline(context, Color.WHITE, thumbX + thumbSize / 2, sliderY + sliderHeight / 2,
            thumbSize / 2 - 1, 1, 30);
        
        // Glow effect when dragging
        if (dragging) {
            RenderUtils.renderCircle(context, new Color(ACCENT_COLOR.getRed(), ACCENT_COLOR.getGreen(),
                ACCENT_COLOR.getBlue(), 80), thumbX + thumbSize / 2, sliderY + sliderHeight / 2,
                thumbSize / 2 + 2, 20);
        }
    }
    
    /**
     * Render a premium dropdown/select box
     */
    public static void renderDropdown(DrawContext context, int x, int y, int width, int height,
                                     String value, boolean hovered, boolean expanded) {
        // Background
        Color bgColor = hovered ? SECONDARY_DARK.brighter() : SECONDARY_DARK;
        RenderUtils.renderRoundedQuad(context, bgColor, x, y, x + width, y + height,
            CORNER_RADIUS_MEDIUM, CORNER_RADIUS_MEDIUM, CORNER_RADIUS_MEDIUM, CORNER_RADIUS_MEDIUM, 50);
        
        // Text
        int textX = x + PADDING_MEDIUM;
        int textY = y + (height - 8) / 2;
        TextRenderer.drawString(value, context, textX, textY, TEXT_PRIMARY.getRGB());
        
        // Dropdown arrow
        int arrowSize = 8;
        int arrowX = x + width - PADDING_MEDIUM - arrowSize;
        int arrowY = y + (height - arrowSize) / 2;
        
        // Draw arrow (simple triangle)
        if (expanded) {
            // Arrow pointing up
            RenderUtils.fillTriangle(context, ACCENT_COLOR, 
                arrowX, arrowY + arrowSize,
                arrowX + arrowSize / 2, arrowY,
                arrowX + arrowSize, arrowY + arrowSize);
        } else {
            // Arrow pointing down
            RenderUtils.fillTriangle(context, TEXT_SECONDARY,
                arrowX, arrowY,
                arrowX + arrowSize / 2, arrowY + arrowSize,
                arrowX + arrowSize, arrowY);
        }
        
        // Border
        RenderUtils.renderRoundedQuadOutline(context, new Color(255, 255, 255, 40), x, y, x + width, y + height,
            CORNER_RADIUS_MEDIUM, CORNER_RADIUS_MEDIUM, CORNER_RADIUS_MEDIUM, CORNER_RADIUS_MEDIUM, 1, 50);
    }
    
    /**
     * Create a gradient color between two colors
     */
    public static Color gradient(Color start, Color end, float progress) {
        int r = (int)(start.getRed() + (end.getRed() - start.getRed()) * progress);
        int g = (int)(start.getGreen() + (end.getGreen() - start.getGreen()) * progress);
        int b = (int)(start.getBlue() + (end.getBlue() - start.getBlue()) * progress);
        int a = (int)(start.getAlpha() + (end.getAlpha() - start.getAlpha()) * progress);
        
        return new Color(
            Math.min(255, Math.max(0, r)),
            Math.min(255, Math.max(0, g)),
            Math.min(255, Math.max(0, b)),
            Math.min(255, Math.max(0, a))
        );
    }
    
    /**
     * Apply blur effect (simulated with transparency and glow)
     */
    public static void applyBlurEffect(DrawContext context, int x, int y, int width, int height, int blurRadius) {
        // Simulated blur with multiple layered rectangles
        for (int i = 0; i < blurRadius; i++) {
            int offset = i * 2;
            Color blurColor = new Color(0, 0, 0, 10 + i * 5);
            
            RenderUtils.renderRoundedQuad(context, blurColor, 
                x - offset, y - offset, 
                x + width + offset, y + height + offset,
                CORNER_RADIUS_LARGE + offset, CORNER_RADIUS_LARGE + offset,
                CORNER_RADIUS_LARGE + offset, CORNER_RADIUS_LARGE + offset, 50);
        }
    }
}