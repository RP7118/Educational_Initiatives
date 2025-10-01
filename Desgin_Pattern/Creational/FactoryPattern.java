package Creational;

import java.util.*;

// Product Interface
interface GameLevel {
    String getName();
    void generateTerrain();
    void populateEnemies();
    void placeCollectibles();
    void generateLayout();
    void displayLevel();
}

// Concrete Products
class JungleLevel implements GameLevel {
    private String name;
    private List<String> terrain = new ArrayList<>();
    private List<String> enemies = new ArrayList<>();
    private List<String> collectibles = new ArrayList<>();
    private String layout;

    public JungleLevel(String name) { this.name = name; }
    @Override public String getName() { return name; }

    @Override
    public void generateTerrain() {
        terrain.addAll(Arrays.asList("Dense canopy", "Thick undergrowth", "Ancient ruins", "River crossings"));
    }
    @Override
    public void populateEnemies() {
        enemies.addAll(Arrays.asList("Poison dart frogs", "Jaguars", "Giant spiders", "Tribal warriors"));
    }
    @Override
    public void placeCollectibles() {
        collectibles.addAll(Arrays.asList("Golden idols", "Ancient artifacts", "Medicinal herbs"));
    }
    @Override
    public void generateLayout() {
        String[] layouts = { "Linear river path", "Circular ruins", "Maze-like jungle" };
        this.layout = layouts[new Random().nextInt(layouts.length)];
    }
    @Override
    public void displayLevel() {
        System.out.println(name + " - Jungle Level");
        System.out.println("   Terrain Features: " + String.join(", ", terrain));
        System.out.println("   Enemies: " + String.join(", ", enemies));
        System.out.println("   Collectibles: " + String.join(", ", collectibles));
        System.out.println("   Layout: " + layout);
    }
}

class DesertLevel implements GameLevel {
    private String name;
    private List<String> terrain = new ArrayList<>();
    private List<String> enemies = new ArrayList<>();
    private List<String> collectibles = new ArrayList<>();
    private String layout;

    public DesertLevel(String name) { this.name = name; }
    @Override public String getName() { return name; }

    @Override
    public void generateTerrain() {
        terrain.addAll(Arrays.asList("Shifting sand dunes", "Oasis locations", "Ancient pyramids"));
    }
    @Override
    public void populateEnemies() {
        enemies.addAll(Arrays.asList("Giant scorpions", "Sand worms", "Desert bandits"));
    }
    @Override
    public void placeCollectibles() {
        collectibles.addAll(Arrays.asList("Buried treasure", "Ancient scrolls", "Magic scarabs"));
    }
    @Override
    public void generateLayout() {
        String[] layouts = { "Open desert expanse", "Pyramid complex", "Canyon network" };
        this.layout = layouts[new Random().nextInt(layouts.length)];
    }
    @Override
    public void displayLevel() {
        System.out.println(name + " - Desert Level");
        System.out.println("   Terrain Features: " + String.join(", ", terrain));
        System.out.println("   Enemies: " + String.join(", ", enemies));
        System.out.println("   Collectibles: " + String.join(", ", collectibles));
        System.out.println("   Layout: " + layout);
    }
}

class IceCaveLevel implements GameLevel {
    private String name;
    private List<String> terrain = new ArrayList<>();
    private List<String> enemies = new ArrayList<>();
    private List<String> collectibles = new ArrayList<>();
    private String layout;

    public IceCaveLevel(String name) { this.name = name; }
    @Override public String getName() { return name; }

    @Override
    public void generateTerrain() {
        terrain.addAll(Arrays.asList("Frozen lakes", "Ice bridges", "Crystal formations"));
    }
    @Override
    public void populateEnemies() {
        enemies.addAll(Arrays.asList("Ice golems", "Frost wolves", "Yeti guardians"));
    }
    @Override
    public void placeCollectibles() {
        collectibles.addAll(Arrays.asList("Ice crystals", "Frozen artifacts", "Warmth charms"));
    }
    @Override
    public void generateLayout() {
        String[] layouts = { "Branching cave system", "Vertical ice shafts", "Circular glacier" };
        this.layout = layouts[new Random().nextInt(layouts.length)];
    }
    @Override
    public void displayLevel() {
        System.out.println(name + " - Ice Cave Level");
        System.out.println("   Terrain Features: " + String.join(", ", terrain));
        System.out.println("   Enemies: " + String.join(", ", enemies));
        System.out.println("   Collectibles: " + String.join(", ", collectibles));
        System.out.println("   Layout: " + layout);
    }
}

// Creator Abstract Class
abstract class LevelFactory {
    // Factory Method
    public abstract GameLevel createLevel(String name);

    // Template method for the level generation process
    public GameLevel generateCompleteLevel(String name) {
        GameLevel level = createLevel(name);
        level.generateTerrain();
        level.populateEnemies();
        level.placeCollectibles();
        level.generateLayout();
        return level;
    }
}

// Concrete Creators
class JungleLevelFactory extends LevelFactory {
    @Override
    public GameLevel createLevel(String name) {
        return new JungleLevel(name);
    }
}

class DesertLevelFactory extends LevelFactory {
    @Override
    public GameLevel createLevel(String name) {
        return new DesertLevel(name);
    }
}

class IceCaveFactory extends LevelFactory {
    @Override
    public GameLevel createLevel(String name) {
        return new IceCaveLevel(name);
    }
}

// Client Code - Game Level Generator
public class FactoryPattern {
    public static void main(String[] args) {
        System.out.println("🎮 Procedural Game Level Generator\n");

        // Create different level factories
        LevelFactory jungleFactory = new JungleLevelFactory();
        LevelFactory desertFactory = new DesertLevelFactory();
        LevelFactory iceCaveFactory = new IceCaveFactory();

        // Generate and display levels using the factories
        System.out.println("--- Generating Levels ---");
        GameLevel jungle1 = jungleFactory.generateCompleteLevel("Temple of the Ancients");
        jungle1.displayLevel();

        GameLevel desert1 = desertFactory.generateCompleteLevel("Pyramid of Shadows");
        desert1.displayLevel();

        GameLevel ice1 = iceCaveFactory.generateCompleteLevel("Frozen Abyss");
        ice1.displayLevel();
    }
}