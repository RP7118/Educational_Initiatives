package Behavioral;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

/**
 * The Memento: Stores the internal state of the DigSite object.
 * This class has no printing statements and remains unchanged.
 */
class DigSiteMemento {
    private final int excavationLevel;
    private final List<String> artifactsFound;

    public DigSiteMemento(int level, List<String> artifacts) {
        this.excavationLevel = level;
        this.artifactsFound = new ArrayList<>(artifacts);
    }

    public int getExcavationLevel() { return excavationLevel; }
    public List<String> getArtifactsFound() { return artifactsFound; }
}

class DigSite {
    private int currentLevel;
    private List<String> artifacts;

    public DigSite() {
        this.currentLevel = 0;
        this.artifacts = new ArrayList<>();
    }

    public void excavateDeeper(String newArtifact) {
        this.currentLevel++;
        this.artifacts.add(newArtifact);
        System.out.println("[ACTION]  Excavated to Level " + currentLevel + ". Found: '" + newArtifact + "'.");
    }

    public DigSiteMemento saveState() {
        System.out.println("[SAVE]    Preserving findings at Level " + currentLevel + " in the excavation log.");
        return new DigSiteMemento(currentLevel, artifacts);
    }

    public void restoreState(DigSiteMemento memento) {
        this.currentLevel = memento.getExcavationLevel();
        this.artifacts = new ArrayList<>(memento.getArtifactsFound());
        System.out.println("[RESTORE] Successfully reverted to the state of Level " + currentLevel + ".");
    }

    public void displayCurrentState() {
        System.out.println("~~~~~~~~~~~~~~ FIELD REPORT ~~~~~~~~~~~~~~");
        System.out.println("  Excavation Depth: Level " + currentLevel);
        System.out.println("  Artifacts Logged:");
        if (artifacts.isEmpty()) {
            System.out.println("    - None found yet.");
        } else {
            for (String artifact : artifacts) {
                System.out.println("    -> " + artifact);
            }
        }
        System.out.println("~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~\n");
    }
}

class ExcavationLog {
    private final Stack<DigSiteMemento> history = new Stack<>();

    public void save(DigSiteMemento memento) {
        history.push(memento);
    }

    public DigSiteMemento restorePreviousLayer() {
        if (!history.isEmpty()) {
            return history.pop();
        }
        return null;
    }
}


public class MementoPattern {

    public static void main(String[] args) {
        System.out.println("ARCHAEOLOGICAL DIG SITE INITIALIZED \n");

        // The Caretaker, which will keep a log of our progress.
        ExcavationLog log = new ExcavationLog();
        
        // The Originator, representing the actual dig site.
        DigSite site = new DigSite();

        // Layer 1: We dig and find something.
        site.excavateDeeper("Roman Pottery Shard");
        site.displayCurrentState();
        log.save(site.saveState()); // Preserve this layer

        // Layer 2: We dig deeper.
        site.excavateDeeper("Bronze Age Arrowhead");
        site.displayCurrentState();
        log.save(site.saveState()); // Preserve this layer

        // Layer 3: We dig even deeper.
        site.excavateDeeper("Neolithic Flint Tool");
        site.displayCurrentState();

        // The team decides to re-examine the previous layer (Layer 2).
        System.out.println("\n[LOG]     Team needs to re-examine the previous layer. Restoring...");
        site.restoreState(log.restorePreviousLayer());
        site.displayCurrentState();
        
        // Let's go back one more layer to the very first one (Layer 1).
        System.out.println("\n[LOG]     Returning to the first significant layer to verify findings...");
        site.restoreState(log.restorePreviousLayer());
        site.displayCurrentState();
    }
}

