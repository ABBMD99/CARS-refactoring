package com.abbmd99.cars.server.support;

import org.testcontainers.mongodb.MongoDBContainer;

public final class MongoContainers {
    public static final String IMAGE = "mongo:7.0";

    private MongoContainers() {
    }

    public static MongoDBContainer mongo() {
        return new MongoDBContainer(IMAGE).withReplicaSet();
    }
}
