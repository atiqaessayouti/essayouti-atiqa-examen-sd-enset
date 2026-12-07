import java.math.BigDecimal;
public class ReglesSmoke {
  static int n;
  static void check(String label, boolean ok){if(!ok)throw new AssertionError(label);System.out.println("PASS | "+label);n++;}
  static boolean refus(Runnable r){try{r.run();return false;}catch(IllegalArgumentException e){return true;}}
  static void montant(String v){ma.enset.banque.virement.Regles.verifierMontant(new BigDecimal(v),ma.enset.banque.virement.Regles.SOLDE_SIMULE);}
  static void etat(String a,String b){ma.enset.banque.virement.Regles.verifierTransition(a,b);}
  public static void main(String[] args){
    check("RIB valide (24 chiffres et modulo 97)",ma.enset.banque.beneficiaire.Regles.ribValide("123456789012345678901234"));
    check("RIB trop court refuse",!ma.enset.banque.beneficiaire.Regles.ribValide("123"));
    check("Cle RIB incorrecte refusee",!ma.enset.banque.beneficiaire.Regles.ribValide("123456789012345678901235"));
    check("RIB nul refuse",!ma.enset.banque.beneficiaire.Regles.ribValide(null));
    check("Montant 100 DH refuse",refus(()->montant("100")));
    check("Montant 100.01 DH accepte",!refus(()->montant("100.01")));
    check("Montant 200 DH accepte",!refus(()->montant("200")));
    check("Montant egal au solde accepte",!refus(()->montant("10000")));
    check("Solde insuffisant refuse",refus(()->montant("10000.01")));
    check("PENDING -> EXECUTED",!refus(()->etat("PENDING","EXECUTED")));
    check("PENDING -> REJECTED",!refus(()->etat("PENDING","REJECTED")));
    check("PENDING -> CANCELED",!refus(()->etat("PENDING","CANCELED")));
    check("EXECUTED -> CANCELED interdit",refus(()->etat("EXECUTED","CANCELED")));
    check("PENDING -> PENDING interdit",refus(()->etat("PENDING","PENDING")));
    System.out.println("RESULTAT : "+n+"/"+n+" tests de regles metier reussis.");
  }
}
