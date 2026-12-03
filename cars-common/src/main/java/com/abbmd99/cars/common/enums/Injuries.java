package com.abbmd99.cars.common.enums;

/**
 * Body injury types. The enum name is what is stored in the database;
 * the label is a human-readable identifier of the body part.
 */
public enum Injuries {
    HEAD("head"),
    CHEST("chest"),
    LEFT_ARM("left_arm"),
    RIGHT_ARM("right_arm"),
    RIGHT_LEG("right_leg"),
    TORSO("torso"),
    LEFT_LEG("left_leg");

    private final String injury;

    Injuries(String injury) {
        this.injury = injury;
    }

    public String getInjury() {
        return injury;
    }
}
