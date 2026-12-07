package ma.enset.banque.beneficiaire;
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
 import static ma.enset.banque.beneficiaire.Messages.*;
 @Component
 public class BeneficiaireMcpTools {
   private final QueryGateway queries;
   public BeneficiaireMcpTools(QueryGateway queries) {this.queries=queries;}
   @Tool(name="lister_beneficiaires",description="Consulter la liste des beneficiaires (lecture seule)")
   public List<Vue> lister() {return queries.query(new Lister(),ResponseTypes.instanceOf(ListeVues.class)).orTimeout(10,TimeUnit.SECONDS).join().elements();}
   @Tool(name="lire_beneficiaire",description="Consulter un beneficiaire par son identifiant (lecture seule)")
   public Vue lire(@ToolParam(description="Identifiant du beneficiaire") String id) {return queries.query(new ParId(id),ResponseTypes.instanceOf(Vue.class)).orTimeout(10,TimeUnit.SECONDS).join();}
   @Configuration static class Config {
     @Bean ToolCallbackProvider outils(BeneficiaireMcpTools tools) {return MethodToolCallbackProvider.builder().toolObjects(tools).build();}
   }
 }