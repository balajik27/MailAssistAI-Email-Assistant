
# MailAssistAI - AI-Powered Gmail Reply Assistant

An AI-powered email assistant that seamlessly integrates with Gmail to help you generate replies in multiple tones.
With just one click on the **"AI Reply"** button inside Gmail, you can craft smart, context-aware responses powered by a local LLM.

---

## Sample Screenshot

<img width="1283" height="780" alt="image" src="https://github.com/user-attachments/assets/691a9356-dd61-48d4-bb01-4e314c9d5442" />

<img width="1493" height="661" alt="image" src="https://github.com/user-attachments/assets/c2d2ac24-c2db-4760-aee2-ffe4ca547c2e" />

---

## Tech Stack

* Java 17
* Spring Boot 3
* Spring AI
* JavaScript (Gmail UI integration via Chrome Extension)
* Ollama (Local LLM Runtime)
* LLaMA 3.2 Model

---

## Model Information

This project uses **LLaMA 3.2 (via Ollama)** as the default model.

* Runs **locally** (no external API calls)
* Ensures **privacy & low latency**
* Supports prompt-based generation

👉 Note:
Using a **better or larger model (like Ollama GPT OSS model, Mixtral, DeepSeek, etc.) will produce higher-quality replies**.

---

## Execution Flow

1. User opens Gmail and clicks **Reply**
2. Chrome Extension injects **"AI Reply" button**
3. On click:

   * Email content is extracted from Gmail UI
   * Request sent to backend (`/generate-reply`)
4. Spring Boot backend:

   * Builds prompt with tone + email content
   * Sends request to LLM via Spring AI
5. Ollama model generates response
6. Response is sent back and **auto-filled in Gmail compose box**

---

## Installation and Setup

1. Clone this repository

2. Install Ollama and pull a model:

```bash
ollama pull llama3.2
```

3. Configure model in `application.properties`:

```properties
spring.ai.ollama.chat.model=llama3.2
```

4. Setup Chrome Extension

* Open Chrome → Manage Extensions
* Enable **Developer Mode**
* Click **Load Unpacked**
* Select the `Extension` folder

5. Run the Spring Boot application

6. Open Gmail and use the **AI Reply** button

---

## Contributing

1. Create a feature branch
2. Make your changes with clear commit messages
3. Push to GitHub
4. Open a Pull Request

---

## Notes

* Currently works only with Gmail
* Backend must be running locally (`localhost:8080`)
* Chrome extension must be enabled for the button to appear
