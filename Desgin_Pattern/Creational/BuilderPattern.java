package Creational;

class SpaceMission {
    private final String missionName;
    private final String spacecraftModule;
    private final int crewComplement;
    private final String scientificObjective;
    private final String trajectoryPlan;
    private final String landingStrategy;

    private SpaceMission(MissionBuilder builder) {
        this.missionName = builder.missionName;
        this.spacecraftModule = builder.spacecraftModule;
        this.crewComplement = builder.crewComplement;
        this.scientificObjective = builder.scientificObjective;
        this.trajectoryPlan = builder.trajectoryPlan;
        this.landingStrategy = builder.landingStrategy;
    }

    @Override
    public String toString() {
        return "--- Mission Profile: " + missionName + " ---\n" +
               "  Spacecraft: " + spacecraftModule + "\n" +
               "  Crew: " + (crewComplement > 0 ? crewComplement : "Unmanned") + "\n" +
               "  Objective: " + scientificObjective + "\n" +
               "  Trajectory: " + trajectoryPlan + "\n" +
               "  Landing: " + (landingStrategy != null ? landingStrategy : "N/A");
    }

    public static class MissionBuilder {
        // Required parameter
        private final String missionName;

        // Optional parameters with sensible default values
        private String spacecraftModule = "Default Probe";
        private int crewComplement = 0;
        private String scientificObjective = "General Exploration";
        private String trajectoryPlan = "Standard Earth Orbit";
        private String landingStrategy = null; // Null if not applicable

        public MissionBuilder(String missionName) {
            this.missionName = missionName;
        }

        public MissionBuilder withSpacecraftModule(String module) {
            this.spacecraftModule = module;
            return this;
        }

        public MissionBuilder withCrewComplement(int count) {
            this.crewComplement = count;
            return this;
        }

        public MissionBuilder withScientificObjective(String objective) {
            this.scientificObjective = objective;
            return this;
        }

        public MissionBuilder withTrajectoryPlan(String plan) {
            this.trajectoryPlan = plan;
            return this;
        }

        public MissionBuilder withLandingStrategy(String strategy) {
            this.landingStrategy = strategy;
            return this;
        }

        public SpaceMission build() {
            if (crewComplement > 0 && landingStrategy == null) {
                System.out.println("[VALIDATION WARNING] A crewed mission should have a landing strategy.");
            }
            return new SpaceMission(this);
        }
    }
}

public class BuilderPattern {

    public static void main(String[] args) {
        System.out.println("--- Building a simple, unmanned probe mission to Mars ---");
        // 1. Build a simple, unmanned probe mission using method chaining.
        SpaceMission marsRover = new SpaceMission.MissionBuilder("Valles Marineris Explorer")
            .withSpacecraftModule("Robotic Rover 'Curiosity II'")
            .withTrajectoryPlan("Hohmann Transfer to Mars")
            .withScientificObjective("Analyze geological formations")
            .withLandingStrategy("Skycrane maneuver")
            .build();
        
        System.out.println(marsRover);

        System.out.println("\n--- Building a complex, crewed mission to the Moon ---");
        // 2. Build a more complex, crewed mission.
        SpaceMission lunarOutpost = new SpaceMission.MissionBuilder("Artemis VI")
            .withSpacecraftModule("Orion Crew Capsule + 'Griffin' Lunar Lander")
            .withCrewComplement(4)
            .withTrajectoryPlan("Lunar Orbit Insertion")
            .withScientificObjective("Establish permanent lunar habitat")
            .withLandingStrategy("Powered descent near Shackleton Crater")
            .build();
            
        System.out.println(lunarOutpost);
    }
}
