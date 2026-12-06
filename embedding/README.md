# Spring AI Text Embedding

A Spring Boot command-line application that generates a text embedding with Google Gemini through Spring AI. On startup, it embeds a sample sentence and prints the vector's dimension and values.

## Requirements

- Java 25
- A Google Gemini API key for embeddings
- A Groq API key (the current configuration also defines the OpenAI-compatible Groq chat model)

## Configure API keys

The application reads API keys from environment variables. Set both before starting it:

Linux/macOS:

```bash
export GEMINI_EMBEDDING_API_KEY="your-gemini-api-key"
export GROQ_AI="your-groq-api-key"
```

PowerShell:

```powershell
$env:GEMINI_EMBEDDING_API_KEY = "your-gemini-api-key"
$env:GROQ_AI = "your-groq-api-key"
```

Never commit API keys to the repository.

## Run

From this directory:

```bash
./mvnw spring-boot:run
```

The application currently embeds the sample text `I love developing using java` at startup and prints the resulting vector. It does not expose an HTTP endpoint.

## Tests

```bash
./mvnw test
```

The Spring application-context test also runs the startup embedding, so it requires a valid Gemini API key and network access.
