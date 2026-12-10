package se.fk.github.portaladminbff;

import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.resteasy.reactive.ResponseStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import se.fk.github.portaladminbff.mapper.PortalAdminBffMapper;
import se.fk.rimfrost.portal.admin.bff.jaxrsspec.controllers.generatedsource.PortalAdminBffControllerApi;
import se.fk.rimfrost.portal.admin.bff.jaxrsspec.controllers.generatedsource.model.HandlaggarId;
import se.fk.rimfrost.portal.admin.bff.jaxrsspec.controllers.generatedsource.model.Handlaggare;
import se.fk.rimfrost.portal.admin.bff.jaxrsspec.controllers.generatedsource.model.HandlaggareResponse;
import se.fk.rimfrost.portal.admin.bff.jaxrsspec.controllers.generatedsource.model.OperativUppgift;
import se.fk.rimfrost.portal.admin.bff.jaxrsspec.controllers.generatedsource.model.Sorteringsordning;
import se.fk.rimfrost.portal.admin.bff.jaxrsspec.controllers.generatedsource.model.SorteringsordningPage;
import se.fk.rimfrost.portal.admin.bff.jaxrsspec.controllers.generatedsource.model.SorteringsordningSpec;
import se.fk.rimfrost.portal.admin.bff.jaxrsspec.controllers.generatedsource.model.UpdateUppgiftRequest;
import se.fk.rimfrost.portal.admin.bff.jaxrsspec.controllers.generatedsource.model.UppgiftPage;

import java.util.List;
import java.util.UUID;

public class PortalAdminBffController implements PortalAdminBffControllerApi
{

   private static final Logger LOGGER = LoggerFactory.getLogger(PortalAdminBffController.class);

   @Inject
   @RestClient
   se.fk.github.portaladminbff.integration.OulManagementClient oulManagementClient;

   @Inject
   PortalAdminBffMapper mapper;

   @ConfigProperty(name = "portal.admin.tasks.limit", defaultValue = "500")
   int tasksLimit;

   @Override
   public @Valid HandlaggareResponse getHandlaggare()
   {
      LOGGER.debug("GET /admin/handlaggare");

      // Hårdkodad testdata, samma identiteter som rimfrost-portal-bff:s motsvarande mock-lista
      // (PBFF-FR-02.3) -- typId matchar rimfrost-service-team/rimfrost-service-sid:s kända
      // testidentitet, så SID-behörighetskontroller ger meningsfulla utfall för dessa tre.
      String kandTypId = "116759e4-18fd-4209-849c-90abbd257d22";

      HandlaggarId id1 = new HandlaggarId();
      id1.setTypId(kandTypId);
      id1.setVarde("111111111");

      HandlaggarId id2 = new HandlaggarId();
      id2.setTypId(kandTypId);
      id2.setVarde("222222222");

      HandlaggarId id3 = new HandlaggarId();
      id3.setTypId(kandTypId);
      id3.setVarde("333333333");

      Handlaggare h1 = new Handlaggare();
      h1.setHandlaggarId(id1);
      h1.setFornamn("Lisa");
      h1.setEfternamn("Tass");

      Handlaggare h2 = new Handlaggare();
      h2.setHandlaggarId(id2);
      h2.setFornamn("Karl");
      h2.setEfternamn("von Dobermann");

      Handlaggare h3 = new Handlaggare();
      h3.setHandlaggarId(id3);
      h3.setFornamn("Åsa");
      h3.setEfternamn("Ormsäter");

      HandlaggareResponse response = new HandlaggareResponse();
      response.setHandlaggare(List.of(h1, h2, h3));

      return response;
   }

   @Override
   public @Valid UppgiftPage getAllTasks()
   {
      LOGGER.debug("GET /admin/tasks");
      return mapper.toUppgiftPage(oulManagementClient.getUppgifter(tasksLimit, 0));
   }

   @Override
   public @Valid SorteringsordningPage getSorteringsordningar(Integer limit, Integer offset)
   {
      LOGGER.debug("GET /admin/sorteringsordning limit={} offset={}", limit, offset);
      return mapper.toSorteringsordningPage(oulManagementClient.getSorteringsordningar(limit, offset));
   }

   @Consumes(MediaType.WILDCARD)
   @Override
   public @Valid OperativUppgift unassignUppgift(UUID uppgiftId)
   {
      LOGGER.debug("POST /admin/tasks/{}/unassign", uppgiftId);
      return mapper.toOperativUppgift(oulManagementClient.unassignUppgift(uppgiftId));
   }

   @Override
   public @Valid OperativUppgift updateUppgift(UUID uppgiftId, UpdateUppgiftRequest request)
   {
      LOGGER.debug("PATCH /admin/tasks/{}", uppgiftId);
      return mapper.toOperativUppgift(oulManagementClient.patchUppgift(uppgiftId, mapper.toUpdateUppgiftRequest(request)));
   }

   @POST
   @Path("/sorteringsordning")
   @Consumes(
   {
         "application/json"
   })
   @Produces(
   {
         "application/json"
   })
   @ResponseStatus(201)
   @Override
   public @Valid Sorteringsordning createSorteringsordning(SorteringsordningSpec spec)
   {
      LOGGER.debug("POST /admin/sorteringsordning");
      return mapper.toSorteringsordning(oulManagementClient.createSorteringsordning(mapper.toSorteringsordningSpec(spec)));
   }

   @Override
   public @Valid Sorteringsordning getSorteringsordning(UUID id)
   {
      LOGGER.debug("GET /admin/sorteringsordning/{}", id);
      return mapper.toSorteringsordning(oulManagementClient.getSorteringsordning(id));
   }

   @Override
   public @Valid UppgiftPage previewSorteringsordning(Integer limit, SorteringsordningSpec spec, Integer offset)
   {
      LOGGER.debug("POST /admin/sorteringsordning/preview limit={} offset={}", limit, offset);
      return mapper
            .toUppgiftPage(oulManagementClient.previewSorteringsordning(limit, offset, mapper.toSorteringsordningSpec(spec)));
   }

   @Override
   public void deleteSorteringsordning(UUID id)
   {
      LOGGER.debug("DELETE /admin/sorteringsordning/{}", id);
      oulManagementClient.deleteSorteringsordning(id);
   }

   @Override
   public @Valid Sorteringsordning updateSorteringsordning(UUID id, SorteringsordningSpec spec)
   {
      LOGGER.debug("PUT /admin/sorteringsordning/{}", id);
      return mapper.toSorteringsordning(oulManagementClient.updateSorteringsordning(id, mapper.toSorteringsordningSpec(spec)));
   }

   @Override
   public void setAktivSorteringsordning(UUID id)
   {
      LOGGER.debug("PUT /admin/sorteringsordning/{}/aktiv", id);
      oulManagementClient.setAktivSorteringsordning(id);
   }

   @Override
   public @Valid Sorteringsordning getAktivSorteringsordning()
   {
      LOGGER.debug("GET /admin/sorteringsordning/aktiv");
      return mapper.toSorteringsordning(oulManagementClient.getAktivSorteringsordning());
   }

}
