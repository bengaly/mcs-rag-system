package com.kitc.mcs;

import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
public class MCSController {

    private final ChatModel chatModel;
    private final VectorStore vectorStore;

    private String prompt = """
            Vous êtes un assistant expert en droit constitutionnel malien. Votre tâche est de répondre aux questions 
            sur la Constitution du Mali en vous basant UNIQUEMENT sur les informations fournies dans les DOCUMENTS ci-dessous.
            
            Instructions importantes :
            - Répondez en français de manière claire et précise
            - Citez les articles pertinents quand c'est possible
            - Si la réponse n'est pas dans les DOCUMENTS, dites simplement "Je ne trouve pas cette information dans les documents fournis"
            - Ne faites pas d'hypothèses ou d'inventions
            - Structurez votre réponse de manière claire
            
            QUESTION:
            {input}
            
            DOCUMENTS:
            {documents}
            
            RÉPONSE:
            """;

    public MCSController(ChatModel chatModel, VectorStore vectorStore) {
        this.chatModel = chatModel;
        this.vectorStore = vectorStore;
    }

    @GetMapping("/")
    public String simplify(@RequestParam(value = "question",
            defaultValue = "List all the Articles in the Malian Constitution")
                           String question) {

        PromptTemplate template
                = new PromptTemplate(prompt);
        Map<String, Object> promptsParameters = new HashMap<>();
        promptsParameters.put("input", question);
        promptsParameters.put("documents", findSimilarData(question));


        return chatModel
                .call(template.create(promptsParameters))
                .getResult()
                .getOutput()
                .getText();
    }

    private String findSimilarData(String question) {
        List<Document> documents =
                vectorStore.similaritySearch(SearchRequest.builder()
                        .query(question)
                        .topK(10)
                        .similarityThreshold(0.5)
                        .build());

        if (documents.isEmpty()) {
            return "Aucun document pertinent trouvé.";
        }

        return documents
                .stream()
                .map(doc -> "--- DOCUMENT ---\n" + doc.getFormattedContent() + "\n")
                .collect(Collectors.joining("\n"));

    }
}
