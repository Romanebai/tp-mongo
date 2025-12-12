//Creation du schéma de validation
db.createCollection("products", {
    validator: {
    $jsonSchema: {
        bsonType: "object",
        required: ["name", "category","color","price","quantity"],
        properties: {
            name: {
                bsonType: "string",
                description: "Le nom est obligatoire et doit être une chaîne de caractères."
            },
            category: {
                bsonType: "string",
                description: "La category est obligatoire et doit être une chaîne de caractères."
            },
            color: {
                 bsonType: "string",
                 description: "La category est obligatoire et doit être une chaîne de caractères."
            },
            price: {
                bsonType: "double",
                description: "Le prix est obligatoire et doit être un double."
            },
            quantity: {
                bsonType: "int",
                description: "La quantité est obligatoire et doit être un int."
            }
        }
       }
    }
})

//Creation de la clé unique sur le name
db.products.createIndex({name:1},{unique:true})