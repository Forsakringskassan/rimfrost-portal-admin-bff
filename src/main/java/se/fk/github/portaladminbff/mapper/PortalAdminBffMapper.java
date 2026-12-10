package se.fk.github.portaladminbff.mapper;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import se.fk.github.portaladminbff.errorhandling.ClientRequestException;
import se.fk.github.portaladminbff.errorhandling.UpstreamResponseException;
import se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.Idtyp;
import se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.SorteringsordningResponse;
import se.fk.rimfrost.portal.admin.bff.jaxrsspec.controllers.generatedsource.model.HandlaggarId;
import se.fk.rimfrost.portal.admin.bff.jaxrsspec.controllers.generatedsource.model.OperativUppgift;
import se.fk.rimfrost.portal.admin.bff.jaxrsspec.controllers.generatedsource.model.Sorteringsordning;
import se.fk.rimfrost.portal.admin.bff.jaxrsspec.controllers.generatedsource.model.SorteringsordningPage;
import se.fk.rimfrost.portal.admin.bff.jaxrsspec.controllers.generatedsource.model.SorteringsordningSpec;
import se.fk.rimfrost.portal.admin.bff.jaxrsspec.controllers.generatedsource.model.UpdateUppgiftRequest;
import se.fk.rimfrost.portal.admin.bff.jaxrsspec.controllers.generatedsource.model.UppgiftPage;

@ApplicationScoped
public class PortalAdminBffMapper
{
   private static final Logger LOGGER = LoggerFactory.getLogger(PortalAdminBffMapper.class);

   @Inject
   SorteringsordningEntryMapper sorteringsordningEntryMapper;

   public UppgiftPage toUppgiftPage(
         se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.UppgiftPage oulUppgiftPage)
   {
      if (oulUppgiftPage == null || oulUppgiftPage.getItems() == null)
      {
         throw new UpstreamResponseException("Upstream returned invalid UppgiftPage response");
      }

      var uppgiftPage = new UppgiftPage();
      uppgiftPage.setTotal(oulUppgiftPage.getTotal());
      uppgiftPage.setOperativaUppgifter(oulUppgiftPage.getItems().stream().map(this::toOperativUppgift).toList());

      return uppgiftPage;
   }

   public SorteringsordningPage toSorteringsordningPage(
         se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.SorteringsordningPage oulSorteringsordningPage)
   {
      if (oulSorteringsordningPage == null || oulSorteringsordningPage.getItems() == null)
      {
         throw new UpstreamResponseException("Upstream returned invalid SorteringsordningPage response");
      }

      var sorteringsordningPage = new SorteringsordningPage();
      sorteringsordningPage.setTotal(oulSorteringsordningPage.getTotal());
      sorteringsordningPage.setItems(oulSorteringsordningPage.getItems().stream().map(this::toSorteringsordning).toList());

      return sorteringsordningPage;
   }

   public OperativUppgift toOperativUppgift(
         se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.OperativUppgift oulOperativUppgift)
   {
      if (oulOperativUppgift == null || oulOperativUppgift.getIndivider() == null)
      {
         throw new UpstreamResponseException("Upstream returned invalid OperativUppgift response");
      }

      OperativUppgift result = new OperativUppgift();
      result.setUppgiftId(oulOperativUppgift.getUppgiftId());
      result.setHandlaggningId(oulOperativUppgift.getHandlaggningId());
      result.setSkapad(oulOperativUppgift.getSkapad());
      result.setStatus(oulOperativUppgift.getStatus());
      if (oulOperativUppgift.getHandlaggarId() != null && oulOperativUppgift.getHandlaggarId().getTypId() == null)
      {
         LOGGER.warn("handlaggar_id without typId from OUL for uppgift {}", oulOperativUppgift.getUppgiftId());
      }
      result.setHandlaggarId(toHandlaggarId(oulOperativUppgift.getHandlaggarId()));
      result.setPlaneradTill(oulOperativUppgift.getPlaneradTill());
      result.setUtford(oulOperativUppgift.getUtford());
      result.setIndivider(oulOperativUppgift.getIndivider().stream().map(idtyp -> {
         if (idtyp == null)
         {
            throw new UpstreamResponseException("Upstream returned invalid individ list entry");
         }

         return this.toHandlaggarId(idtyp);
      }).toList());
      result.setRegel(oulOperativUppgift.getRegel());
      result.setBeskrivning(oulOperativUppgift.getBeskrivning());
      result.setVerksamhetslogik(oulOperativUppgift.getVerksamhetslogik());
      result.setRoll(oulOperativUppgift.getRoll());
      result.setUrl(oulOperativUppgift.getUrl());
      return result;
   }

   public se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.UpdateUppgiftRequest toUpdateUppgiftRequest(
         UpdateUppgiftRequest bffUpdateUppgiftRequest)
   {
      if (bffUpdateUppgiftRequest == null)
      {
         throw new ClientRequestException("FE sent invalid uppgift update request");
      }

      var updateUppgiftRequest = new se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.UpdateUppgiftRequest();
      updateUppgiftRequest.setHandlaggarId(toIdtyp(bffUpdateUppgiftRequest.getHandlaggarId()));

      return updateUppgiftRequest;
   }

   public Sorteringsordning toSorteringsordning(SorteringsordningResponse sorteringsordningResponse)
   {
      if (sorteringsordningResponse == null || sorteringsordningResponse.getEntries() == null)
      {
         throw new UpstreamResponseException("Upstream returned invalid sorteringsordning response");
      }

      var sorteringsordning = new Sorteringsordning();
      sorteringsordning.setId(sorteringsordningResponse.getId());
      sorteringsordning.setNamn(sorteringsordningResponse.getNamn());
      sorteringsordning.setSkapad(sorteringsordningResponse.getSkapad());
      sorteringsordning.setEntries(
            sorteringsordningResponse.getEntries().stream().map(sorteringsordningEntryMapper::toSorteringsordningEntry).toList());

      return sorteringsordning;
   }

   public se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.SorteringsordningSpec toSorteringsordningSpec(
         SorteringsordningSpec bffSorteringsordningSpec)
   {
      if (bffSorteringsordningSpec == null || bffSorteringsordningSpec.getEntries() == null)
      {
         throw new ClientRequestException("FE sent invalid sorteringsordning specification");
      }

      var sorteringsordningSpecification = new se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.SorteringsordningSpec();
      sorteringsordningSpecification.setNamn(bffSorteringsordningSpec.getNamn());
      sorteringsordningSpecification.setEntries(
            bffSorteringsordningSpec.getEntries().stream().map(sorteringsordningEntryMapper::toSorteringsordningEntry).toList());

      return sorteringsordningSpecification;
   }

   private HandlaggarId toHandlaggarId(Idtyp idtyp)
   {
      if (idtyp == null)
      {
         return null;
      }

      HandlaggarId handlaggarId = new HandlaggarId();
      handlaggarId.setTypId(idtyp.getTypId());
      handlaggarId.setVarde(idtyp.getVarde());

      return handlaggarId;
   }

   private Idtyp toIdtyp(HandlaggarId handlaggarId)
   {
      if (handlaggarId == null)
      {
         return null;
      }

      var idtyp = new Idtyp();
      idtyp.setTypId(handlaggarId.getTypId());
      idtyp.setVarde(handlaggarId.getVarde());

      return idtyp;
   }
}
