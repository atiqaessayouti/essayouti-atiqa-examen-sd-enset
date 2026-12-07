package ma.enset.banque.beneficiaire;
 import org.axonframework.test.aggregate.AggregateTestFixture;
 import org.junit.jupiter.api.*;
 import static ma.enset.banque.beneficiaire.Messages.*;
 class BeneficiaireAggregateTest {
   private AggregateTestFixture<BeneficiaireAggregate> f;
   @BeforeEach void init() { f=new AggregateTestFixture<>(BeneficiaireAggregate.class); }
   @Test void valide() { String rib="123456789012345678901234"; f.givenNoPriorActivity().when(new Creer("b1","Nom","Prenom",rib,TypePersonne.PHYSIQUE)).expectSuccessfulHandlerExecution().expectEvents(new Cree("b1","Nom","Prenom",rib,TypePersonne.PHYSIQUE)); }
   @Test void ribInvalide() {f.givenNoPriorActivity().when(new Creer("b1","Nom","Prenom","123",TypePersonne.PHYSIQUE)).expectException(IllegalArgumentException.class).expectNoEvents();}
   private Cree initial() {return new Cree("b1","Nom","Prenom","123456789012345678901234",TypePersonne.PHYSIQUE);}
   @Test void modifier() {f.given(initial()).when(new Modifier("b1","Autre","Prenom","123456789012345678901234",TypePersonne.MORALE)).expectEvents(new Modifie("b1","Autre","Prenom","123456789012345678901234",TypePersonne.MORALE));}
   @Test void supprimer() {f.given(initial()).when(new Supprimer("b1")).expectEvents(new Supprime("b1"));}
 }
