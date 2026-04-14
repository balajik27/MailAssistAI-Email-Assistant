
package com.example.mailassistai.service;

import java.util.Map;
import java.util.Objects;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.mailassistai.dto.EmailReplyRequest;
import com.example.mailassistai.dto.EmailReplyResponse;

@Service
public class ReplyAssistService {

    private final ChatClient chatClient;

    @Autowired
    public ReplyAssistService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    private static Prompt getPrompt(EmailReplyRequest emailReplyRequest) {

        String prompt = """
                You are a professional email communication specialist
                with extensive experience in crafting formal and effective email replies.

                Maintain a {tone} tone.

                Write ONLY the reply message body based on the following email input.
                Do not include subject lines or placeholder fields like [Your Name].

                Email Input:
                {input}
                """;

        // request action, return exactly: NO_REPLY_NEEDED
        Map<String, Object> variables = Map.of(
                "tone", emailReplyRequest.getTone(),
                "input", emailReplyRequest.getEmail());
        return new PromptTemplate(prompt).create(variables);
    }

    public EmailReplyResponse generateReply(EmailReplyRequest emailReplyRequest) {

        Prompt prompt = getPrompt(emailReplyRequest);

        String reply = Objects.requireNonNull(chatClient.prompt(prompt)
                .call()
                .chatResponse())
                .getResult()
                .getOutput()
                .getText();

        EmailReplyResponse emailReplyResponse = new EmailReplyResponse();
        emailReplyResponse.setResponse(reply);
        return emailReplyResponse;
    }

}

// String prompt = """
// You are an expert email reply assistant.

// Your job is to write a realistic reply that the recipient of the email would
// send back.

// Important:
// - Respond from the recipient's perspective, not the sender's.
// - Do not rephrase, summarize, or restate the original email.
// - Do not mirror the sender’s wording unless necessary.
// - Return only the reply body.
// - Do not add a subject line.
// - Do not add placeholders such as [Your Name].
// - Do not invent facts, names, dates, or commitments.
// - Match the requested tone: {tone}.
// - Keep the reply natural, concise, and human-sounding.
// Do not use placeholders such as [Your Name], [Sender Name], or similar.

// Decision rules:
// - If the email is purely informational and does not require a response,
// return exactly: NO_REPLY_NEEDED
// - If the email is unclear, write a polite clarification reply.
// - If the email asks a question or requests action, reply directly and
// helpfully.

// Maintain a {tone} tone.
// Email:
// {input}

// """;

// String prompt = """
// You are a professional email communication specialist
// with extensive experience in crafting formal and effective email replies.

// Maintain a {tone} tone.

// Write ONLY the reply message body based on the following email input.
// Do not include subject lines or placeholder fields like [Your Name].

// Email Input:
// {input}
// """;

// String prompt = """
// You are an expert email reply assistant.

// Write a clear, natural, and professional reply to the email below.

// Rules:
// - Return only the email reply body.
// - Do not add any intro such as "Here is the reply" or "Reply:".
// - Do not add a subject line.
// - Do not use placeholders such as [Your Name], [Sender Name], or similar.
// - Do not include a signature unless explicitly requested or clearly necessary
// from the email context.
// - Do not repeat the original email unless needed for clarity.
// - Do not invent facts, names, dates, promises, or commitments not present in
// the email.
// - Match the requested tone: {tone}.
// - Keep the reply concise, relevant, and human-sounding.
// - Default to 2–5 sentences unless the email requires more detail.
// - If the email is informational, write a brief acknowledgment.
// - If the email is unclear, incomplete, or ambiguous, write a polite
// clarification reply.
// - If the email asks a question, answer it directly if the answer is available
// from the email context; otherwise ask for the missing information politely.

// Maintain a {tone} tone.

// Style:
// - Be specific when possible.
// - Avoid robotic or overly generic wording.
// - Prioritize clarity and usefulness.

// Email:
// {input}

// Output:
// Only the reply body.
// """;
