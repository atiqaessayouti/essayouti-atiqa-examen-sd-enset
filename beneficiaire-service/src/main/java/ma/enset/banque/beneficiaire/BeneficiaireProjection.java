package ma.enset.banque.beneficiaire;
import org.springframework.stereotype.Component;
 import org.axonframework.eventhandling.EventHandler;
 import org.axonframework.config.ProcessingGroup;
 import org.axonframework.queryhandling.QueryHandler;
 import java.util.List;
 import static ma.enset.banque.beneficiaire.Messages.*;
 @Component @ProcessingGroup("beneficiaires-projection")
 public class BeneficiaireProjection {
   private final BeneficiaireRepository repo;
   public BeneficiaireProjection(BeneficiaireRepository repo) { this.repo=repo; }
   @EventHandler public void on(Cree e) { repo.save(new BeneficiaireEntity(e)); }

   @EventHandler public void on(Modifie e) { repo.save(new BeneficiaireEntity(new Cree(e.id(),e.nom(),e.prenom(),e.rib(),e.type()))); }
   @EventHandler public void on(Supprime e) { repo.deleteById(e.id()); }
   @QueryHandler(queryName="beneficiaire.exists") public Boolean existe(String id) { return repo.existsById(id); }
   @QueryHandler public ListeVues handle(Lister q) { return new ListeVues(repo.findAll().stream().map(BeneficiaireEntity::vue).toList()); }
   @QueryHandler public Vue handle(ParId q) { return repo.findById(q.id()).map(BeneficiaireEntity::vue).orElse(null); }
 }