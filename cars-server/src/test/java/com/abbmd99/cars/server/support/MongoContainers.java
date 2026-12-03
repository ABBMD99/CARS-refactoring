package com.abbmd99.cars.server.support;

import org.testcontainers.mongodb.MongoDBContainer;

/** The MongoDB container used by all integration tests of this module. */
public final class MongoContainers {

    /** Same major version as docker-compose.yml. A replica set is required for transactions. */
    public static final String IMAGE = "mongo:7.0";

    private MongoContainers() {
    }

    public static MongoDBContainer mongo() {
        return new MongoDBContainer(IMAGE).withReplicaSet();
    }
}
