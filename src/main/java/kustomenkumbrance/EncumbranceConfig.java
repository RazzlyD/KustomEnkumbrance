
package kustomenkumbrance;

import java.util.HashMap;
import java.util.Map;

public class EncumbranceConfig {

    public boolean enabled = true;

    public double maxSpeedReduction = 1.0;

    public double speedLossThreshold = 0.0;

    public Map<String, Double> items = new HashMap<>();
    public Map<String, Double> tags = new HashMap<>();

    public Settings settings = new Settings();

    public static class Settings {

        public boolean showTooltip = true;
        public boolean showIndicator = true;
        
        public String indicatorPosition = "hotbar_right";

        public int indicatorOffsetX = 0;
        public int indicatorOffsetY = 0;
    }
}
