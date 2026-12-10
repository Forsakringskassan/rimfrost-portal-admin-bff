package se.fk.github.portaladminbff.errorhandling;

public class ClientRequestException extends RuntimeException
{
   public ClientRequestException(String message)
   {
      super(message);
   }
}
