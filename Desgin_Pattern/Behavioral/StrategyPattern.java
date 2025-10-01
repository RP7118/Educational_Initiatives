package Behavioral;

import java.util.*;

// Strategy Interface
interface PricingStrategy {
    double calculatePrice(double basePrice, Map<String, Object> context);
    String getStrategyName();
}

// Concrete Strategies
class StandardPricingStrategy implements PricingStrategy {
    @Override
    public double calculatePrice(double basePrice, Map<String, Object> context) {
        return basePrice;
    }
    
    @Override
    public String getStrategyName() {
        return "Standard Pricing";
    }
}

class PeakHourPricingStrategy implements PricingStrategy {
    @Override
    public double calculatePrice(double basePrice, Map<String, Object> context) {
        double multiplier = 1.5; // 50% increase during peak hours
        return basePrice * multiplier;
    }
    
    @Override
    public String getStrategyName() {
        return "Peak Hour Pricing";
    }
}

class SurgePricingStrategy implements PricingStrategy {
    @Override
    public double calculatePrice(double basePrice, Map<String, Object> context) {
        int demandLevel = (int) context.getOrDefault("demandLevel", 1);
        double surgeMultiplier = 1.0 + (demandLevel * 0.3); // 30% per demand level
        return basePrice * surgeMultiplier;
    }
    
    @Override
    public String getStrategyName() {
        return "Surge Pricing";
    }
}

class LoyaltyDiscountStrategy implements PricingStrategy {
    @Override
    public double calculatePrice(double basePrice, Map<String, Object> context) {
        String userTier = (String) context.getOrDefault("userTier", "standard");
        double discount = switch (userTier.toLowerCase()) {
            case "premium" -> 0.15; // 15% discount
            case "gold" -> 0.25;    // 25% discount
            case "platinum" -> 0.35; // 35% discount
            default -> 0.0;
        };
        return basePrice * (1 - discount);
    }
    
    @Override
    public String getStrategyName() {
        return "Loyalty Discount Pricing";
    }
}

class WeatherPricingStrategy implements PricingStrategy {
    @Override
    public double calculatePrice(double basePrice, Map<String, Object> context) {
        String weatherCondition = (String) context.getOrDefault("weather", "clear");
        double multiplier = switch (weatherCondition.toLowerCase()) {
            case "rain" -> 1.4;
            case "snow" -> 1.8;
            case "storm" -> 2.0;
            default -> 1.0;
        };
        return basePrice * multiplier;
    }
    
    @Override
    public String getStrategyName() {
        return "Weather-Based Pricing";
    }
}

// Context Class
class PricingEngine {
    private PricingStrategy strategy;
    private Map<String, Object> context;
    
    public PricingEngine() {
        this.context = new HashMap<>();
        this.strategy = new StandardPricingStrategy(); // Default strategy
    }
    
    public void setStrategy(PricingStrategy strategy) {
        this.strategy = strategy;
    }
    
    public void addContext(String key, Object value) {
        this.context.put(key, value);
    }
    
    public void clearContext() {
        this.context.clear();
    }
    
    public double calculateFinalPrice(double basePrice) {
        double finalPrice = strategy.calculatePrice(basePrice, context);
        System.out.printf("Base price: $%.2f | Strategy: %s | Final price: $%.2f%n", 
                         basePrice, strategy.getStrategyName(), finalPrice);
        return finalPrice;
    }
    
    // Helper method to auto-select strategy based on context
    public void autoSelectStrategy() {
        // Check for loyalty tier first
        if (context.containsKey("userTier") && !"standard".equals(context.get("userTier"))) {
            setStrategy(new LoyaltyDiscountStrategy());
            return;
        }
        
        // Check for bad weather
        if (context.containsKey("weather")) {
            String weather = (String) context.get("weather");
            if (!"clear".equals(weather)) {
                setStrategy(new WeatherPricingStrategy());
                return;
            }
        }
        
        // Check for peak hours
        if (context.containsKey("isPeakHour") && (boolean) context.get("isPeakHour")) {
            setStrategy(new PeakHourPricingStrategy());
            return;
        }
        
        // Check for high demand
        if (context.containsKey("demandLevel") && (int) context.get("demandLevel") > 1) {
            setStrategy(new SurgePricingStrategy());
            return;
        }
        
        // Default strategy
        setStrategy(new StandardPricingStrategy());
    }
}

