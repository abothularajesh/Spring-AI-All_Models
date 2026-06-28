# Spring AI — All Models Reference

Spring AI is a framework in the Spring ecosystem that provides abstractions and integrations for AI/ML models. It follows the familiar Spring programming model (dependency injection, auto-configuration, properties-based config) and allows you to switch between AI providers with minimal code changes.

---

## Table of Contents

1. [Chat Models](#1-chat-models)
   - [OpenAI](#11-openai-chat)
   - [Ollama](#12-ollama-chat)
   - [Google Gemini (Vertex AI)](#13-google-gemini-chat)
   - [Azure OpenAI](#14-azure-openai-chat)
   - [Anthropic Claude](#15-anthropic-claude-chat)
   - [Mistral AI](#16-mistral-ai-chat)
   - [Amazon Bedrock](#17-amazon-bedrock-chat)
2. [Image Models](#2-image-models)
   - [OpenAI DALL·E](#21-openai-dalle)
   - [Stability AI](#22-stability-ai)
   - [Azure OpenAI Image](#23-azure-openai-image)
3. [Audio Models](#3-audio-models)
   - [OpenAI Speech-to-Text (STT)](#31-openai-speech-to-text-stt)
   - [OpenAI Text-to-Speech (TTS)](#32-openai-text-to-speech-tts)
4. [Embedding Models](#4-embedding-models)
   - [OpenAI Embeddings](#41-openai-embeddings)
   - [Ollama Embeddings](#42-ollama-embeddings)
   - [Vertex AI Embeddings](#43-vertex-ai-embeddings)
5. [Structured Output / Output Parsers](#5-structured-output--output-parsers)
   - [BeanOutputConverter](#51-beanoutputconverter)
   - [MapOutputConverter](#52-mapoutputconverter)
   - [ListOutputConverter](#53-listoutputconverter)
6. [Core Concepts & Common Abstractions](#6-core-concepts--common-abstractions)
7. [Common Maven / Gradle Dependencies](#7-common-maven--gradle-dependencies)
8. [application.properties Reference](#8-applicationproperties-reference)

---

## 1. Chat Models

Chat models in Spring AI implement the `ChatModel` interface (or the reactive `StreamingChatModel`). They accept a `Prompt` (containing one or more `Message` objects) and return a `ChatResponse` that holds choices and metadata.

All chat models share:
- `call(Prompt prompt)` → `ChatResponse`
- `stream(Prompt prompt)` → `Flux<ChatResponse>` (if streaming is supported)
- `ChatOptions` for per-call overrides (temperature, max tokens, model name, etc.)

---

### 1.1 OpenAI Chat

**Interface** `OpenAiChatModel` implements `ChatModel`

**What it does**
Connects to the OpenAI REST API (`api.openai.com`) and exposes GPT-series models (GPT-4o, GPT-4 Turbo, GPT-3.5 Turbo, o1, o3, etc.) for conversational AI, function calling, vision, and structured outputs.

**Supported Models**
- `gpt-4o` — multimodal flagship, vision + text
- `gpt-4-turbo` — high-intelligence text model
- `gpt-3.5-turbo` — fast and economical
- `o1`, `o3-mini` — reasoning-focused models

**Key Options (`OpenAiChatOptions`)**
- `model` — model name string
- `temperature` — randomness (0.0–2.0)
- `maxTokens` — output token ceiling
- `topP` — nucleus sampling
- `frequencyPenalty` / `presencePenalty`
- `tools` / `toolChoice` — function calling definitions
- `responseFormat` — `json_object` or `json_schema` for structured output

**Requirements**
- A valid OpenAI API key set via `spring.ai.openai.api-key`
- Internet access to `https://api.openai.com`
- Dependency: `spring-ai-openai-spring-boot-starter`

**Use Cases**
General chat, customer support bots, RAG pipelines, function calling, vision tasks (with GPT-4o), and JSON structured output.

---

### 1.2 Ollama Chat

**Interface** `OllamaChatModel` implements `ChatModel`

**What it does**
Connects to a locally running [Ollama](https://ollama.ai) server and exposes open-source models (Llama 3, Mistral, Phi-3, Gemma 2, Code Llama, etc.) entirely on-premise — no external API calls, no API key required.

**Supported Models** (anything pulled via `ollama pull`)
- `llama3`, `llama3.1`, `llama3.2`
- `mistral`, `mixtral`
- `gemma2`, `phi3`
- `codellama`, `deepseek-coder`
- Any GGUF-compatible model loaded into Ollama

**Key Options (`OllamaChatOptions`)**
- `model` — name of the pulled Ollama model
- `temperature`
- `numCtx` — context window size
- `topK`, `topP`
- `seed` — for reproducible outputs
- `format` — set to `json` for structured responses

**Requirements**
- Ollama installed and running locally (default: `http://localhost:11434`)
- Desired model pulled: `ollama pull llama3`
- `spring.ai.ollama.base-url` pointing to the Ollama server
- Dependency: `spring-ai-ollama-spring-boot-starter`
- No GPU required (runs on CPU), but GPU (CUDA/Metal) is strongly recommended for performance

**Use Cases**
Privacy-sensitive applications, offline/air-gapped environments, local development, cost-free inference, experimenting with open-source models.

---

### 1.3 Google Gemini Chat

**Interface** `VertexAiGeminiChatModel` implements `ChatModel`

**What it does**
Connects to Google Cloud's Vertex AI Generative AI endpoint and exposes Gemini-series models (Gemini 1.5 Pro, Gemini 1.5 Flash, Gemini 1.0 Pro Vision, etc.) for multimodal conversation, long-context reasoning, and code generation.

**Supported Models**
- `gemini-1.5-pro` — 1M token context, multimodal
- `gemini-1.5-flash` — fast and efficient
- `gemini-1.0-pro` — text-focused
- `gemini-1.0-pro-vision` — image + text

**Key Options (`VertexAiGeminiChatOptions`)**
- `model` — Gemini model name
- `temperature`
- `maxOutputTokens`
- `topK`, `topP`
- `candidateCount` — number of response candidates

**Requirements**
- A Google Cloud project with the Vertex AI API enabled
- Authentication via Application Default Credentials (`gcloud auth application-default login`) or a service account key JSON
- `spring.ai.vertex.ai.gemini.project-id` and `spring.ai.vertex.ai.gemini.location` configured
- Dependency: `spring-ai-vertex-ai-gemini-spring-boot-starter`
- Billing enabled on the GCP project

**Use Cases**
Multimodal applications (image + text), very long document summarization, enterprise Google Cloud workloads, multilingual conversation.

---

### 1.4 Azure OpenAI Chat

**Interface** `AzureOpenAiChatModel` implements `ChatModel`

**What it does**
Connects to Azure OpenAI Service, which hosts OpenAI models (GPT-4o, GPT-4, GPT-3.5) on Microsoft Azure infrastructure. Suitable for enterprise deployments requiring data residency, compliance (HIPAA, SOC2), and Azure networking controls.

**Supported Models**
Same GPT-series as OpenAI, deployed as named Azure deployments (e.g., `my-gpt4o-deployment`).

**Key Options (`AzureOpenAiChatOptions`)**
- `deploymentName` — your Azure deployment name (not model name)
- `temperature`, `maxTokens`, `topP`
- `frequencyPenalty`, `presencePenalty`

**Requirements**
- An Azure subscription with Azure OpenAI resource created
- Model deployed in Azure AI Studio
- `spring.ai.azure.openai.api-key` and `spring.ai.azure.openai.endpoint` configured
- Dependency: `spring-ai-azure-openai-spring-boot-starter`

**Use Cases**
Enterprise applications requiring Azure compliance, data residency in specific Azure regions, integration with other Azure services (Azure Search, Azure Functions).

---

### 1.5 Anthropic Claude Chat

**Interface** `AnthropicChatModel` implements `ChatModel`

**What it does**
Connects to Anthropic's API and exposes Claude-series models (Claude 3.5 Sonnet, Claude 3 Opus, Claude 3 Haiku) known for nuanced reasoning, instruction following, and safety.

**Supported Models**
- `claude-3-5-sonnet-20241022` — best balance of speed and intelligence
- `claude-3-opus-20240229` — maximum intelligence
- `claude-3-haiku-20240307` — fastest and most compact

**Key Options (`AnthropicChatOptions`)**
- `model`
- `temperature`
- `maxTokens`
- `topK`, `topP`
- `stopSequences`

**Requirements**
- Anthropic API key set via `spring.ai.anthropic.api-key`
- Dependency: `spring-ai-anthropic-spring-boot-starter`

**Use Cases**
Long-document analysis, complex reasoning tasks, content generation with strong instruction adherence, safety-critical applications.

---

### 1.6 Mistral AI Chat

**Interface** `MistralAiChatModel` implements `ChatModel`

**What it does**
Connects to Mistral AI's API (`api.mistral.ai`) and exposes Mistral and Mixtral models, which are competitive open-weight models offered as a managed API.

**Supported Models**
- `mistral-large-latest`
- `mistral-small-latest`
- `open-mixtral-8x22b`
- `codestral-latest` — code-focused

**Key Options (`MistralAiChatOptions`)**
- `model`, `temperature`, `maxTokens`, `topP`
- `safePrompt` — enable Mistral's built-in safety layer
- `randomSeed`

**Requirements**
- Mistral AI API key via `spring.ai.mistralai.api-key`
- Dependency: `spring-ai-mistral-ai-spring-boot-starter`

**Use Cases**
Cost-effective European-hosted AI (GDPR friendly), code generation, general chat, function calling.

---

### 1.7 Amazon Bedrock Chat

**Interface** `BedrockChatModel` (multiple per provider) implements `ChatModel`

**What it does**
Connects to AWS Bedrock, which provides access to multiple foundation models from different providers (Anthropic Claude, Meta Llama, Amazon Titan, Cohere, AI21 Jurassic, Mistral) through a single AWS-managed endpoint.

**Supported Model Families via Bedrock**
- `anthropic.claude-*` — Claude models
- `meta.llama3-*` — Llama 3 models
- `amazon.titan-text-*` — Amazon Titan
- `cohere.command-*`
- `mistral.mistral-*`

**Key Options**
Each provider has its own options class (e.g., `BedrockAnthropicChatOptions`, `BedrockLlamaChatOptions`).

**Requirements**
- AWS account with Bedrock access enabled in the target region
- Model access granted in the AWS Bedrock console (per model)
- AWS credentials configured (IAM role, environment variables, or `~/.aws/credentials`)
- `spring.ai.bedrock.aws.region` configured
- Dependency: `spring-ai-bedrock-spring-boot-starter` + specific model starters

**Use Cases**
Enterprise AWS workloads, VPC-isolated deployments, switching between multiple model providers without changing infrastructure.

---

## 2. Image Models

Image models implement the `ImageModel` interface. They accept an `ImagePrompt` (containing an `ImageMessage` with a text description and `ImageOptions`) and return an `ImageResponse` containing one or more generated `Image` objects (as URL or Base64).

---

### 2.1 OpenAI DALL·E

**Interface** `OpenAiImageModel` implements `ImageModel`

**What it does**
Uses OpenAI's DALL·E models to generate images from natural-language text prompts. Supports DALL·E 2 and DALL·E 3, with DALL·E 3 offering significantly higher quality, prompt accuracy, and wider resolution options.

**Supported Models**
- `dall-e-3` — high quality, 1024×1024, 1792×1024, 1024×1792
- `dall-e-2` — legacy, 256×256 to 1024×1024

**Key Options (`OpenAiImageOptions`)**
- `model` — `dall-e-3` or `dall-e-2`
- `n` — number of images (DALL·E 3 supports only `n=1`)
- `quality` — `standard` or `hd` (DALL·E 3 only)
- `size` — resolution string (e.g., `1024x1024`)
- `style` — `vivid` or `natural` (DALL·E 3 only)
- `responseFormat` — `url` or `b64_json`

**Requirements**
- OpenAI API key with image generation permissions
- `spring.ai.openai.api-key`
- Dependency: `spring-ai-openai-spring-boot-starter` (same as chat)

**Use Cases**
Marketing asset generation, product visualization, creative tools, content illustration, UI mockup generation.

---

### 2.2 Stability AI

**Interface** `StabilityAiImageModel` implements `ImageModel`

**What it does**
Connects to the Stability AI API (DreamStudio) and provides access to Stable Diffusion models for image generation, with fine-grained control over the diffusion process.

**Supported Models**
- `stable-diffusion-xl-1024-v1-0` (SDXL)
- `stable-diffusion-v1-6`

**Key Options (`StabilityAiImageOptions`)**
- `n` — number of images
- `width`, `height` — dimensions
- `cfgScale` — how closely to follow the prompt (1–35)
- `steps` — diffusion steps (10–50)
- `sampler` — sampling algorithm
- `seed` — for reproducible results
- `stylePreset` — e.g., `photographic`, `anime`, `digital-art`

**Requirements**
- Stability AI API key via `spring.ai.stabilityai.api-key`
- Dependency: `spring-ai-stability-ai-spring-boot-starter`

**Use Cases**
Art generation, game asset creation, creative image editing, style-specific image generation.

---

### 2.3 Azure OpenAI Image

**Interface** `AzureOpenAiImageModel` implements `ImageModel`

**What it does**
Accesses DALL·E 3 via Azure OpenAI Service for enterprise-grade image generation with Azure's compliance and networking controls.

**Requirements**
- Azure OpenAI resource with DALL·E 3 deployment
- `spring.ai.azure.openai.api-key` and `spring.ai.azure.openai.endpoint`
- Dependency: `spring-ai-azure-openai-spring-boot-starter`

**Use Cases**
Same as DALL·E but within Azure's compliance boundary (healthcare, finance, government workloads).

---

## 3. Audio Models

Spring AI provides abstractions for both directions of audio processing: converting audio to text (STT) and converting text to audio (TTS). Currently the primary provider is OpenAI, with the Whisper model for STT and TTS-1/TTS-1-HD for TTS.

---

### 3.1 OpenAI Speech-to-Text (STT)

**Interface** `OpenAiAudioTranscriptionModel` implements `AudioTranscriptionModel`

**What it does**
Sends an audio file to OpenAI's Whisper model and returns a text transcription. Supports a wide range of audio formats and languages. Can return word-level or segment-level timestamps, and can translate non-English audio directly to English.

**Supported Model**
- `whisper-1` — the only publicly available Whisper API model

**Supported Audio Formats**
`mp3`, `mp4`, `mpeg`, `mpga`, `m4a`, `wav`, `webm`

**Maximum File Size**
25 MB per request

**Key Options (`OpenAiAudioTranscriptionOptions`)**
- `model` — `whisper-1`
- `language` — ISO-639-1 code (e.g., `en`, `hi`, `te`). Providing this improves accuracy and speed.
- `prompt` — optional context string to guide transcription style or terminology
- `responseFormat` — `json`, `text`, `srt`, `verbose_json`, `vtt`
- `temperature` — sampling temperature for transcription
- `granularityType` — `word` or `segment` for timestamp granularity

**Requirements**
- OpenAI API key with audio permissions
- Audio file as a `Resource` or byte array
- Dependency: `spring-ai-openai-spring-boot-starter`

**Use Cases**
Meeting transcription, voice note to text, podcast captioning, multilingual transcription, subtitle generation (SRT/VTT format).

---

### 3.2 OpenAI Text-to-Speech (TTS)

**Interface** `OpenAiAudioSpeechModel` implements `SpeechModel`

**What it does**
Sends text to OpenAI's TTS API and returns an audio stream/byte array of a natural-sounding human voice reading the text. Supports multiple voices and audio formats.

**Supported Models**
- `tts-1` — optimized for real-time streaming (lower latency, slightly lower quality)
- `tts-1-hd` — optimized for audio quality (higher latency)

**Supported Voices**
`alloy`, `echo`, `fable`, `onyx`, `nova`, `shimmer`
Each voice has a distinct character (gender, tone, pacing).

**Supported Output Formats**
`mp3` (default), `opus`, `aac`, `flac`, `wav`, `pcm`

**Key Options (`OpenAiAudioSpeechOptions`)**
- `model` — `tts-1` or `tts-1-hd`
- `voice` — one of the six voices above
- `responseFormat` — output audio format
- `speed` — playback speed (0.25–4.0, default 1.0)

**Requirements**
- OpenAI API key
- Input text (max ~4096 characters per call)
- Dependency: `spring-ai-openai-spring-boot-starter`

**Use Cases**
Accessibility features (screen readers), voice assistants, podcast generation, IVR/telephony systems, reading articles aloud, language learning apps.

---

## 4. Embedding Models

Embedding models implement `EmbeddingModel`. They convert text (or other data) into a numeric vector representation (embedding) used for semantic search, similarity comparison, and retrieval-augmented generation (RAG).

---

### 4.1 OpenAI Embeddings

**Interface** `OpenAiEmbeddingModel` implements `EmbeddingModel`

**Supported Models**
- `text-embedding-3-large` — 3072 dimensions, highest quality
- `text-embedding-3-small` — 1536 dimensions, fast and cheap
- `text-embedding-ada-002` — legacy, 1536 dimensions

**Key Options (`OpenAiEmbeddingOptions`)**
- `model`
- `dimensions` — reduce output dimensions (only `text-embedding-3-*`)
- `encodingFormat` — `float` or `base64`
- `user` — for usage tracking

**Requirements**
- OpenAI API key
- Dependency: `spring-ai-openai-spring-boot-starter`

---

### 4.2 Ollama Embeddings

**Interface** `OllamaEmbeddingModel` implements `EmbeddingModel`

**Supported Models**
Any embedding model pulled into Ollama, e.g., `nomic-embed-text`, `mxbai-embed-large`, `all-minilm`.

**Requirements**
- Ollama server running with the embedding model pulled
- Dependency: `spring-ai-ollama-spring-boot-starter`

---

### 4.3 Vertex AI Embeddings

**Interface** `VertexAiTextEmbeddingModel` implements `EmbeddingModel`

**Supported Models**
- `text-embedding-004` (768 dimensions)
- `text-multilingual-embedding-002`

**Requirements**
- Google Cloud project with Vertex AI API enabled
- Application Default Credentials
- Dependency: `spring-ai-vertex-ai-embedding-spring-boot-starter`

---

## 5. Structured Output / Output Parsers

Spring AI's structured output converters instruct the model to return its response in a defined format and then automatically parse that response into a Java object. This eliminates manual JSON parsing and makes AI responses type-safe.

The mechanism works by appending format instructions to the prompt and then deserializing the model's text response using Jackson.

---

### 5.1 BeanOutputConverter

**Class** `BeanOutputConverter<T>`

**What it does**
Converts the model's JSON text response into an instance of a specified Java class or record. It uses the class's Jackson-generated JSON schema to instruct the model on the exact structure to produce, then deserializes the response into that type.

**How it works**
1. Provide your target class (e.g., `MovieReview.class`) to the converter
2. Call `converter.getFormat()` and append it to your prompt
3. Call `converter.convert(response.getResult().getOutput().getContent())` to get your typed object

**Target Types**
- Any plain Java class (POJO) with Jackson-compatible fields
- Java `record` types (recommended for clean, immutable DTOs)
- Nested objects and lists within the bean are supported

**Requirements**
- Jackson must be on the classpath (included transitively by Spring Boot)
- Target class must have a no-arg constructor or be a `record`
- Fields should be standard Java types or other Jackson-serializable types
- Works with any `ChatModel`

**Use Cases**
Extracting structured data from unstructured text (e.g., parse a resume into a `Candidate` record), returning API-ready objects from AI responses, building typed AI pipelines.

---

### 5.2 MapOutputConverter

**Class** `MapOutputConverter`

**What it does**
Converts the model's JSON text response into a `Map<String, Object>`. Useful when the schema is dynamic or unknown at compile time.

**How it works**
Same pattern as `BeanOutputConverter` — append format instructions to the prompt, then call `convert()` to get the map.

**Requirements**
- Jackson on classpath
- Works with any `ChatModel`

**Use Cases**
Dynamic configuration extraction, flexible key-value parsing, prototyping before defining a concrete Bean class, parsing AI output when structure varies per request.

---

### 5.3 ListOutputConverter

**Class** `ListOutputConverter`

**What it does**
Converts the model's response into a `List<String>`. Instructs the model to respond with a comma-separated list and parses it accordingly.

**Requirements**
- Works with any `ChatModel`
- No Jackson dependency needed (plain string splitting)

**Use Cases**
Generating a list of recommendations, extracting keywords or tags, enumerating steps or options, building autocomplete candidates.

---

## 6. Core Concepts & Common Abstractions

| Concept | Description |
|---|---|
| `ChatModel` | Core interface for synchronous chat interactions |
| `StreamingChatModel` | Reactive streaming variant returning `Flux<ChatResponse>` |
| `Prompt` | Wraps one or more `Message` objects sent to a model |
| `Message` | Typed message: `UserMessage`, `SystemMessage`, `AssistantMessage`, `ToolResponseMessage` |
| `ChatResponse` | Holds a list of `Generation` objects and response metadata |
| `Generation` | Single model output containing `AssistantMessage` and `ChatGenerationMetadata` |
| `ChatOptions` | Per-call options (temperature, model, tokens) implementing a provider-specific options class |
| `PromptTemplate` | Template engine for building prompts with `{variable}` substitution |
| `OutputConverter<T>` | Interface for parsing model text output into a typed Java object |
| `EmbeddingModel` | Interface for producing vector embeddings from text |
| `ImageModel` | Interface for text-to-image generation |
| `AudioTranscriptionModel` | Interface for speech-to-text |
| `SpeechModel` | Interface for text-to-speech |
| `VectorStore` | Abstraction for storing and searching embeddings (used in RAG) |
| `QuestionAnswerAdvisor` | Built-in advisor that retrieves documents from a `VectorStore` and injects them into the prompt for RAG |
| `ChatMemory` | Abstraction for managing multi-turn conversation history |

---

## 7. Common Maven / Gradle Dependencies

**BOM (Bill of Materials) — always import this first**

```xml
<dependencyManagement>
  <dependencies>
    <dependency>
      <groupId>org.springframework.ai</groupId>
      <artifactId>spring-ai-bom</artifactId>
      <version>1.0.0</version>
      <type>pom</type>
      <scope>import</scope>
    </dependency>
  </dependencies>
</dependencyManagement>
```

| Feature | Artifact ID |
|---|---|
| OpenAI (Chat + Image + Audio + Embedding) | `spring-ai-openai-spring-boot-starter` |
| Ollama (Chat + Embedding) | `spring-ai-ollama-spring-boot-starter` |
| Vertex AI Gemini (Chat) | `spring-ai-vertex-ai-gemini-spring-boot-starter` |
| Vertex AI Embedding | `spring-ai-vertex-ai-embedding-spring-boot-starter` |
| Azure OpenAI (Chat + Image) | `spring-ai-azure-openai-spring-boot-starter` |
| Anthropic Claude | `spring-ai-anthropic-spring-boot-starter` |
| Mistral AI | `spring-ai-mistral-ai-spring-boot-starter` |
| Amazon Bedrock | `spring-ai-bedrock-spring-boot-starter` |
| Stability AI | `spring-ai-stability-ai-spring-boot-starter` |

---

## 8. application.properties Reference

```properties
# ── OpenAI ──────────────────────────────────────────────────────────────────
spring.ai.openai.api-key=sk-...
spring.ai.openai.chat.options.model=gpt-4o
spring.ai.openai.chat.options.temperature=0.7
spring.ai.openai.chat.options.max-tokens=1024
spring.ai.openai.image.options.model=dall-e-3
spring.ai.openai.image.options.size=1024x1024
spring.ai.openai.image.options.quality=hd
spring.ai.openai.audio.transcription.options.model=whisper-1
spring.ai.openai.audio.transcription.options.language=en
spring.ai.openai.audio.speech.options.model=tts-1-hd
spring.ai.openai.audio.speech.options.voice=nova
spring.ai.openai.embedding.options.model=text-embedding-3-small

# ── Ollama ───────────────────────────────────────────────────────────────────
spring.ai.ollama.base-url=http://localhost:11434
spring.ai.ollama.chat.options.model=llama3
spring.ai.ollama.chat.options.temperature=0.8
spring.ai.ollama.embedding.options.model=nomic-embed-text

# ── Google Vertex AI Gemini ──────────────────────────────────────────────────
spring.ai.vertex.ai.gemini.project-id=my-gcp-project
spring.ai.vertex.ai.gemini.location=us-central1
spring.ai.vertex.ai.gemini.chat.options.model=gemini-1.5-pro

# ── Azure OpenAI ─────────────────────────────────────────────────────────────
spring.ai.azure.openai.api-key=...
spring.ai.azure.openai.endpoint=https://<resource>.openai.azure.com/
spring.ai.azure.openai.chat.options.deployment-name=my-gpt4o-deployment

# ── Anthropic ─────────────────────────────────────────────────────────────────
spring.ai.anthropic.api-key=sk-ant-...
spring.ai.anthropic.chat.options.model=claude-3-5-sonnet-20241022
spring.ai.anthropic.chat.options.max-tokens=2048

# ── Mistral AI ────────────────────────────────────────────────────────────────
spring.ai.mistralai.api-key=...
spring.ai.mistralai.chat.options.model=mistral-large-latest

# ── Amazon Bedrock ────────────────────────────────────────────────────────────
spring.ai.bedrock.aws.region=us-east-1
spring.ai.bedrock.aws.access-key=...
spring.ai.bedrock.aws.secret-key=...
```

---

> **Spring AI Version Note:** This document reflects Spring AI 1.0.x (GA). Model names, option class names, and property keys may differ in milestone or snapshot releases. Always consult the [official Spring AI documentation](https://docs.spring.io/spring-ai/reference/) for the version you are using.
