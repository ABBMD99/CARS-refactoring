package com.abbmd99.cars.client.ui;

import com.abbmd99.cars.client.util.Body;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertTrue;

class BodyPartImagesTest {

    private static Set<String> imageFiles;

    @BeforeAll
    static void listImageFiles() throws URISyntaxException, IOException {
        Path folder = Path.of(BodyPartImages.class.getResource("/img").toURI());
        try (Stream<Path> files = Files.list(folder)) {
            imageFiles = files.map(file -> "/img/" + file.getFileName()).collect(Collectors.toSet());
        }
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(Body.class)
    void bothImagesOfEveryBodyPartExistWithTheExactFileName(Body part) {
        String regular = BodyPartImages.path(part, false);
        String selected = BodyPartImages.path(part, true);

        assertTrue(imageFiles.contains(regular), "no file named exactly " + regular);
        assertTrue(imageFiles.contains(selected), "no file named exactly " + selected);
    }
}
