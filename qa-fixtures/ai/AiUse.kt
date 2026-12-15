package qa.ai

// AI usage planted on purpose: see expected-findings.json. Nothing here runs.
import com.aallam.openai.api.chat.ChatCompletionRequest
import com.aallam.openai.api.chat.ChatMessage
import com.aallam.openai.api.chat.ChatRole
import com.aallam.openai.api.embedding.EmbeddingRequest
import com.aallam.openai.api.model.ModelId
import com.aallam.openai.client.OpenAI
import com.anthropic.client.okhttp.AnthropicOkHttpClient
import com.anthropic.models.messages.MessageCreateParams
import dev.langchain4j.model.ollama.OllamaChatModel
import java.net.URL

// We compared gpt-4-turbo last year and dropped it (a comment is not usage).
const val PRINTER_MODEL = "LaserJet-4000"

suspend fun chat() {
    val openAI = OpenAI(token = System.getenv("OPENAI_API_KEY"))
    openAI.chatCompletion(ChatCompletionRequest(model = ModelId("gpt-4o-mini"),
        messages = listOf(ChatMessage(role = ChatRole.User, content = "hello"))))
    openAI.embeddings(EmbeddingRequest(model = ModelId("text-embedding-3-small"), input = listOf("hello")))
}

fun claude() {
    val client = AnthropicOkHttpClient.fromEnv()
    client.messages().create(MessageCreateParams.builder().model("claude-sonnet-4-5").maxTokens(256)
        .addUserMessage("hello").build())
}

fun local() = OllamaChatModel.builder().baseUrl("http://localhost:11434").modelName("llama3.1:8b").build()

fun direct() = URL("https://api.mistral.ai/v1/chat/completions").readText()
