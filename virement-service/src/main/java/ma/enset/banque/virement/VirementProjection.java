package ma.enset.banque.virement;
import org.springframework.stereotype.Component;
 import org.axonframework.eventhandling.EventHandler;
 import org.axonframework.config.ProcessingGroup;
 import org.axonframework.queryhandling.QueryHandler;
 import java.util.List;
 import static ma.enset.banque.virement.Messages.*;
 @Component @ProcessingGroup("virements-projection")
 public class VirementProjection {
   private final VirementRepository repo;
   public VirementProjection(VirementRepository repo) { this.repo=repo; }
   @EventHandler public void on(Cree e) { repo.save(new VirementEntity(e)); }
   @EventHandler public void on(EtatChange e) { var entity=repo.findById(e.id()).orElseThrow(); entity.etat=e.etat(); repo.save(entity); }
   @QueryHandler public ListeVues handle(Lister q) { return new ListeVues(repo.findAll().stream().map(VirementEntity::vue).toList()); }
   @QueryHandler public Vue handle(ParId q) { return repo.findById(q.id()).map(VirementEntity::vue).orElse(null); }
 }