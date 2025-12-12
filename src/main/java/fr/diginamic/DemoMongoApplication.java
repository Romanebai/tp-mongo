package fr.diginamic;

import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoCollection;
import com.sun.tools.javac.Main;
import org.bson.Document;
import org.bson.types.ObjectId;

import javax.print.Doc;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import java.util.Properties;

public class DemoMongoApplication {

    public static void main(String[] args) throws IOException {
        Properties props = new Properties();
        InputStream input = Main.class
                .getClassLoader()
                .getResourceAsStream("application.properties");
        props.load(input);

        String host = props.getProperty("mongodb.host");
        String dbName = props.getProperty("mongodb.database");
        String collName = props.getProperty("mongodb.collection");


        String uri = "mongodb://" + host + "/";
        MongoManager mongoManager = new MongoManager(uri, dbName, collName);

        //INSERER DE NOUVEAUX FRUITS ET LEGUMES
        List<Document> docs = List.of(
                new Document("name","Fraise")
                        .append("category", "Fruit")
                        .append("color", "Red")
                        .append("price", 2.50)
                        .append("quantity", 30),
                new Document("name","Concombre")
                        .append("category", "Vegetable")
                        .append("color", "Green")
                        .append("price", 0.90)
                        .append("quantity", 30),
                new Document("name","Radis")
                        .append("category", "Vegetable")
                        .append("color", "Pink")
                        .append("price", 0.70)
                        .append("quantity", 35)
                );
        Map<String, Object> createdMany = mongoManager.createManyDocuments(docs);


         //METTRE A JOUR LE PRIX ET LA QUANTITE D'UN PRODUIT SPECIFIQUE
        Map<String, Object> newPrice = mongoManager.updateOneDocument(
                new Document("name", "Radis"),
                new Document("$set", new Document("price", 10.1)
                        .append("quantity",3))
        );

        //AJOUTEZ UNE NOUVELLE PROPRIETE A UN PRODUIT EXISTANT
        Map<String, Object> newProp = mongoManager.updateOneDocument(
                new Document("name", "Radis"),
                new Document("$set", new Document("gout", "DELICIEUX"))
        );

        //SUPPRIMEZ UNE PROPRIETE D'UN PRODUIT EXISTANT
         Map<String, Object> delProp = mongoManager.updateOneDocument(
                new Document("name", "Radis"),
                new Document("$unset", new Document("gout", "DELICIEUX"))
        );

         //Ajoutez un élément à un tableau. Exemple : 'alternative_colors' égal à 'Green'.
        Map<String, Object> addArr = mongoManager.updateOneDocument(
                new Document("name", "Radis"),
                new Document("$push", new Document("alternative_colors", "Purple"))
        );

        //Ajoutez plusieurs éléments à un tableau.
        List<String>colors = List.of("Purple","Blue","Green","Grey");
        Map<String, Object> updatedMany = mongoManager.updateManyDocuments(
                new Document("name", "Radis"),
                new Document("$push", new Document("alternative_colors",
                        new Document("$each",colors)))
                );

        //Supprimez un élément d'un tableau
        Map<String, Object> delArr = mongoManager.updateOneDocument(
                new Document("name", "Radis"),
                new Document("$pull", new Document("alternative_colors","Blue"))
                );

        //Suprimez le dernier élément d'un tableau
        Map<String, Object> delLast = mongoManager.updateOneDocument(
                new Document("name", "Radis"),
                new Document("$pop", new Document("alternative_colors",1))
                );

        //Supprimez un fruit spécifique grâce à son _id de la collection `products`.
        Map<String, Object> deleteOne = mongoManager.deleteOneDocument(
                new Document("_id", new ObjectId("693c005e4d1c0edb9391615e"))
        );

        //Supprimer tous les fruits et légumes qui sont Green.
        Map<String, Object> deleteMany = mongoManager.deleteManyDocuments(
                new Document("color","Green")
        );


        //Recherchez tous les produits de couleur rouge.
        List<Document> colored = mongoManager.readManyDocuments(
                new Document("color", "Red")
        );

        System.out.println("RED: " + colored);

        //Recherchez tous les produits dont le prix est inférieur à 2.00.
        List<Document> priceLow = mongoManager.readManyDocuments(
                new Document("price", new Document("$lte",2))
        );

        System.out.println("LES MOINS DE 2 EUROS: " + priceLow);


        //Recherchez le fruit qui à la plus grande quantité.
        MongoCollection<Document> maCollec = mongoManager.getCollection();
        Document trouve = maCollec.find().sort(new Document("quantity", -1)).first();
        System.out.println(trouve);

        mongoManager.closeConnection();
    }

}