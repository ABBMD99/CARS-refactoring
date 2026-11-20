package com.abbmd99.cars.hospital;

import com.abbmd99.cars.common.enums.HospitalName;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

import static com.mongodb.client.model.Filters.eq;

/**
 * MongoDB Bridge for Hospital Client using modern MongoDB Driver 4.x.
 * Note: The dead Java 17 blocker import 'com.sun.corba.se.spi.ior.ObjectId' was removed.
 */
public class MongoDBBridge {

   private MongoClient mongoClient;
   private MongoDatabase database;
   private MongoCollection<Document> hospitalsCollection;

   public MongoDBBridge() {
      this(resolveUri());
   }

   public MongoDBBridge(String uri) {
      try {
         this.mongoClient = MongoClients.create(uri);
         this.database = mongoClient.getDatabase("CARS");
         this.hospitalsCollection = database.getCollection("Hospitals");
      } catch (Exception ex) {
         System.err.println("Failed to connect to MongoDB: " + ex.getMessage());
      }
   }

   private static String resolveUri() {
      String env = System.getenv("CARS_MONGODB_URI");
      if (env != null && !env.trim().isEmpty()) {
         return env;
      }
      return "mongodb://localhost:27017";
   }

   public Document get(HospitalName name) {
      if (hospitalsCollection == null || name == null) {
         return null;
      }
      return hospitalsCollection.find(eq("hospitalName", name.toString())).first();
   }

   public void close() {
      if (mongoClient != null) {
         mongoClient.close();
      }
   }
}
