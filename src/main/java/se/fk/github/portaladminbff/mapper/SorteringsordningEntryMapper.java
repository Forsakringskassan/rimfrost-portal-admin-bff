package se.fk.github.portaladminbff.mapper;

import jakarta.enterprise.context.ApplicationScoped;
import se.fk.github.portaladminbff.errorhandling.ClientRequestException;
import se.fk.github.portaladminbff.errorhandling.UpstreamResponseException;
import se.fk.rimfrost.portal.admin.bff.jaxrsspec.controllers.generatedsource.model.Constraint;
import se.fk.rimfrost.portal.admin.bff.jaxrsspec.controllers.generatedsource.model.ConstraintBetween;
import se.fk.rimfrost.portal.admin.bff.jaxrsspec.controllers.generatedsource.model.ConstraintContains;
import se.fk.rimfrost.portal.admin.bff.jaxrsspec.controllers.generatedsource.model.ConstraintEq;
import se.fk.rimfrost.portal.admin.bff.jaxrsspec.controllers.generatedsource.model.ConstraintOffsetToNow;
import se.fk.rimfrost.portal.admin.bff.jaxrsspec.controllers.generatedsource.model.SortBy;
import se.fk.rimfrost.portal.admin.bff.jaxrsspec.controllers.generatedsource.model.SorteringsordningEntry;
import se.fk.rimfrost.portal.admin.bff.jaxrsspec.controllers.generatedsource.model.SorteringsordningField;
import se.fk.rimfrost.portal.admin.bff.jaxrsspec.controllers.generatedsource.model.SorteringsordningFieldDate;
import se.fk.rimfrost.portal.admin.bff.jaxrsspec.controllers.generatedsource.model.SorteringsordningFieldEq;
import se.fk.rimfrost.portal.admin.bff.jaxrsspec.controllers.generatedsource.model.SorteringsordningFieldString;

@ApplicationScoped
public class SorteringsordningEntryMapper
{
   public SorteringsordningEntry toSorteringsordningEntry(
         se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.SorteringsordningEntry oulSorteringsordningEntry)
   {
      if (oulSorteringsordningEntry == null)
      {
         throw new UpstreamResponseException("Upstream returned invalid sorteringsordning entry");
      }

      var sorteringsordningEntry = new SorteringsordningEntry();
      sorteringsordningEntry.setConstraints(oulSorteringsordningEntry.getConstraints() != null
            ? oulSorteringsordningEntry.getConstraints().stream().map(this::toConstraint).toList()
            : null);
      sorteringsordningEntry.setSortBy(toSortBy(oulSorteringsordningEntry.getSortBy()));

      return sorteringsordningEntry;
   }

   public se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.SorteringsordningEntry toSorteringsordningEntry(
         SorteringsordningEntry bffSorteringsordningEntry)
   {
      if (bffSorteringsordningEntry == null)
      {
         throw new ClientRequestException("FE sent invalid sorteringsordning entry");
      }

      var sorteringsordningEntry = new se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.SorteringsordningEntry();
      sorteringsordningEntry.setSortBy(toSortBy(bffSorteringsordningEntry.getSortBy()));
      sorteringsordningEntry.setConstraints(bffSorteringsordningEntry.getConstraints() != null
            ? bffSorteringsordningEntry.getConstraints().stream().map(this::toConstraint).toList()
            : null);

      return sorteringsordningEntry;
   }

   private Constraint toConstraint(
         se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.Constraint oulConstraint)
   {
      if(oulConstraint==null){throw new UpstreamResponseException("Upstream returned invalid sorteringsordning constraint");}

      return switch(oulConstraint){case se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.ConstraintEq c->toConstraintEq(c);case se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.ConstraintBetween c->toConstraintBetween(c);case se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.ConstraintContains c->toConstraintContains(c);case se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.ConstraintOffsetToNow c->toConstraintOffsetToNow(c);default->throw new UpstreamResponseException("Unsupported constraint type: "+oulConstraint.getClass().getCanonicalName());};
   }

