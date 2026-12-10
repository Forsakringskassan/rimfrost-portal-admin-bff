package se.fk.github.portaladminbff.integration;

import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.client.ClientRequestContext;
import jakarta.ws.rs.client.ClientResponseContext;
import jakarta.ws.rs.client.ClientResponseFilter;
import jakarta.ws.rs.ext.Provider;

// fk-logging 0.3.0's LoggingContextClientResponseFilter NPEs when getHeaders() is null (no response, e.g.
// connection reset or read timeout), and that NPE replaces the original IOException. This filter runs first
// since it has a higher priority than the default USER priority assigned to LoggingContextClientResponseFilter
// (higher priority runs first for response filters) and turns the missing response into a ProcessingException.
@Provider
@Priority(Priorities.USER + 100)
public class MissingResponseClientFilter implements ClientResponseFilter
{
   @Override
   public void filter(ClientRequestContext requestContext, ClientResponseContext responseContext)
   {
      if (responseContext.getHeaders() == null)
      {
         throw new ProcessingException("No response from " + requestContext.getUri());
      }
   }
}