// Demo class
public class StrategyPattern {
    public static void main(String[] args) {
        System.out.println("Dynamic Pricing Engine Demo\n");
        
        PricingEngine engine = new PricingEngine();
        double basePrice = 20.0; // Base ride price
        
        // Scenario 1: Standard pricing
        System.out.println("=== SCENARIO 1: Standard Pricing ===");
        engine.setStrategy(new StandardPricingStrategy());
        engine.calculateFinalPrice(basePrice);
        
        // Scenario 2: Peak hour pricing
        System.out.println("\n=== SCENARIO 2: Peak Hour Pricing ===");
        engine.setStrategy(new PeakHourPricingStrategy());
        engine.calculateFinalPrice(basePrice);
        
        // Scenario 3: Surge pricing with high demand
        System.out.println("\n=== SCENARIO 3: Surge Pricing ===");
        engine.setStrategy(new SurgePricingStrategy());
        engine.addContext("demandLevel", 3); // High demand
        engine.calculateFinalPrice(basePrice);
        
        // Scenario 4: Loyalty discounts
        System.out.println("\n=== SCENARIO 4: Loyalty Discounts ===");
        engine.clearContext();
        engine.setStrategy(new LoyaltyDiscountStrategy());
        engine.addContext("userTier", "gold");
        engine.calculateFinalPrice(basePrice);
        
        // Scenario 5: Weather-based pricing
        System.out.println("\n=== SCENARIO 5: Weather-Based Pricing ===");
        engine.clearContext();
        engine.setStrategy(new WeatherPricingStrategy());
        engine.addContext("weather", "rain");
        engine.calculateFinalPrice(basePrice);
        
        // Scenario 6: Automatic strategy selection
        System.out.println("\n=== SCENARIO 6: Automatic Strategy Selection ===");
        engine.clearContext();
        
        // Test different conditions
        Map<String, Object>[] testConditions = new Map[] {
            Map.of("userTier", "platinum"),
            Map.of("weather", "snow", "isPeakHour", true),
            Map.of("demandLevel", 2, "isPeakHour", false),
            Map.of("isPeakHour", true),
            Map.of() // No special conditions
        };
        
        String[] scenarioNames = {
            "Platinum user in normal conditions",
            "Snowy weather during peak hour",
            "Moderate demand off-peak",
            "Peak hour without other factors",
            "No special conditions"
        };
        
        for (int i = 0; i < testConditions.length; i++) {
            System.out.println("\n--- " + scenarioNames[i] + " ---");
            engine.clearContext();
            testConditions[i].forEach(engine::addContext);
            engine.autoSelectStrategy();
            engine.calculateFinalPrice(basePrice);
        }
        
        // Scenario 7: Complex real-world scenario
        System.out.println("\n=== SCENARIO 7: Complex Real-World Scenario ===");
        engine.clearContext();
        engine.addContext("userTier", "premium");
        engine.addContext("weather", "rain");
        engine.addContext("isPeakHour", true);
        engine.addContext("demandLevel", 2);
        engine.addContext("specialEvent", "concert");
        
        System.out.println("Context: Premium user, rainy weather, peak hour, high demand, special event");
        engine.autoSelectStrategy(); // Should pick loyalty discount despite other factors
        engine.calculateFinalPrice(basePrice);
        
        System.out.println("\n Pricing Strategies Summary:");
        System.out.println("• Standard: Base price without modifications");
        System.out.println("• Peak Hour: 50% increase during busy hours");
        System.out.println("• Surge: 30% increase per demand level");
        System.out.println("• Loyalty: 15-35% discount based on user tier");
        System.out.println("• Weather: 40-100% increase for bad weather conditions");
    }
}