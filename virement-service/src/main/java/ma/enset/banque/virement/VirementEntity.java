package ma.enset.banque.virement;
import jakarta.persistence.*;
 import java.math.BigDecimal;
 import java.time.Instant;
 import static ma.enset.banque.virement.Messages.*;
 @Entity @Table(name="virements")
 public class VirementEntity {
  @Id String id;
 String beneficiaireId;
 String ribCompteDebite;
 @Column(precision=19,scale=2) BigDecimal montant;
 String description;
 Instant date;
 @Enumerated(EnumType.STRING) TypeVirement type;
 @Enumerated(EnumType.STRING) Etat etat;
 protected VirementEntity() {}
 public VirementEntity(Cree e) { id=e.id();beneficiaireId=e.beneficiaireId();ribCompteDebite=e.ribCompteDebite();montant=e.montant();description=e.description();date=e.date();type=e.type();etat=e.etat(); }
 public Vue vue() { return new Vue(id,beneficiaireId,ribCompteDebite,montant,description,date,type,etat); }
 }