   private se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.Constraint toConstraint(
         Constraint bffConstraint)
   {
      if(bffConstraint==null){throw new ClientRequestException("FE sent invalid sorteringsordning constraint");}

      return switch(bffConstraint){case ConstraintEq c->toConstraintEq(c);case ConstraintBetween c->toConstraintBetween(c);case ConstraintContains c->toConstraintContains(c);case ConstraintOffsetToNow c->toConstraintOffsetToNow(c);default->throw new ClientRequestException("Unsupported constraint type: "+bffConstraint.getClass().getCanonicalName());};
   }

   private ConstraintEq toConstraintEq(
         se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.ConstraintEq oulConstraintEq)
   {
      if (oulConstraintEq == null)
      {
         throw new UpstreamResponseException("Upstream returned invalid constraint");
      }

      var constraint = new ConstraintEq();
      constraint.setField(toSorteringsordningField(oulConstraintEq.getField()));
      constraint.setOperator(toOperatorEnum(oulConstraintEq.getOperator()));
      constraint.setValue(oulConstraintEq.getValue());

      return constraint;
   }

   private se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.ConstraintEq toConstraintEq(
         ConstraintEq bffConstraintEq)
   {
      if (bffConstraintEq == null)
      {
         throw new ClientRequestException("FE sent invalid constraint");
      }

      var constraint = new se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.ConstraintEq();
      constraint.setField(toSorteringsordningField(bffConstraintEq.getField()));
      constraint.setOperator(toOperatorEnum(bffConstraintEq.getOperator()));
      constraint.setValue(bffConstraintEq.getValue());

      return constraint;
   }

   private ConstraintBetween toConstraintBetween(
         se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.ConstraintBetween oulConstraintBetween)
   {
      if (oulConstraintBetween == null)
      {
         throw new UpstreamResponseException("Upstream returned invalid constraint");
      }

      var constraint = new ConstraintBetween();
      constraint.setField(toSorteringsordningField(oulConstraintBetween.getField()));
      constraint.setOperator(toOperatorEnum(oulConstraintBetween.getOperator()));
      constraint.setFrom(oulConstraintBetween.getFrom());
      constraint.setTo(oulConstraintBetween.getTo());

      return constraint;
   }

   private se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.ConstraintBetween toConstraintBetween(
         ConstraintBetween bffConstraintBetween)
   {
      if (bffConstraintBetween == null)
      {
         throw new ClientRequestException("FE sent invalid constraint");
      }

      var constraint = new se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.ConstraintBetween();
      constraint.setField(toSorteringsordningField(bffConstraintBetween.getField()));
      constraint.setOperator(toOperatorEnum(bffConstraintBetween.getOperator()));
      constraint.setFrom(bffConstraintBetween.getFrom());
      constraint.setTo(bffConstraintBetween.getTo());

      return constraint;
   }

   private ConstraintContains toConstraintContains(
         se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.ConstraintContains oulConstraintContains)
   {
      if (oulConstraintContains == null)
      {
         throw new UpstreamResponseException("Upstream returned invalid constraint");
      }

      var constraint = new ConstraintContains();
      constraint.setField(toSorteringsordningField(oulConstraintContains.getField()));
      constraint.setOperator(toOperatorEnum(oulConstraintContains.getOperator()));
      constraint.setValue(oulConstraintContains.getValue());

      return constraint;
   }

   private se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.ConstraintContains toConstraintContains(
         ConstraintContains bffConstraintContains)
   {
      if (bffConstraintContains == null)
      {
         throw new ClientRequestException("FE sent invalid constraint");
      }

      var constraint = new se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.ConstraintContains();
      constraint.setField(toSorteringsordningField(bffConstraintContains.getField()));
      constraint.setOperator(toOperatorEnum(bffConstraintContains.getOperator()));
      constraint.setValue(bffConstraintContains.getValue());

      return constraint;
   }

   private ConstraintOffsetToNow toConstraintOffsetToNow(
         se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.ConstraintOffsetToNow oulConstraintOffsetToNow)
   {
      if (oulConstraintOffsetToNow == null)
      {
         throw new UpstreamResponseException("Upstream returned invalid constraint");
      }

      var constraint = new ConstraintOffsetToNow();
      constraint.setField(toSorteringsordningField(oulConstraintOffsetToNow.getField()));
      constraint.setOperator(toOperatorEnum(oulConstraintOffsetToNow.getOperator()));
      constraint.setOffset(oulConstraintOffsetToNow.getOffset());

      return constraint;
   }

