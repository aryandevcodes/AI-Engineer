package com.aryandevcodes.embedding_1;

import java.util.Arrays;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.aryandevcodes.embedding_1.service.EmbeddingService;

@SpringBootApplication
public class EmbeddingApplication implements org.springframework.boot.CommandLineRunner {

	private final EmbeddingService embeddingService;

	public EmbeddingApplication(EmbeddingService embeddingService) {
		this.embeddingService = embeddingService;
	}

	public static void main(String[] args) {
		SpringApplication.run(EmbeddingApplication.class, args);

	}

	@Override
	public void run(String... args) throws Exception {
		float[] vector = embeddingService.generateEmbedding("I love developing using java");

		System.out.println("Dimension of the vector: " + vector.length);
		System.out.println(Arrays.toString(vector));
	}

}
