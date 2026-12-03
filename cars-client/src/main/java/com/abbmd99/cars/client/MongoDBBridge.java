package com.abbmd99.cars.client;

import com.abbmd99.cars.common.enums.HospitalName;
import com.abbmd99.cars.common.model.Accident;
import com.abbmd99.cars.common.persistence.AccidentDocumentMapper;
import com.abbmd99.cars.common.persistence.MongoSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.bson.types.ObjectId;

import static com.mongodb.client.model.Filters.eq;

/**
 * MongoDB Bridge for CARS Client using modern MongoDB Driver 4.x.
 */
public class MongoDBBridge {

   private MongoClient mongoClient;
   private MongoDatabase database;
   private MongoCollection<Document> accidents;

   public MongoDBBridge() {
      this(resolveUri());
   }

   public MongoDBBridge(String uri) {
      try {
         this.mongoClient = MongoClients.create(uri);
         this.database = mongoClient.getDatabase("CARS");
         this.accidents = database.getCollection("Accidents");
      } catch (Exception ex) {
         System.err.println("Failed to connect to MongoDB: " + ex.getMessage());
      }
   }

   private static String resolveUri() {
      return MongoSettings.resolveUri(System.getenv());
   }

   public void submitAccident(Accident accident) {
      if (accidents == null) {
         System.err.println("Database collection not available.");
         return;
      }
      Document doc = AccidentDocumentMapper.toDocument(accident);
      accidents.insertOne(doc);
      if (doc.getObjectId("_id") != null) {
         accident.setId(doc.getObjectId("_id").toHexString());
      }
   }

   /**
    * Backward-compatibility method name.
    */
   public void sendShit(Document accidentDoc) {
      if (accidents != null && accidentDoc != null) {
         accidents.insertOne(accidentDoc);
      }
   }

   public HospitalName getNewInfo(Document dbObject) {
      if (accidents == null || dbObject == null) {
         return null;
      }
      ObjectId id = null;
      Object idObj = dbObject.get("_id");
      if (idObj instanceof ObjectId) {
         id = (ObjectId) idObj;
      } else if (idObj != null) {
         try {
            id = new ObjectId(idObj.toString());
         } catch (Exception ignored) {}
      }

      if (id == null) {
         return null;
      }

      Document found = accidents.find(eq("_id", id)).first();
      if (found != null) {
         String hospName = found.getString("hospitalName");
         if (hospName != null) {
            try {
               return HospitalName.valueOf(hospName);
            } catch (IllegalArgumentException ignored) {}
         }
      }
      return null;
   }

   public void close() {
      if (mongoClient != null) {
         mongoClient.close();
      }
   }
}