   private se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.ConstraintOffsetToNow toConstraintOffsetToNow(
         ConstraintOffsetToNow bffConstraintOffsetToNow)
   {
      if (bffConstraintOffsetToNow == null)
      {
         throw new ClientRequestException("FE sent invalid constraint");
      }

      var constraint = new se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.ConstraintOffsetToNow();
      constraint.setField(toSorteringsordningField(bffConstraintOffsetToNow.getField()));
      constraint.setOperator(toOperatorEnum(bffConstraintOffsetToNow.getOperator()));
      constraint.setOffset(bffConstraintOffsetToNow.getOffset());

      return constraint;
   }

   private SorteringsordningFieldEq toSorteringsordningField(se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.SorteringsordningFieldEq oulSorteringsordningFieldEq)
    {
        if (oulSorteringsordningFieldEq == null)
        {
            throw new UpstreamResponseException("Upstream returned invalid sorteringsordning field eq");
        }

        return switch(oulSorteringsordningFieldEq) {
            case BESKRIVNING -> SorteringsordningFieldEq.BESKRIVNING;
            case REGEL -> SorteringsordningFieldEq.REGEL;
            case ROLL -> SorteringsordningFieldEq.ROLL;
            case STATUS -> SorteringsordningFieldEq.STATUS;
            case UPPGIFT_ID -> SorteringsordningFieldEq.UPPGIFT_ID;
            case VERKSAMHETSLOGIK -> SorteringsordningFieldEq.VERKSAMHETSLOGIK;
        };
    }

   private se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.SorteringsordningFieldEq toSorteringsordningField(SorteringsordningFieldEq bffSorteringsordningFieldEq)
    {
        if (bffSorteringsordningFieldEq == null)
        {
            throw new ClientRequestException("FE sent invalid sorteringsordning field eq");
        }

        return switch(bffSorteringsordningFieldEq) {
            case BESKRIVNING -> se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.SorteringsordningFieldEq.BESKRIVNING;
            case REGEL -> se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.SorteringsordningFieldEq.REGEL;
            case ROLL -> se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.SorteringsordningFieldEq.ROLL;
            case STATUS -> se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.SorteringsordningFieldEq.STATUS;
            case UPPGIFT_ID -> se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.SorteringsordningFieldEq.UPPGIFT_ID;
            case VERKSAMHETSLOGIK -> se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.SorteringsordningFieldEq.VERKSAMHETSLOGIK;
        };
    }

   private SorteringsordningFieldDate toSorteringsordningField(se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.SorteringsordningFieldDate oulSorteringsordningFieldDate)
    {
        if (oulSorteringsordningFieldDate == null)
        {
            throw new UpstreamResponseException("Upstream returned invalid sorteringsordning field date");
        }

        return switch(oulSorteringsordningFieldDate) {
            case SKAPAD -> SorteringsordningFieldDate.SKAPAD;
            case PLANERAD_TILL -> SorteringsordningFieldDate.PLANERAD_TILL;
        };
    }

   private se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.SorteringsordningFieldDate toSorteringsordningField(SorteringsordningFieldDate bffSorteringsordningFieldDate)
    {
        if (bffSorteringsordningFieldDate == null)
        {
            throw new ClientRequestException("FE sent invalid sorteringsordning field date");
        }

        return switch (bffSorteringsordningFieldDate) {
            case SKAPAD -> se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.SorteringsordningFieldDate.SKAPAD;
            case PLANERAD_TILL -> se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.SorteringsordningFieldDate.PLANERAD_TILL;
        };
    }

   private SorteringsordningFieldString toSorteringsordningField(se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.SorteringsordningFieldString oulSorteringsordningFieldString)
    {
        if (oulSorteringsordningFieldString == null)
        {
            throw new UpstreamResponseException("Upstream returned invalid sorteringsordning field string");
        }

        return switch(oulSorteringsordningFieldString) {
            case ROLL -> SorteringsordningFieldString.ROLL;
            case REGEL -> SorteringsordningFieldString.REGEL;
            case BESKRIVNING -> SorteringsordningFieldString.BESKRIVNING;
            case STATUS -> SorteringsordningFieldString.STATUS;
            case VERKSAMHETSLOGIK -> SorteringsordningFieldString.VERKSAMHETSLOGIK;
        };
    }

