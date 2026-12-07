package ma.enset.banque.virement;
import org.axonframework.modelling.command.TargetAggregateIdentifier;
 import java.math.BigDecimal;
 import java.time.Instant;
 public final class Messages {
   private Messages() {}
   public enum TypeVirement { NORMAL, INSTANTANE } public enum Etat { PENDING, EXECUTED, REJECTED, CANCELED }
   public record Creer(@TargetAggregateIdentifier String id, String beneficiaireId, String ribCompteDebite, BigDecimal montant, String description, Instant date, TypeVirement type) {}
   public record Cree(String id, String beneficiaireId, String ribCompteDebite, BigDecimal montant, String description, Instant date, TypeVirement type, Etat etat) {}
   public record Vue(String id, String beneficiaireId, String ribCompteDebite, BigDecimal montant, String description, Instant date, TypeVirement type, Etat etat) {}
   public record Lister() {} public record ListeVues(java.util.List<Vue> elements) {}
   public record ParId(String id) {}
   public record ChangerEtat(@TargetAggregateIdentifier String id, Etat etat) {} public record EtatChange(String id, Etat etat) {}
 }