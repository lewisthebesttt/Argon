package dev.lvstrng.argon.utils;

import java.awt.*;

/**
 * Premium animation utilities for smooth UI transitions
 */
public class PremiumAnimations {
    
    /**
     * Smooth value animation with easing
     */
    public static class AnimatedValue {
        private double current;
        private double target;
        private double speed;
        private boolean completed = true;
        
        public AnimatedValue(double initial) {
            this.current = initial;
            this.target = initial;
            this.speed = 0.1;
        }
        
        public AnimatedValue(double initial, double speed) {
            this.current = initial;
            this.target = initial;
            this.speed = speed;
        }
        
        public void setTarget(double target) {
            this.target = target;
            this.completed = false;
        }
        
        public void setImmediate(double value) {
            this.current = value;
            this.target = value;
            this.completed = true;
        }
        
        public void update() {
            if (completed) return;
            
            double diff = target - current;
            if (Math.abs(diff) < 0.001) {
                current = target;
                completed = true;
                return;
            }
            
            // Easing function (smooth step)
            current += diff * speed;
        }
        
        public double getValue() {
            return current;
        }
        
        public boolean isCompleted() {
            return completed;
        }
        
        public double getTarget() {
            return target;
        }
    }
    
    /**
     * Color animation with smooth transitions
     */
    public static class AnimatedColor {
        private Color current;
        private Color target;
        private float speed;
        private boolean completed = true;
        
        public AnimatedColor(Color initial) {
            this.current = initial;
            this.target = initial;
            this.speed = 0.1f;
        }
        
        public AnimatedColor(Color initial, float speed) {
            this.current = initial;
            this.target = initial;
            this.speed = speed;
        }
        
        public void setTarget(Color target) {
            this.target = target;
            this.completed = false;
        }
        
        public void setImmediate(Color color) {
            this.current = color;
            this.target = color;
            this.completed = true;
        }
        
        public void update() {
            if (completed) return;
            
            if (current.equals(target)) {
                completed = true;
                return;
            }
            
            // Interpolate each color component
            int r = interpolate(current.getRed(), target.getRed(), speed);
            int g = interpolate(current.getGreen(), target.getGreen(), speed);
            int b = interpolate(current.getBlue(), target.getBlue(), speed);
            int a = interpolate(current.getAlpha(), target.getAlpha(), speed);
            
            current = new Color(r, g, b, a);
            
            if (Math.abs(current.getRed() - target.getRed()) < 2 &&
                Math.abs(current.getGreen() - target.getGreen()) < 2 &&
                Math.abs(current.getBlue() - target.getBlue()) < 2 &&
                Math.abs(current.getAlpha() - target.getAlpha()) < 2) {
                current = target;
                completed = true;
            }
        }
        
        private int interpolate(int from, int to, float progress) {
            return (int)(from + (to - from) * progress);
        }
        
        public Color getValue() {
            return current;
        }
        
        public boolean isCompleted() {
            return completed;
        }
    }
    
    /**
     * Scale animation with bounce effect
     */
    public static class ScaleAnimation {
        private float scale;
        private float targetScale;
        private float velocity;
        private float damping = 0.8f;
        private float spring = 0.3f;
        
        public ScaleAnimation(float initial) {
            this.scale = initial;
            this.targetScale = initial;
            this.velocity = 0;
        }
        
        public void setTarget(float target) {
            this.targetScale = target;
        }
        
        public void update() {
            float force = (targetScale - scale) * spring;
            velocity += force;
            velocity *= damping;
            scale += velocity;
            
            // Clamp to prevent overshoot
            if (Math.abs(scale - targetScale) < 0.01f && Math.abs(velocity) < 0.01f) {
                scale = targetScale;
                velocity = 0;
            }
        }
        
        public float getScale() {
            return scale;
        }
        
        public void setImmediate(float value) {
            this.scale = value;
            this.targetScale = value;
            this.velocity = 0;
        }
    }
    
    /**
     * Fade animation for opacity
     */
    public static class FadeAnimation {
        private float opacity;
        private float targetOpacity;
        private float speed;
        
        public FadeAnimation(float initial) {
            this.opacity = initial;
            this.targetOpacity = initial;
            this.speed = 0.15f;
        }
        
