package ma.enset.banque.beneficiaire;
import jakarta.persistence.*;
 import java.math.BigDecimal;
 import java.time.Instant;
 import static ma.enset.banque.beneficiaire.Messages.*;
 @Entity @Table(name="beneficiaires")
 public class BeneficiaireEntity {
  @Id String id;
 String nom;
 String prenom;
 String rib;
 @Enumerated(EnumType.STRING) TypePersonne type;
 protected BeneficiaireEntity() {}
 public BeneficiaireEntity(Cree e) { id=e.id();nom=e.nom();prenom=e.prenom();rib=e.rib();type=e.type(); }
 public Vue vue() { return new Vue(id,nom,prenom,rib,type); }
 }