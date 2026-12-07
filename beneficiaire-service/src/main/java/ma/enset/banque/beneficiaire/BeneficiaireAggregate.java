package ma.enset.banque.beneficiaire;
import org.axonframework.spring.stereotype.Aggregate;
 import org.axonframework.commandhandling.CommandHandler;
 import org.axonframework.eventsourcing.EventSourcingHandler;
 import org.axonframework.modelling.command.AggregateIdentifier;
 import static org.axonframework.modelling.command.AggregateLifecycle.apply;
 import static ma.enset.banque.beneficiaire.Messages.*;
 @Aggregate
 public class BeneficiaireAggregate {
   @AggregateIdentifier private String id;
   private boolean supprime;

   protected BeneficiaireAggregate() {}
   @CommandHandler public BeneficiaireAggregate(Creer c) {
     if (!Regles.nonVide(c.id()) || !Regles.nonVide(c.nom()) || !Regles.nonVide(c.prenom()) || c.type()==null) throw new IllegalArgumentException("Informations du bénéficiaire obligatoires");
     if (!verifierRib(c.rib())) throw new IllegalArgumentException("RIB invalide");
     apply(new Cree(c.id(),c.nom(),c.prenom(),c.rib(),c.type()));
   }
   @EventSourcingHandler public void on(Cree e) { id=e.id();   }
   @CommandHandler public void handle(Modifier c) {
     if(supprime) throw new IllegalArgumentException("Bénéficiaire supprimé");
     if(!Regles.nonVide(c.nom()) || !Regles.nonVide(c.prenom()) || c.type()==null || !verifierRib(c.rib())) throw new IllegalArgumentException("Informations du bénéficiaire invalides");
     apply(new Modifie(id,c.nom(),c.prenom(),c.rib(),c.type()));
   }
   @CommandHandler public void handle(Supprimer c) {
     if(supprime) throw new IllegalArgumentException("Bénéficiaire déjà supprimé");
     apply(new Supprime(id));
   }
   @EventSourcingHandler public void on(Modifie e) { id=e.id(); }
   @EventSourcingHandler public void on(Supprime e) { supprime=true; }
   private boolean verifierRib(String rib) { return Regles.ribValide(rib); }
 }