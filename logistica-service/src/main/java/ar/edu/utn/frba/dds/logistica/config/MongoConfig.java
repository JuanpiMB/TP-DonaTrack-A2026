package ar.edu.utn.frba.dds.logistica.config;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.gridfs.GridFSBucket;
import com.mongodb.client.gridfs.GridFSBuckets;
import dev.morphia.Datastore;
import dev.morphia.Morphia;
import dev.morphia.mapping.MapperOptions;
import org.bson.UuidRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MongoConfig {

	private static final String DOMINIO = "ar.edu.utn.frba.dds.logistica.domain";

	@Bean
	public MongoClient mongoClient(
			@Value("${logistica.mongodb.uri:mongodb://localhost:27017}") String uri
	) {
		return MongoClients.create(MongoClientSettings.builder()
				.applyConnectionString(new ConnectionString(uri))
				.uuidRepresentation(UuidRepresentation.STANDARD)
				.build());
	}


	@Bean
	public Datastore datastore(
			MongoClient mongoClient,
			@Value("${logistica.mongodb.database:logistica-db}") String database
	) {
		MapperOptions opciones = MapperOptions.builder().mapSubPackages(true).build();
		Datastore datastore = Morphia.createDatastore(mongoClient, database, opciones);
		datastore.getMapper().mapPackage(DOMINIO);
		datastore.ensureIndexes();
		return datastore;
	}

	@Bean
	public GridFSBucket fotosBucket(
			MongoClient mongoClient,
			@Value("${logistica.mongodb.database:logistica-db}") String database
	) {
		return GridFSBuckets.create(mongoClient.getDatabase(database), "fotos");
	}
}