        public FadeAnimation(float initial, float speed) {
            this.opacity = initial;
            this.targetOpacity = initial;
            this.speed = speed;
        }
        
        public void setTarget(float target) {
            this.targetOpacity = target;
        }
        
        public void update() {
            float diff = targetOpacity - opacity;
            if (Math.abs(diff) < 0.001f) {
                opacity = targetOpacity;
                return;
            }
            
            opacity += diff * speed;
        }
        
        public float getOpacity() {
            return opacity;
        }
        
        public void setImmediate(float value) {
            this.opacity = value;
            this.targetOpacity = value;
        }
    }
    
    /**
     * Slide animation for position
     */
    public static class SlideAnimation {
        private float position;
        private float targetPosition;
        private float velocity;
        private float damping = 0.85f;
        private float spring = 0.2f;
        
        public SlideAnimation(float initial) {
            this.position = initial;
            this.targetPosition = initial;
            this.velocity = 0;
        }
        
        public void setTarget(float target) {
            this.targetPosition = target;
        }
        
        public void update() {
            float force = (targetPosition - position) * spring;
            velocity += force;
            velocity *= damping;
            position += velocity;
            
            if (Math.abs(position - targetPosition) < 0.5f && Math.abs(velocity) < 0.5f) {
                position = targetPosition;
                velocity = 0;
            }
        }
        
        public float getPosition() {
            return position;
        }
        
        public void setImmediate(float value) {
            this.position = value;
            this.targetPosition = value;
            this.velocity = 0;
        }
    }
    
    /**
     * Easing functions for smooth animations
     */
    public static class Easing {
        // Linear
        public static float linear(float t) {
            return t;
        }
        
        // Quadratic
        public static float easeInQuad(float t) {
            return t * t;
        }
        
        public static float easeOutQuad(float t) {
            return t * (2 - t);
        }
        
        public static float easeInOutQuad(float t) {
            return t < 0.5f ? 2 * t * t : -1 + (4 - 2 * t) * t;
        }
        
        // Cubic
        public static float easeInCubic(float t) {
            return t * t * t;
        }
        
        public static float easeOutCubic(float t) {
            return (--t) * t * t + 1;
        }
        
        public static float easeInOutCubic(float t) {
            return t < 0.5f ? 4 * t * t * t : (t - 1) * (2 * t - 2) * (2 * t - 2) + 1;
        }
        
        // Exponential
        public static float easeInExpo(float t) {
            return t == 0 ? 0 : (float)Math.pow(2, 10 * (t - 1));
        }
        
        public static float easeOutExpo(float t) {
            return t == 1 ? 1 : 1 - (float)Math.pow(2, -10 * t);
        }
        
        // Elastic
        public static float easeOutElastic(float t) {
            if (t == 0 || t == 1) return t;
            
            float p = 0.3f;
            float s = p / 4;
            return (float)Math.pow(2, -10 * t) * (float)Math.sin((t - s) * (2 * Math.PI) / p) + 1;
        }
        
        // Bounce
        public static float easeOutBounce(float t) {
            if (t < (1 / 2.75f)) {
                return 7.5625f * t * t;
            } else if (t < (2 / 2.75f)) {
                t -= 1.5f / 2.75f;
                return 7.5625f * t * t + 0.75f;
            } else if (t < (2.5f / 2.75f)) {
                t -= 2.25f / 2.75f;
                return 7.5625f * t * t + 0.9375f;
            } else {
                t -= 2.625f / 2.75f;
                return 7.5625f * t * t + 0.984375f;
            }
        }
    }
    
    /**
     * Animation timer for managing multiple animations
     */
    public static class AnimationTimer {
        private long lastUpdate;
        private boolean running;
        
        public AnimationTimer() {
            this.lastUpdate = System.currentTimeMillis();
            this.running = true;
        }
        
        public void update() {
            if (!running) return;
            
            long currentTime = System.currentTimeMillis();
            float delta = (currentTime - lastUpdate) / 1000.0f;
            lastUpdate = currentTime;
            
            // Update logic would go here for animations that need delta time
        }
        
        public void start() {
            running = true;
            lastUpdate = System.currentTimeMillis();
        }
        
        public void stop() {
            running = false;
        }
        
        public boolean isRunning() {
            return running;
        }
    }
}