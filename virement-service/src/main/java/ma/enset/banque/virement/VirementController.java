package ma.enset.banque.virement;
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
 import static ma.enset.banque.virement.Messages.*;
 @RestController @RequestMapping("/api/virements")
 public class VirementController {
   private final CommandGateway commands; private final QueryGateway queries;
   public VirementController(CommandGateway commands,QueryGateway queries) {this.commands=commands;this.queries=queries;}
   public record Creation(@NotBlank String beneficiaireId, @NotBlank String ribCompteDebite, @NotNull BigDecimal montant, @NotNull String description, @NotNull TypeVirement type) {}
   @PostMapping @ResponseStatus(HttpStatus.ACCEPTED) public Map<String,String> creer(@Valid @RequestBody Creation r) {
     if(!Boolean.TRUE.equals(queries.query("beneficiaire.exists",r.beneficiaireId(),ResponseTypes.instanceOf(Boolean.class)).orTimeout(10,TimeUnit.SECONDS).join())) throw new IllegalArgumentException("BÃ©nÃ©ficiaire introuvable");
     String id=UUID.randomUUID().toString(); commands.send(new Creer(id,r.beneficiaireId(),r.ribCompteDebite(),r.montant(),r.description(),Instant.now(),r.type())).orTimeout(10,TimeUnit.SECONDS).join(); return Map.of("id",id);
   }
   @GetMapping public List<Vue> lister() {return queries.query(new Lister(),ResponseTypes.instanceOf(ListeVues.class)).orTimeout(10,TimeUnit.SECONDS).join().elements();}
   @GetMapping("/{id}") public ResponseEntity<Vue> lire(@PathVariable String id) {return ResponseEntity.ofNullable(queries.query(new ParId(id),ResponseTypes.instanceOf(Vue.class)).orTimeout(10,TimeUnit.SECONDS).join());}
   public record Modification(@NotNull Etat etat) {}
   @PatchMapping("/{id}/etat") @ResponseStatus(HttpStatus.ACCEPTED) public Map<String,String> changer(@PathVariable String id,@Valid @RequestBody Modification r) { commands.send(new ChangerEtat(id,r.etat())).orTimeout(10,TimeUnit.SECONDS).join(); return Map.of("id",id); }
 }