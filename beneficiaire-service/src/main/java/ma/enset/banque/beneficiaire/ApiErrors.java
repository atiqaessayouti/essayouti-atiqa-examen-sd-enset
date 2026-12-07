package ma.enset.banque.beneficiaire;
import java.util.Map;
 import java.util.concurrent.*;
 import org.springframework.http.*;
 import org.springframework.web.bind.annotation.*;
 import org.axonframework.commandhandling.CommandExecutionException;
 import org.axonframework.commandhandling.NoHandlerForCommandException;
 import org.axonframework.modelling.command.AggregateNotFoundException;
 @RestControllerAdvice
 public class ApiErrors {
   @ExceptionHandler({CompletionException.class,IllegalArgumentException.class,CommandExecutionException.class})
   ResponseEntity<Map<String,String>> error(Exception e) {
     Throwable t=e; while(t.getCause()!=null && t.getCause()!=t) t=t.getCause();
     String msg=t.getMessage()==null?"Erreur de traitement":t.getMessage();
     HttpStatus status=t instanceof TimeoutException || t instanceof NoHandlerForCommandException?HttpStatus.SERVICE_UNAVAILABLE:t instanceof AggregateNotFoundException?HttpStatus.NOT_FOUND:t instanceof IllegalArgumentException || t instanceof CommandExecutionException?HttpStatus.BAD_REQUEST:HttpStatus.INTERNAL_SERVER_ERROR;
     // Axon distant encapsule les erreurs métier dans CommandExecutionException.
     for(Throwable x=e;x!=null;x=x.getCause()) if(x instanceof CommandExecutionException && status==HttpStatus.INTERNAL_SERVER_ERROR) status=HttpStatus.BAD_REQUEST;
     return ResponseEntity.status(status).body(Map.of("message",msg));
   }
 }