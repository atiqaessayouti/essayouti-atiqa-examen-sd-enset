package ma.enset.banque.beneficiaire;
import org.springframework.web.bind.annotation.*;
 import org.springframework.http.*;
 import org.axonframework.commandhandling.gateway.CommandGateway;
 import org.axonframework.queryhandling.QueryGateway;
 import org.axonframework.messaging.responsetypes.ResponseTypes;
 import jakarta.validation.Valid;
 import jakarta.validation.constraints.*;
 import java.util.*;
 import java.time.Instant;
 import java.math.BigDecimal;
 import java.util.concurrent.TimeUnit;
 import static ma.enset.banque.beneficiaire.Messages.*;
 @RestController @RequestMapping("/api/beneficiaires")
 public class BeneficiaireController {
   private final CommandGateway commands; private final QueryGateway queries;
   public BeneficiaireController(CommandGateway commands,QueryGateway queries) {this.commands=commands;this.queries=queries;}
   public record Creation(@NotBlank String nom, @NotBlank String prenom, @NotBlank String rib, @NotNull TypePersonne type) {}
   @PostMapping @ResponseStatus(HttpStatus.ACCEPTED) public Map<String,String> creer(@Valid @RequestBody Creation r) {
     String id=UUID.randomUUID().toString(); commands.send(new Creer(id,r.nom(),r.prenom(),r.rib(),r.type())).orTimeout(10,TimeUnit.SECONDS).join(); return Map.of("id",id);
   }
   @PutMapping("/{id}") @ResponseStatus(HttpStatus.ACCEPTED) public Map<String,String> modifier(@PathVariable String id,@Valid @RequestBody Creation r) {
     commands.send(new Modifier(id,r.nom(),r.prenom(),r.rib(),r.type())).orTimeout(10,TimeUnit.SECONDS).join(); return Map.of("id",id);
   }
   @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.ACCEPTED) public Map<String,String> supprimer(@PathVariable String id) {
     commands.send(new Supprimer(id)).orTimeout(10,TimeUnit.SECONDS).join(); return Map.of("id",id);
   }
   @GetMapping public List<Vue> lister() {return queries.query(new Lister(),ResponseTypes.instanceOf(ListeVues.class)).orTimeout(10,TimeUnit.SECONDS).join().elements();}
   @GetMapping("/{id}") public ResponseEntity<Vue> lire(@PathVariable String id) {return ResponseEntity.ofNullable(queries.query(new ParId(id),ResponseTypes.instanceOf(Vue.class)).orTimeout(10,TimeUnit.SECONDS).join());}

 }