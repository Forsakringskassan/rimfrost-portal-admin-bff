# Teknisk spec — Portal Admin BFF (PABF)

## Översikt

Synkron REST BFF utan egen datalagring och utan meddelandeintegration. Enda uppströmsberoende
är OUL:s administrationstjänst (`oul-management`).

## Komponentstruktur

```text
src/main/java/se/fk/github/portaladminbff
├── PortalAdminBffController             # REST-ändpunkter mot admin-frontend
├── mapper/PortalAdminBffMapper                 # OUL-modeller <-> BFF-modeller (genererade från OpenAPI)
├── OulHealthCheck                       # Readiness-koll mot oul-management
├── mapper/SorteringsordningEntryMapper    # Mappning av sorteringsordningsposter och constraints
├── integration/OulManagementClient      # REST-klient mot oul-management
├── integration/MissingResponseClientFilter # Gör uteblivet svar till ProcessingException (502)
└── errorhandling/                       # GlobalExceptionMapper och felklasser
```

## API-specifikationer

OpenAPI specifikation tillhandahålls av `rimfrost-portal-admin-bff-openapi-jaxrs-spec` beroende.

| Metod | Sökväg | Beskrivning |
|---|---|---|
| GET | `/admin/handlaggare` | Mockad handläggarlista (samma testidentiteter som rimfrost-portal-bff) |
| GET | `/admin/tasks` | Samtliga operativa uppgifter |
| POST | `/admin/tasks/{uppgiftId}/unassign` | Ta bort tilldelning |
| PATCH | `/admin/tasks/{uppgiftId}` | Uppdatera tilldelad handläggare |
| GET | `/admin/sorteringsordning` | Lista sorteringsordningar |
| POST | `/admin/sorteringsordning` | Skapa sorteringsordning |
| GET | `/admin/sorteringsordning/{id}` | Hämta sorteringsordning |
| PUT | `/admin/sorteringsordning/{id}` | Uppdatera sorteringsordning |
| DELETE | `/admin/sorteringsordning/{id}` | Ta bort sorteringsordning |
| PUT | `/admin/sorteringsordning/{id}/aktiv` | Sätt som standard |
| GET | `/admin/sorteringsordning/aktiv` | Hämta standardsorteringsordning |
| POST | `/admin/sorteringsordning/preview` | Förhandsgranska matchande uppgifter |

## Kafka-integration

Ingen. Tjänsten har ingen meddelandeintegration.

## Konfiguration

| Egenskap | Beskrivning | Standardvärde |
|---|---|---|
| `quarkus.rest-client.oul-management.url` (`BE_OUL_MANAGEMENT_URL`) | Bas-URL till oul-management | `http://localhost:8889` |
| `portal.admin.tasks.limit` | Maxantal uppgifter per anrop till `/admin/tasks` | `500` |

## Liveness

`/q/health`, `/q/health/ready` (inkl. "oul-backend"-koll mot oul-management), `/q/health/live`.

## Kända begränsningar och framtida arbete

| Begränsning | Föreslagen åtgärd |
|---|---|
| Felhantering är inkonsekvent mellan ändpunkter — endast uppgiftslistningen hanterar otillgänglig uppströmstjänst gracefult | Enhetliggör felhanteringen för samtliga ändpunkter |
| `GET /admin/sorteringsordning` saknar felhantering helt | Lägg till motsvarande felhantering som övriga ändpunkter |
| Ingen indatavalidering trots att valideringsbibliotek är tillgängligt | Lägg till validering på inkommande specifikationer |
| `/admin/tasks` saknar egentlig paginering mot frontend, begränsas av en hårdkodad maxgräns | Inför paginering om uppgiftsvolymen växer förbi gränsen |
