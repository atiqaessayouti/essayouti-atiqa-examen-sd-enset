package ma.enset.banque.beneficiaire;
import org.axonframework.modelling.command.TargetAggregateIdentifier;
 import java.math.BigDecimal;
 import java.time.Instant;
 public final class Messages {
   private Messages() {}
   public enum TypePersonne { PHYSIQUE, MORALE }
   public record Creer(@TargetAggregateIdentifier String id, String nom, String prenom, String rib, TypePersonne type) {}
   public record Cree(String id, String nom, String prenom, String rib, TypePersonne type) {}
   public record Vue(String id, String nom, String prenom, String rib, TypePersonne type) {}
   public record Modifier(@TargetAggregateIdentifier String id, String nom, String prenom, String rib, TypePersonne type) {}
   public record Modifie(String id, String nom, String prenom, String rib, TypePersonne type) {}
   public record Supprimer(@TargetAggregateIdentifier String id) {}
   public record Supprime(String id) {}
   public record Lister() {} public record ListeVues(java.util.List<Vue> elements) {}
   public record ParId(String id) {}

 }