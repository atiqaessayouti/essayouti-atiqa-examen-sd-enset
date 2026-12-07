package ma.enset.banque.virement;
import java.math.BigDecimal;
 public final class Regles {
   private Regles() {}
   public static final BigDecimal SOLDE_SIMULE = new BigDecimal("10000.00");
   public static void verifierMontant(BigDecimal montant, BigDecimal solde) {
     if(montant==null || montant.compareTo(new BigDecimal("100"))<=0) throw new IllegalArgumentException("Montant strictement supérieur à 100 DH requis");
     if(montant.stripTrailingZeros().scale()>2) throw new IllegalArgumentException("Deux décimales maximum");
     if(montant.compareTo(solde)>0) throw new IllegalArgumentException("Solde insuffisant");
   }
   public static void verifierTransition(String actuel, String cible) {
     if(!"PENDING".equals(actuel) || !("EXECUTED".equals(cible)||"REJECTED".equals(cible)||"CANCELED".equals(cible))) throw new IllegalArgumentException("Transition d'état interdite");
   }
 }