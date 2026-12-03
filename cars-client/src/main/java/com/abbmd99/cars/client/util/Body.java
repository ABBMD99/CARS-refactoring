package com.abbmd99.cars.client.util;

import com.abbmd99.cars.common.enums.Injuries;

public enum Body {

    HEAD(Injuries.HEAD),
    CHEST(Injuries.CHEST),
    RIGHTARM(Injuries.RIGHT_ARM),
    LEFTARM(Injuries.LEFT_ARM),
    WAIST(Injuries.TORSO),
    RIGHTLEG(Injuries.RIGHT_LEG),
    LEFTLEG(Injuries.LEFT_LEG);

    private final Injuries injury;

    Body(Injuries injury) {
        this.injury = injury;
    }

    public Injuries injury() {
        return injury;
    }
}
