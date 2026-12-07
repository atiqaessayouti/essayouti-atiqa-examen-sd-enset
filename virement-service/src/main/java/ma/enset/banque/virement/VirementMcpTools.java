package ma.enset.banque.virement;
import org.springframework.ai.tool.annotation.Tool;
 import org.springframework.ai.tool.annotation.ToolParam;
 import org.springframework.ai.tool.ToolCallbackProvider;
 import org.springframework.ai.tool.method.MethodToolCallbackProvider;
 import org.springframework.context.annotation.*;
 import org.springframework.stereotype.Component;
 import org.axonframework.queryhandling.QueryGateway;
 import org.axonframework.messaging.responsetypes.ResponseTypes;
 import java.util.List;
 import java.util.concurrent.TimeUnit;
 import static ma.enset.banque.virement.Messages.*;
 @Component
 public class VirementMcpTools {
   private final QueryGateway queries;
   public VirementMcpTools(QueryGateway queries) {this.queries=queries;}
   @Tool(name="lister_virements",description="Consulter la liste des virements (lecture seule)")
   public List<Vue> lister() {return queries.query(new Lister(),ResponseTypes.instanceOf(ListeVues.class)).orTimeout(10,TimeUnit.SECONDS).join().elements();}
   @Tool(name="lire_virement",description="Consulter un virement par son identifiant (lecture seule)")
   public Vue lire(@ToolParam(description="Identifiant du virement") String id) {return queries.query(new ParId(id),ResponseTypes.instanceOf(Vue.class)).orTimeout(10,TimeUnit.SECONDS).join();}
   @Configuration static class Config {
     @Bean ToolCallbackProvider outils(VirementMcpTools tools) {return MethodToolCallbackProvider.builder().toolObjects(tools).build();}
   }
 }