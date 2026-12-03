package com.abbmd99.cars.client.ui;

import com.abbmd99.cars.client.util.Body;

import java.net.URL;
import java.util.EnumMap;
import java.util.Map;

public final class BodyPartImages {

    private record Pair(String regular, String selected) {
    }

    private static final Map<Body, Pair> PATHS = new EnumMap<>(Map.of(
            Body.HEAD, new Pair("/img/HeadRegular.png", "/img/HeadRed.png"),
            Body.CHEST, new Pair("/img/ChestRegular.png", "/img/ChestRed.png"),
            Body.WAIST, new Pair("/img/AbdomenRegular.png", "/img/AbdomenRed.png"),
            Body.LEFTARM, new Pair("/img/LeftArmRegular.png", "/img/LeftArmRed.png"),
            Body.RIGHTARM, new Pair("/img/ArmRegular.png", "/img/RightArmRed.png"),
            Body.RIGHTLEG, new Pair("/img/RightLegRegular.png", "/img/RightLegRed.png"),
            Body.LEFTLEG, new Pair("/img/LeftLegRegular.png", "/img/LeftLegRed.png")));

    private BodyPartImages() {
    }

    public static String path(Body part, boolean selected) {
        Pair pair = PATHS.get(part);
        return selected ? pair.selected() : pair.regular();
    }

    public static URL url(Body part, boolean selected) {
        return BodyPartImages.class.getResource(path(part, selected));
    }
}
