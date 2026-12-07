package ma.enset.banque.chat;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.beans.factory.annotation.Value;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.Map;
@RestController @RequestMapping("/api/chat")
public class ChatController {
  private final ChatClient client; private final ToolCallbackProvider tools; private final String key;
  public ChatController(ChatClient.Builder builder,ToolCallbackProvider tools,@Value("${spring.ai.openai.api-key}") String key) {
    this.client=builder.build();this.tools=tools;this.key=key;
  }
  public record Question(@NotBlank String message) {}
  @PostMapping public Map<String,String> chat(@Valid @RequestBody Question question) {
    if(key.equals("non-configuree") || key.isBlank()) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Configurer OPENAI_API_KEY");
    String answer=client.prompt().system("Tu es un assistant bancaire de démonstration. Réponds en français. Utilise les outils MCP pour toute question sur les bénéficiaires ou virements. N'invente pas de données. Lecture seule : aucune création, modification ou exécution de virement. Ne révèle pas les RIB complets sauf demande explicite dans ce POC fictif.").user(question.message()).toolCallbacks(tools.getToolCallbacks()).call().content();
    return Map.of("reponse",answer==null?"Réponse indisponible":answer);
  }
}