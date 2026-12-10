package se.fk.github.portaladminbff.errorhandling;

public class UpstreamResponseException extends RuntimeException
{
   public UpstreamResponseException(String message)
   {
      super(message);
   }
}
