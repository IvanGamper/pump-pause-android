package de.pythonfitness.pumppause;

final class TrainingBuddy {
    private static final long TICK_MILLIS = 30 * 60 * 1000L;
    private static final int MAX_STAT = 100;
    private static final int PLAY_ENERGY_COST = 10;
    private static final int TRAINING_ENERGY_COST = 20;
    private static final int TRAINING_HUNGER_LIMIT = 75;

    private int hunger;
    private int energy;
    private int mood;
    private int trainingPoints;
    private long updatedAtMillis;

    TrainingBuddy(long nowMillis) {
        this(20, 85, 75, 0, nowMillis);
    }

    TrainingBuddy(int hunger, int energy, int mood, int trainingPoints, long updatedAtMillis) {
        this.hunger = clampStat(hunger);
        this.energy = clampStat(energy);
        this.mood = clampStat(mood);
        this.trainingPoints = Math.max(0, trainingPoints);
        this.updatedAtMillis = Math.max(0, updatedAtMillis);
    }

    int hunger() {
        return hunger;
    }

    int energy() {
        return energy;
    }

    int mood() {
        return mood;
    }

    int trainingPoints() {
        return trainingPoints;
    }

    long updatedAtMillis() {
        return updatedAtMillis;
    }

    boolean update(long nowMillis) {
        long currentMillis = Math.max(0, nowMillis);
        if (currentMillis < updatedAtMillis) {
            // If the phone's clock moves back, resume counting from its new time.
            updatedAtMillis = currentMillis;
            return true;
        }

        long elapsedMillis = currentMillis - updatedAtMillis;
        long ticks = elapsedMillis / TICK_MILLIS;
        if (ticks == 0) {
            return false;
        }

        hunger = clampStat(hunger + 8 * ticks);
        energy = clampStat(energy - 6 * ticks);
        mood = clampStat(mood - 5 * ticks);
        // Keep the remaining part of an interval for the next update.
        updatedAtMillis = currentMillis - elapsedMillis % TICK_MILLIS;
        return true;
    }

    boolean canFeed() {
        return hunger > 0;
    }

    boolean canPlay() {
        return energy >= PLAY_ENERGY_COST && mood < MAX_STAT;
    }

    boolean canTrain() {
        return energy >= TRAINING_ENERGY_COST && hunger <= TRAINING_HUNGER_LIMIT;
    }

    boolean canRest() {
        return energy < MAX_STAT;
    }

    boolean feed() {
        if (!canFeed()) {
            return false;
        }
        hunger = clampStat(hunger - 25);
        return true;
    }

    boolean play() {
        if (!canPlay()) {
            return false;
        }
        energy -= PLAY_ENERGY_COST;
        mood = clampStat(mood + 25);
        return true;
    }

    boolean train() {
        if (!canTrain()) {
            return false;
        }
        energy -= TRAINING_ENERGY_COST;
        hunger = clampStat(hunger + 15);
        mood = clampStat(mood + 5);
        if (trainingPoints < Integer.MAX_VALUE) {
            trainingPoints++;
        }
        return true;
    }

    boolean rest() {
        if (!canRest()) {
            return false;
        }
        energy = clampStat(energy + 35);
        return true;
    }

    private static int clampStat(long value) {
        return (int) Math.max(0, Math.min(MAX_STAT, value));
    }
}
