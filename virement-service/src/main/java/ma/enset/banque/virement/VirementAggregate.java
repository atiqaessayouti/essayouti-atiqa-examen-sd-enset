package ma.enset.banque.virement;
import org.axonframework.spring.stereotype.Aggregate;
 import org.axonframework.commandhandling.CommandHandler;
 import org.axonframework.eventsourcing.EventSourcingHandler;
 import org.axonframework.modelling.command.AggregateIdentifier;
 import static org.axonframework.modelling.command.AggregateLifecycle.apply;
 import static ma.enset.banque.virement.Messages.*;
 @Aggregate
 public class VirementAggregate {
   @AggregateIdentifier private String id;
   private Etat etat;
   protected VirementAggregate() {}
   @CommandHandler public VirementAggregate(Creer c) {
     if(c.id()==null || c.beneficiaireId()==null || c.beneficiaireId().isBlank() || c.ribCompteDebite()==null || !c.ribCompteDebite().matches("[0-9]{24}") || c.type()==null || c.date()==null || c.description()==null) throw new IllegalArgumentException("Informations du virement invalides");
     Regles.verifierMontant(c.montant(),verifierSolde(c.ribCompteDebite()));
     apply(new Cree(c.id(),c.beneficiaireId(),c.ribCompteDebite(),c.montant(),c.description(),c.date(),c.type(),Etat.PENDING));
   }
   @EventSourcingHandler public void on(Cree e) { id=e.id(); etat=e.etat(); }
   private java.math.BigDecimal verifierSolde(String rib) { return Regles.SOLDE_SIMULE; }
   @CommandHandler public void handle(ChangerEtat c) { Regles.verifierTransition(etat.name(), c.etat()==null?null:c.etat().name()); apply(new EtatChange(id,c.etat())); }
   @EventSourcingHandler public void on(EtatChange e) { etat=e.etat(); }
 }