   private se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.SorteringsordningFieldString toSorteringsordningField(SorteringsordningFieldString bffSorteringsordningFieldString)
    {
        if (bffSorteringsordningFieldString == null)
        {
            throw new ClientRequestException("FE sent invalid sorteringsordning field string");
        }

        return switch(bffSorteringsordningFieldString) {
            case ROLL -> se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.SorteringsordningFieldString.ROLL;
            case REGEL -> se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.SorteringsordningFieldString.REGEL;
            case BESKRIVNING -> se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.SorteringsordningFieldString.BESKRIVNING;
            case STATUS -> se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.SorteringsordningFieldString.STATUS;
            case VERKSAMHETSLOGIK -> se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.SorteringsordningFieldString.VERKSAMHETSLOGIK;
        };
    }

   private ConstraintEq.OperatorEnum toOperatorEnum(se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.ConstraintEq.OperatorEnum oulOperatorEnum)
    {
        if (oulOperatorEnum == null)
        {
            throw new UpstreamResponseException("Upstream returned invalid constraint operator enum");
        }

        return switch(oulOperatorEnum) {
            case EQ -> ConstraintEq.OperatorEnum.EQ;
        };
    }

   private se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.ConstraintEq.OperatorEnum toOperatorEnum(ConstraintEq.OperatorEnum bffOperatorEnum)
    {
        if (bffOperatorEnum == null)
        {
            throw new ClientRequestException("FE sent invalid constraint operator enum");
        }

        return switch (bffOperatorEnum) {
            case EQ -> se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.ConstraintEq.OperatorEnum.EQ;
        };
    }

   private ConstraintBetween.OperatorEnum toOperatorEnum(se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.ConstraintBetween.OperatorEnum oulOperatorEnum)
    {
        if (oulOperatorEnum == null)
        {
            throw new UpstreamResponseException("Upstream returned invalid constraint operator enum");
        }

        return switch(oulOperatorEnum) {
            case BETWEEN -> ConstraintBetween.OperatorEnum.BETWEEN;
        };
    }

   private se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.ConstraintBetween.OperatorEnum toOperatorEnum(ConstraintBetween.OperatorEnum bffOperatorEnum)
    {
        if (bffOperatorEnum == null)
        {
            throw new ClientRequestException("FE sent invalid constraint operator enum");
        }

        return switch (bffOperatorEnum) {
            case BETWEEN -> se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.ConstraintBetween.OperatorEnum.BETWEEN;
        };
    }

   private ConstraintContains.OperatorEnum toOperatorEnum(se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.ConstraintContains.OperatorEnum oulOperatorEnum)
    {
        if (oulOperatorEnum == null)
        {
            throw new UpstreamResponseException("Upstream returned invalid constraint operator enum");
        }

        return switch(oulOperatorEnum) {
            case CONTAINS -> ConstraintContains.OperatorEnum.CONTAINS;
        };
    }

   private se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.ConstraintContains.OperatorEnum toOperatorEnum(ConstraintContains.OperatorEnum bffOperatorEnum)
    {
        if (bffOperatorEnum == null)
        {
            throw new ClientRequestException("FE sent invalid constraint operator enum");
        }

        return switch (bffOperatorEnum) {
            case CONTAINS -> se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.ConstraintContains.OperatorEnum.CONTAINS;
        };
    }

   private ConstraintOffsetToNow.OperatorEnum toOperatorEnum(se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.ConstraintOffsetToNow.OperatorEnum oulOperatorEnum)
    {
        if (oulOperatorEnum == null)
        {
            throw new UpstreamResponseException("Upstream returned invalid constraint operator enum");
        }

        return switch(oulOperatorEnum) {
            case OFFSET_TO_NOW -> ConstraintOffsetToNow.OperatorEnum.OFFSET_TO_NOW;
        };
    }

