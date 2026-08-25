package ar.edu.utn.frba.dds.logistica.config;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import dev.morphia.Datastore;
import dev.morphia.Morphia;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MongoConfig {
	@Bean
	public Datastore datastore() {
		MongoClient mongoClient = MongoClients.create("mongodb://localhost:27017");
		Datastore datastore = Morphia.createDatastore(mongoClient, "logistica-db");
		datastore.getMapper().mapPackage("ar.edu.utn.frba.dds.logistica.domain");
		datastore.ensureIndexes();
		return datastore;
	}
}

