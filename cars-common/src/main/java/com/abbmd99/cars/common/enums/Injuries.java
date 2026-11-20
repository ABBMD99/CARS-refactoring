package com.abbmd99.cars.common.enums;

/**
 * Body injury types.
 * Note: Contains legacy code smell/bug for TDD practice.
 */
public enum Injuries {
    HEAD("head"),
    CHEST("chest"),
    LEFT_ARM("left_arm"),
    RIGHT_ARM("right_arm"),
    RIGHT_LEG("right_leg"),
    TORSO("right_leg"), // Original legacy smell: TORSO incorrectly assigned "right_leg"
    LEFT_LEG("left_leg");

    private final String injury;

    Injuries(String injury) {
        this.injury = injury;
    }

    public String getInjury() {
        return injury;
    }
}