   private se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.ConstraintOffsetToNow.OperatorEnum toOperatorEnum(ConstraintOffsetToNow.OperatorEnum bffOperatorEnum)
    {
        if (bffOperatorEnum == null)
        {
            throw new ClientRequestException("FE sent invalid constraint operator enum");
        }

        return switch (bffOperatorEnum) {
            case OFFSET_TO_NOW -> se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.ConstraintOffsetToNow.OperatorEnum.OFFSET_TO_NOW;
        };
    }

   private SortBy toSortBy(se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.SortBy oulSortBy)
   {
      if (oulSortBy == null)
      {
         return null;
      }

      var sortBy = new SortBy();
      sortBy.setField(toSorteringsordningField(oulSortBy.getField()));
      sortBy.setDirection(toDirectionEnum(oulSortBy.getDirection()));

      return sortBy;
   }

   private se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.SortBy toSortBy(SortBy bffSortBy)
   {
      if (bffSortBy == null)
      {
         return null;
      }

      var sortBy = new se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.SortBy();
      sortBy.setField(toSorteringsordningField(bffSortBy.getField()));
      sortBy.setDirection(toDirectionEnum(bffSortBy.getDirection()));

      return sortBy;
   }

   private SorteringsordningField toSorteringsordningField(se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.SorteringsordningField oulSorteringsordningField)
    {
        if (oulSorteringsordningField == null)
        {
            throw new UpstreamResponseException("Upstream returned invalid sorteringsordning field");
        }

        return switch(oulSorteringsordningField) {
            case UPPGIFT_ID -> SorteringsordningField.UPPGIFT_ID;
            case SKAPAD -> SorteringsordningField.SKAPAD;
            case PLANERAD_TILL -> SorteringsordningField.PLANERAD_TILL;
            case STATUS -> SorteringsordningField.STATUS;
            case REGEL -> SorteringsordningField.REGEL;
            case ROLL -> SorteringsordningField.ROLL;
            case VERKSAMHETSLOGIK -> SorteringsordningField.VERKSAMHETSLOGIK;
            case BESKRIVNING -> SorteringsordningField.BESKRIVNING;
        };
    }

   private se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.SorteringsordningField toSorteringsordningField(SorteringsordningField bffSorteringsordningField)
    {
        if (bffSorteringsordningField == null)
        {
            throw new ClientRequestException("FE sent invalid sorteringsordning field");
        }

        return switch(bffSorteringsordningField) {
            case UPPGIFT_ID -> se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.SorteringsordningField.UPPGIFT_ID;
            case SKAPAD -> se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.SorteringsordningField.SKAPAD;
            case PLANERAD_TILL -> se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.SorteringsordningField.PLANERAD_TILL;
            case STATUS -> se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.SorteringsordningField.STATUS;
            case REGEL -> se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.SorteringsordningField.REGEL;
            case ROLL -> se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.SorteringsordningField.ROLL;
            case VERKSAMHETSLOGIK -> se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.SorteringsordningField.VERKSAMHETSLOGIK;
            case BESKRIVNING -> se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.SorteringsordningField.BESKRIVNING;
        };
    }

   private SortBy.DirectionEnum toDirectionEnum(se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.SortBy.DirectionEnum oulDirectionEnum)
    {
        if (oulDirectionEnum == null)
        {
            throw new UpstreamResponseException("Upstream returned invalid sortby direction enum");
        }

        return switch(oulDirectionEnum) {
            case ASC -> SortBy.DirectionEnum.ASC;
            case DESC -> SortBy.DirectionEnum.DESC;
        };
    }

   private se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.SortBy.DirectionEnum toDirectionEnum(SortBy.DirectionEnum bffDirectionEnum)
    {
        if (bffDirectionEnum == null)
        {
            throw new ClientRequestException("FE sent invalid sortby direction enum");
        }

        return switch(bffDirectionEnum) {
            case ASC -> se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.SortBy.DirectionEnum.ASC;
            case DESC -> se.fk.rimfrost.oul.management.jaxrsspec.controllers.generatedsource.model.SortBy.DirectionEnum.DESC;
        };
    }
}
