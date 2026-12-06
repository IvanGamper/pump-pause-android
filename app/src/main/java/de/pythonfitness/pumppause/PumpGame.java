package de.pythonfitness.pumppause;

final class PumpGame {
    static final int DAYS = 7;
    static final int GOAL = 10;

    private static final int DAILY_ACTIONS = 3;
    private static final int TRAINING_ENERGY_COST = 25;
    private static final int TRAINING_HUNGER_LIMIT = 75;

    private int day;
    private int energy;
    private int hunger;
    private int points;
    private int actionsUsed;
    private boolean finished;

    PumpGame() {
        this(1, 100, 20, 0, 0, false);
    }

    PumpGame(int day, int energy, int hunger, int points, int actionsUsed, boolean finished) {
        if (day < 1 || day > DAYS || energy < 0 || energy > 100 || hunger < 0 || hunger > 100
                || actionsUsed < 0 || actionsUsed > DAILY_ACTIONS
                || points < 0 || points > (day - 1) * DAILY_ACTIONS + actionsUsed
                || (finished && day != DAYS)) {
            throw new IllegalArgumentException("Ungültiger Spielstand.");
        }

        this.day = day;
        this.energy = energy;
        this.hunger = hunger;
        this.points = points;
        this.actionsUsed = actionsUsed;
        this.finished = finished;
    }

    int day() {
        return day;
    }

    int energy() {
        return energy;
    }

    int hunger() {
        return hunger;
    }

    int points() {
        return points;
    }

    int actionsUsed() {
        return actionsUsed;
    }

    int actionsLeft() {
        return DAILY_ACTIONS - actionsUsed;
    }

    boolean isFinished() {
        return finished;
    }

    boolean canTrain() {
        return !finished && actionsLeft() > 0 && energy >= TRAINING_ENERGY_COST
                && hunger <= TRAINING_HUNGER_LIMIT;
    }

    boolean canEat() {
        return !finished && actionsLeft() > 0 && hunger > 0;
    }

    String train() {
        if (!canTrain()) {
            return "Training ist gerade nicht möglich.";
        }

        energy -= TRAINING_ENERGY_COST;
        hunger += 20;
        points++;
        actionsUsed++;
        return "Training geschafft! Du bekommst einen Trainingspunkt.";
    }

    String eat() {
        if (!canEat()) {
            return "Essen ist gerade nicht möglich.";
        }

        hunger = Math.max(0, hunger - 40);
        actionsUsed++;
        return "Du hast gegessen. Dein Hunger sinkt.";
    }

    String sleep() {
        if (finished) {
            return "Die Woche ist beendet.";
        }

        if (day == DAYS) {
            finished = true;
            if (points >= GOAL) {
                return "Ziel erreicht! Du hast " + points + " Trainingspunkte gesammelt.";
            }
            int missing = GOAL - points;
            return missing == 1 ? "Woche vorbei. Dir fehlt ein Trainingspunkt."
                    : "Woche vorbei. Dir fehlen " + missing + " Trainingspunkte.";
        }

        day++;
        actionsUsed = 0;
        energy = Math.min(100, energy + 55);
        hunger = Math.min(100, hunger + 15);
        return "Guten Morgen! Du hast neue Energie und etwas mehr Hunger.";
    }
}
