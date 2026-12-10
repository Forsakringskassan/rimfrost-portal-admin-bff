package se.fk.github.portaladminbff.errorhandling;

import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import io.vertx.core.http.HttpClosedException;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.ElementKind;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import org.jboss.resteasy.reactive.ClientWebApplicationException;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.stream.StreamSupport;

@ApplicationScoped
public class GlobalExceptionMapper
{
   private static final Logger LOGGER = LoggerFactory.getLogger(GlobalExceptionMapper.class);

   @ServerExceptionMapper
   public Response handleClientWebApplicationException(ClientWebApplicationException e)
   {
      int status = e.getResponse().getStatus();

      if (status < 400)
      {
         LOGGER.error("Upstream returned unreadable response status={}", status, e);
         return Response.status(502).entity(new ErrorResponse("Upstream response error")).build();
      }

      if (status < 500)
      {
         LOGGER.warn("Upstream error status={}", e.getResponse().getStatus());
      }
      else
      {
         LOGGER.error("Upstream error status={}", e.getResponse().getStatus(), e);
      }

      return Response.status(status)
            .entity(new ErrorResponse("Upstream error")).build();
   }

   @ServerExceptionMapper
   public Response handleWebApplicationException(WebApplicationException e)
   {
      var errorResponseMessage = e.getResponse().getStatus() >= 500 ? "Internal Server Error" : "Bad Request";
      var responseStatus = Response.Status.fromStatusCode(e.getResponse().getStatus());

      if (responseStatus != null)
      {
         errorResponseMessage = responseStatus.getReasonPhrase();
      }

      LOGGER.warn("Request failed with status={}", e.getResponse().getStatus(), e);
      return Response.status(e.getResponse().getStatus())
            .entity(new ErrorResponse(errorResponseMessage)).build();
   }

   // Jackson binding errors (missing required property, unknown discriminator, wrong type).
   // Must be this exact type to take precedence over Quarkus' BuiltinMismatchedInputExceptionMapper.
   @ServerExceptionMapper
   public Response handleMismatchedInputException(MismatchedInputException e)
   {
      return Response.status(400).entity(new ErrorResponse("Bad Request")).build();
   }

   // MicroProfile REST Client spec: transport-level errors throw ProcessingException
   @ServerExceptionMapper
   public Response handleProcessingException(ProcessingException e)
   {
      LOGGER.error("Backend unreachable", e);
      return Response.status(502).entity(new ErrorResponse("Upstream unavailable")).build();
   }

   // hibernate-validator throws ConstraintViolationException on bad input
   @ServerExceptionMapper
   public Response handleConstraintViolationException(ConstraintViolationException e)
   {
      boolean returnValueViolation = e.getConstraintViolations().stream()
            .flatMap(v -> StreamSupport.stream(v.getPropertyPath().spliterator(), false))
            .anyMatch(node -> node.getKind() == ElementKind.RETURN_VALUE);
      if (returnValueViolation)
      {
         LOGGER.error("Upstream response violates BFF contract: {}", e.getMessage());
         return Response.status(502).entity(new ErrorResponse("Upstream response error")).build();
      }
      return Response.status(400).entity(new ErrorResponse("Bad Request")).build();
   }

   @ServerExceptionMapper
   public Response handleClientRequestException(ClientRequestException e)
   {
      return Response.status(400).entity(new ErrorResponse("Bad Request")).build();
   }

   @ServerExceptionMapper
   public Response handleUpstreamResponseException(UpstreamResponseException e)
   {
      LOGGER.error("Upstream response error", e);
      return Response.status(502).entity(new ErrorResponse("Upstream response error")).build();
   }

   // Vert.x raises HttpClosedException (a RuntimeException, not an IOException) when OUL closes
   // the connection after the headers have been sent.
   @ServerExceptionMapper
   public Response handleHttpClosedException(HttpClosedException e)
   {
      LOGGER.error("Backend unreachable", e);
      return Response.status(502).entity(new ErrorResponse("Upstream unavailable")).build();
   }

   @ServerExceptionMapper
   public Response handleException(Exception e)
   {
      LOGGER.error("Internal error", e);
      return Response.status(500).entity(new ErrorResponse("Internal Server Error")).build();
   }
}
