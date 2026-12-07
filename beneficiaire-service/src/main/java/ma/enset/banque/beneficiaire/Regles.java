package ma.enset.banque.beneficiaire;
import java.math.BigInteger;
 public final class Regles {
   private Regles() {}
   public static boolean ribValide(String rib) {
     return rib != null && rib.matches("[0-9]{24}") && !rib.equals("0".repeat(24)) && new BigInteger(rib).mod(BigInteger.valueOf(97)).signum()==0;
   }
   public static boolean nonVide(String s) { return s != null && !s.isBlank(); }
 }