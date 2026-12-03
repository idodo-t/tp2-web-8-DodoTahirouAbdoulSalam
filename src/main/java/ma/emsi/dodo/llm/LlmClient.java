package ma.emsi.dodo.llm;

import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.google.genai.GoogleGenAiChatModel;
import dev.langchain4j.service.AiServices;
import jakarta.enterprise.context.Dependent;

import java.io.Serializable;
import java.time.Duration;

/**
 * Classe métier liée au LLM (Gemini), via LangChain4j.
 * Portée Dependent : supprimée avec le backing bean dans lequel elle est injectée.
 */
@Dependent
public class LlmClient implements Serializable {

    /** Rôle système choisi par l'utilisateur. */
    private String systemRole;

    private Assistant assistant;

    /** Mémoire de la conversation (l'API du LLM est sans état). */
    private ChatMemory chatMemory;

    public LlmClient() {
        String cle = System.getenv("GEMINI_KEY");

        ChatModel model = GoogleGenAiChatModel.builder()
                .apiKey(cle)
                .modelName("gemini-3.5-flash-lite")
                .temperature(0.7)
                .timeout(Duration.ofSeconds(60))
                .build();

        this.chatMemory = MessageWindowChatMemory.withMaxMessages(20);
        this.assistant = AiServices.builder(Assistant.class)
                .chatModel(model)
                .chatMemory(chatMemory)
                .build();
    }

    /**
     * Définit le rôle système. Le contexte change complètement : on vide d'abord la mémoire,
     * puis on ajoute le rôle comme SystemMessage pour que le LLM le prenne en compte.
     */
    public void setSystemRole(String systemRole) {
        this.systemRole = systemRole;
        chatMemory.clear();
        chatMemory.add(SystemMessage.from(systemRole));
    }

    /** Envoie la question au LLM et retourne sa réponse. */
    public String envoyerQuestion(String question) {
        return assistant.chat(question);
    }
}