# Prompt Engineering with Spring AI

A small Spring Boot REST application that sends a prompt to Groq through Spring AI's OpenAI-compatible chat model integration.

## What was implemented

- Added a Spring Boot REST API backed by Spring AI's `ChatClient`.
- Configured Groq's OpenAI-compatible endpoint, chat model, and temperature.
- Added a default Java-focused system prompt for clear, practical answers.
- Added a direct question endpoint at `GET /ask`.
- Added dynamic prompt-template support at `GET /generate-questions`.
- Added variable substitution for technology, experience level, and question count.
- Added structured feedback analysis at `GET /analyze-feedback`.
- Added a `FeedbackAnalysis` Java record for sentiment, category, and explanation.
- Added an editable Excalidraw diagram for the request and response flow.

## Structured output with Java records

Now let's do something more interesting.

Suppose we want an AI-powered feedback classifier.

The model should return:

- Sentiment.
- Category.
- Explanation.

```java
public record FeedbackAnalysis(
        String sentiment,
        String category,
        String explanation
) {}


```

## Output

```java
FeedbackAnalysis[sentiment=negative,
                category=NEGATIVE,
                explanation=The feedback indicates a very bad experience.]
```

## Analyze feedback

The endpoint accepts a feedback string and asks the model to return structured sentiment, category, and explanation values:

```bash
curl --get "http://localhost:8080/analyze-feedback" \
  --data-urlencode "feedback=The application is slow and crashes frequently"
```

## Request flow

```mermaid
flowchart LR
    Client["HTTP client<br/>GET /ask or /generate-questions"]
    Controller["PromptResponse<br/>REST controller"]
    Service["AiService<br/>ask or generateQuestions"]
    ChatClient["ChatClient<br/>dynamic prompt + default system instructions"]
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

## Generate interview questions

The endpoint accepts a technology, candidate experience level, and question count:

```bash
curl --get "http://localhost:8080/generate-questions" \
  --data-urlencode "technology=Java" \
  --data-urlencode "experienceLevel=mid-level" \
  --data-urlencode "count=5"
```

## Tests

```bash
./mvnw test
```
