package se.fk.github.portaladminbff.integration;

import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.OperativUppgift;
import se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.SorteringsordningPage;
import se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.SorteringsordningResponse;
import se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.SorteringsordningSpec;
import se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.UpdateUppgiftRequest;
import se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.UppgiftPage;

import java.util.UUID;

@RegisterRestClient(configKey = "oul-management")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface OulManagementClient
{
   @GET
   @Path("/uppgifter")
   UppgiftPage getUppgifter(
         @QueryParam("limit") int limit,
         @QueryParam("offset") int offset);

   @GET
   @Path("/sorteringsordning")
   SorteringsordningPage getSorteringsordningar(
         @QueryParam("limit") int limit,
         @QueryParam("offset") int offset);

   @POST
   @Path("/sorteringsordning")
   SorteringsordningResponse createSorteringsordning(SorteringsordningSpec spec);

   @GET
   @Path("/sorteringsordning/aktiv")
   SorteringsordningResponse getAktivSorteringsordning();

   @GET
   @Path("/sorteringsordning/{id}")
   SorteringsordningResponse getSorteringsordning(@PathParam("id") UUID id);

   @PATCH
   @Path("/uppgifter/{id}")
   OperativUppgift patchUppgift(
         @PathParam("id") UUID id,
         UpdateUppgiftRequest request);

   @PUT
   @Path("/sorteringsordning/{id}/aktiv")
   void setAktivSorteringsordning(@PathParam("id") UUID id);

   @PUT
   @Path("/sorteringsordning/{id}")
   SorteringsordningResponse updateSorteringsordning(
         @PathParam("id") UUID id,
         SorteringsordningSpec spec);

   @DELETE
   @Path("/sorteringsordning/{id}")
   void deleteSorteringsordning(@PathParam("id") UUID id);

   @POST
   @Path("/uppgifter/{id}/unassign")
   OperativUppgift unassignUppgift(@PathParam("id") UUID id);

   @POST
   @Path("/sorteringsordning/preview")
   UppgiftPage previewSorteringsordning(
         @QueryParam("limit") int limit,
         @QueryParam("offset") int offset,
         SorteringsordningSpec spec);
}
