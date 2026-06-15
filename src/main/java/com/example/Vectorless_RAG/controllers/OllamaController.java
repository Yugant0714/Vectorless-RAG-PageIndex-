package com.example.Vectorless_RAG.controllers;

import com.example.Vectorless_RAG.DataInitializer;
import com.example.Vectorless_RAG.models.PageData;
import com.example.Vectorless_RAG.models.PageIndex;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/rag")
public class OllamaController {
    private DataInitializer dataInitializer;
    private ChatClient chatClient;

    public OllamaController(
            DataInitializer dataInitializer,
            ChatClient.Builder builder) {

        this.dataInitializer = dataInitializer;
        this.chatClient = builder.build();
    }
    @GetMapping("/ask")
    public String ask(@RequestParam String question) {

        // Step 1: Get page index and select relevant page
        List<PageIndex> pageIndexes = dataInitializer.getPageIndexes();
        StringBuilder availablePages = new StringBuilder();
        for (PageIndex index : pageIndexes) {
            availablePages.append("Page ")
                    .append(index.getPageNumber())
                    .append(": ")
                    .append(index.getTitle())
                    .append("\n");
        }

        String pageSelectionPrompt = """
            You are a page number selector. Your ONLY job is to return a single integer.
            
            Rules:
            - Read the available pages below
            - Find the page most relevant to the question
            - Reply with ONLY the page number as a single integer
            - Do NOT write any explanation, text, or punctuation
            - Do NOT write anything except the number
            
            Question: %s
            
            Available Pages:
            %s
            
            Reply with ONLY a single integer:
            """.formatted(question, availablePages);

        String pageResponse = chatClient.prompt(pageSelectionPrompt)
                .call()
                .content()
                .trim();

        // Step 2: Parse the page number
        int pageNumber;
        try {
            pageNumber = Integer.parseInt(pageResponse.replaceAll("[^0-9]", ""));
        } catch (NumberFormatException e) {
            return "Could not determine relevant page. Model responded: " + pageResponse;
        }

        // Step 3: Fetch that page's content
        List<PageData> pages = dataInitializer.loadPdf();
        String pageContent = pages.stream()
                .filter(p -> p.getPageNumber() == pageNumber)
                .map(PageData::getContent)
                .findFirst()
                .orElse("Page not found");

        // Step 4: Answer the question using the page content
        String answerPrompt = """
            Answer the question using ONLY the context below.
            If the answer is not in the context, say "I don't know".
            
            Context (Page %d):
            %s
            
            Question: %s
            
            Answer:
            """.formatted(pageNumber, pageContent, question);

        return chatClient.prompt(answerPrompt)
                .call()
                .content();
    }

}
