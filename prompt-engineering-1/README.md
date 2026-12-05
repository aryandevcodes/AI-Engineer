# Prompt Engineering with Spring AI

A small Spring Boot REST application that sends a prompt to Groq through Spring AI's OpenAI-compatible chat model integration.

## Request flow

```mermaid
flowchart LR
    Client["HTTP client<br/>GET /ask?query=..."]
    Controller["PromptResponse<br/>REST controller"]
    Service["AiService.ask(query)"]
    ChatClient["ChatClient<br/>user prompt + default system instructions"]
    Groq["Groq chat completion API<br/>openai/gpt-oss-20b"]
    AiConfig["AiConfig<br/>builds the ChatClient bean"]
    AppConfig["application.yaml<br/>endpoint, model, temperature, API key"]

    Client --> Controller --> Service --> ChatClient --> Groq
    AiConfig -. configures .-> ChatClient
    AppConfig -. configures .-> Groq
    Groq -. generated text .-> ChatClient
    ChatClient -. content string .-> Service
    Service -. response body .-> Controller
    Controller -. HTTP response .-> Client
```

The [editable Excalidraw flow diagram](<./Spring ai request and response flow.excalidraw>) is also available in the repository.

## Requirements

- Java 25
- A Groq API key

## Configure the API key

The application reads the key from the `GROQ_AI` environment variable. Set it in your shell before starting the application; do not commit the key to the repository.

Linux/macOS:

```bash
export GROQ_AI="your-groq-api-key"
```

PowerShell:

```powershell
$env:GROQ_AI = "your-groq-api-key"
```

The model, OpenAI-compatible Groq base URL, and temperature are configured in `src/main/resources/application.yaml`.

## Run

From the project root:

```bash
./mvnw spring-boot:run
```

## Ask a question

The endpoint accepts a `query` parameter and returns the model response as text:

```bash
curl --get "http://localhost:8080/ask" \
  --data-urlencode "query=Explain dependency injection in Java"
```

## Tests

```bash
./mvnw test
```

The application-context test initializes the chat model, so set `GROQ_AI` before running the tests.
