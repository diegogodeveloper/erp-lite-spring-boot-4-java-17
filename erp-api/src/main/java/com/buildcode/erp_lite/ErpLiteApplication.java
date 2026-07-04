package com.buildcode.erp_lite;

import com.buildcode.erp_lite.persistence.mongo.repositories.CatalogRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class ErpLiteApplication {

	public static void main(String[] args) {
		SpringApplication.run(ErpLiteApplication.class, args);
	}

}
