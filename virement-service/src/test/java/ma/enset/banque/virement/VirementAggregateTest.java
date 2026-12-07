package ma.enset.banque.virement;
 import org.axonframework.test.aggregate.AggregateTestFixture;
 import org.junit.jupiter.api.*;
 import java.math.BigDecimal;
 import java.time.Instant;
 import static ma.enset.banque.virement.Messages.*;
 class VirementAggregateTest {
   private AggregateTestFixture<VirementAggregate> f;
   private final Instant date=Instant.parse("2026-12-07T08:00:00Z");
   private Creer cmd(String montant) {return new Creer("v1","b1","123456789012345678901234",new BigDecimal(montant),"Test",date,TypeVirement.NORMAL);}
   private Cree event(Etat etat) {return new Cree("v1","b1","123456789012345678901234",new BigDecimal("200"),"Test",date,TypeVirement.NORMAL,etat);}
   @BeforeEach void init() { f=new AggregateTestFixture<>(VirementAggregate.class); }
   @Test void creation() {f.givenNoPriorActivity().when(cmd("200")).expectSuccessfulHandlerExecution().expectEvents(event(Etat.PENDING));}
   @Test void limite() {f.givenNoPriorActivity().when(cmd("100")).expectException(IllegalArgumentException.class).expectNoEvents();}
   @Test void insuffisant() {f.givenNoPriorActivity().when(cmd("10001")).expectException(IllegalArgumentException.class).expectNoEvents();}
   @Test void execution() {f.given(event(Etat.PENDING)).when(new ChangerEtat("v1",Etat.EXECUTED)).expectEvents(new EtatChange("v1",Etat.EXECUTED));}
   @Test void rejet() {f.given(event(Etat.PENDING)).when(new ChangerEtat("v1",Etat.REJECTED)).expectEvents(new EtatChange("v1",Etat.REJECTED));}
   @Test void annulation() {f.given(event(Etat.PENDING)).when(new ChangerEtat("v1",Etat.CANCELED)).expectEvents(new EtatChange("v1",Etat.CANCELED));}
   @Test void interdit() {f.given(event(Etat.EXECUTED)).when(new ChangerEtat("v1",Etat.CANCELED)).expectException(IllegalArgumentException.class).expectNoEvents();}
 }