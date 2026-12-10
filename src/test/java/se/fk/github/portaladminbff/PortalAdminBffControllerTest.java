package se.fk.github.portaladminbff;

import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.http.Fault;
import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.not;

@QuarkusTest
@QuarkusTestResource(OulManagementWireMock.class)
class PortalAdminBffControllerTest
{
   @BeforeEach
   void resetStubs()
   {
      OulManagementWireMock.server.resetAll();
   }

   @Test
   void getAllTasks_returnsItemsFromOulManagement()
   {
      OulManagementWireMock.server.stubFor(
            get(urlPathEqualTo("/uppgifter"))
                  .willReturn(okJson("""
                        {
                          "total": 2,
                          "items": [
                            {
                              "uppgift_id": "7bf28ad3-bbf5-4ea7-9158-7ec9daedf990",
                              "handlaggning_id": "006e0d45-8c14-405b-856f-f6ab1d1b5db7",
                              "skapad": "2025-01-10",
                              "status": "Ny",
                              "regel": "RTF_MANUELL",
                              "roll": "Handläggning",
                              "beskrivning": "Test 1",
                              "verksamhetslogik": "VAB",
                              "url": "",
                              "individer": [{"typId": "personnummer", "varde": "19900101-0001"}],
                              "handlaggar_id": null,
                              "planerad_till": null,
                              "utford": null,
                              "erbjudande": {"id": "e1", "namn": "Erbjudande 1"}
                            },
                            {
                              "uppgift_id": "5efa3a9a-834d-4122-b79e-5b19b84f83e9",
                              "handlaggning_id": "99375c42-6d04-4fc3-a3c2-549fb04943dc",
                              "skapad": "2025-01-11",
                              "status": "Tilldelad",
                              "regel": "BEKRAFTA_BESLUT",
                              "roll": "Beslut",
                              "beskrivning": "Test 2",
                              "verksamhetslogik": "VAB",
                              "url": "",
                              "individer": [],
                              "handlaggar_id": {"typId": "abc", "varde": "19901010-1234"},
                              "planerad_till": "2025-02-01",
                              "utford": null,
                              "erbjudande": {"id": "e2", "namn": "Erbjudande 2"}
                            }
                          ]
                        }
                        """)));

      given()
            .when().get("/admin/tasks")
            .then()
            .statusCode(200)
            .body("total", equalTo(2))
            .body("operativaUppgifter", hasSize(2))
            .body("operativaUppgifter[0].uppgiftId", equalTo("7bf28ad3-bbf5-4ea7-9158-7ec9daedf990"))
            .body("operativaUppgifter[0].status", equalTo("Ny"))
            .body("operativaUppgifter[0]", not(hasKey("handlaggarId")))
            .body("operativaUppgifter[0]", not(hasKey("planeradTill")))
            .body("operativaUppgifter[0]", not(hasKey("utford")))
            .body("operativaUppgifter[0].individer", hasSize(1))
            .body("operativaUppgifter[0].individer[0].typId", equalTo("personnummer"))
            .body("operativaUppgifter[0].individer[0].varde", equalTo("19900101-0001"))
            .body("operativaUppgifter[1].uppgiftId", equalTo("5efa3a9a-834d-4122-b79e-5b19b84f83e9"))
            .body("operativaUppgifter[1].handlaggarId.typId", equalTo("abc"))
            .body("operativaUppgifter[1].handlaggarId.varde", equalTo("19901010-1234"));
   }

   @Test
   void getAllTasks_returnsJsonErrorWhenOulReturns500()
   {
      OulManagementWireMock.server.stubFor(
            get(urlPathEqualTo("/uppgifter"))
                  .willReturn(aResponse().withStatus(500)));

      given()
            .when().get("/admin/tasks")
            .then()
            .statusCode(500)
            .body("error", equalTo("Upstream error"));
   }

   @Test
   void getAllTasks_mapsHandlaggarIdWithCamelCaseTypId()
   {
      OulManagementWireMock.server.stubFor(
            get(urlPathEqualTo("/uppgifter"))
                  .willReturn(okJson("""
                        {
                          "total": 1,
                          "items": [{
                            "uppgift_id": "b1dfa7f0-d4ef-4398-be4a-bc3e5caac462",
                            "handlaggning_id": "ad60992e-a194-445c-9f25-a9058b8e763c",
                            "skapad": "2025-01-12",
                            "status": "Ny",
                            "regel": "RTF_MANUELL",
                            "roll": "Handläggning",
                            "beskrivning": "Test",
                            "verksamhetslogik": "VAB",
                            "url": "",
                            "individer": [{"typId": "personnummer", "varde": "19900101-1234"}],
                            "handlaggar_id": {"typId": "kortnummer", "varde": "12345"},
                            "planerad_till": null,
                            "utford": null,
                            "erbjudande": {"id": "e3", "namn": "Erbjudande 3"}
                          }]
                        }
                        """)));

      given()
            .when().get("/admin/tasks")
            .then()
            .statusCode(200)
            .body("operativaUppgifter[0].handlaggarId.typId", equalTo("kortnummer"))
            .body("operativaUppgifter[0].handlaggarId.varde", equalTo("12345"))
            .body("operativaUppgifter[0].individer[0].typId", equalTo("personnummer"))
            .body("operativaUppgifter[0].individer[0].varde", equalTo("19900101-1234"));
   }

   @Test
   void getAllTasks_doesNotReadLegacySnakeCaseTypId()
   {
      OulManagementWireMock.server.stubFor(
            get(urlPathEqualTo("/uppgifter"))
                  .willReturn(okJson("""
                        {
                          "total": 1,
                          "items": [{
                            "uppgift_id": "ddd-004",
                            "handlaggning_id": "h-004",
                            "skapad": "2025-01-13",
                            "status": "Tilldelad",
                            "regel": "RTF_MANUELL",
                            "roll": "Handläggning",
                            "beskrivning": "Test",
                            "verksamhetslogik": "VAB",
                            "url": "",
                            "individer": [],
                            "handlaggar_id": {"typ_id": "kortnummer", "varde": "12345"},
                            "planerad_till": null,
                            "utford": null,
                            "erbjudande": {"id": "e4", "namn": "Erbjudande 4"}
                          }]
                        }
                        """)));

      given()
            .when().get("/admin/tasks")
            .then()
            .statusCode(200)
            .body("operativaUppgifter[0].handlaggarId.typId", nullValue())
            .body("operativaUppgifter[0].handlaggarId.varde", equalTo("12345"));
   }

   @Test
   void getAllTasks_returnsEmptyListWhenOulReturnsNoItems()
   {
      OulManagementWireMock.server.stubFor(
            get(urlPathEqualTo("/uppgifter"))
                  .willReturn(okJson("""
                        {"total": 0, "items": []}
                        """)));

      given()
            .when().get("/admin/tasks")
            .then()
            .statusCode(200)
            .body("total", equalTo(0))
            .body("operativaUppgifter", empty());
   }

   @Test
   void getSorteringsordningar_returnsPageFromOul()
   {
      OulManagementWireMock.server.stubFor(
            get(urlPathEqualTo("/sorteringsordning"))
                  .willReturn(okJson("""
                        {
                          "total": 1,
                          "items": [
                            {
                              "id": "f47ac10b-0001-0001-0001-000000000001",
                              "skapad": "2026-06-01T10:00:00Z",
                              "namn": "test",
                              "entries": [
                                {
                                  "constraints": [
                                    {"field": "status", "operator": "eq", "value": "Ny"}
                                  ],
                                  "sort_by": {"field": "skapad", "direction": "asc"}
                                }
                              ]
                            }
                          ]
                        }
                        """)));

      given()
            .when().get("/admin/sorteringsordning")
            .then()
            .statusCode(200)
            .body("total", equalTo(1))
            .body("items", hasSize(1))
            .body("items[0].id", equalTo("f47ac10b-0001-0001-0001-000000000001"))
            .body("items[0].entries[0].sortBy.field", equalTo("skapad"))
            .body("items[0].entries[0].sortBy.direction", equalTo("asc"))
            .body("items[0].entries[0].constraints[0].field", equalTo("status"));
   }

   @Test
   void getSorteringsordningar_returnsEmptyPageWhenOulReturnsNone()
   {
      OulManagementWireMock.server.stubFor(
            get(urlPathEqualTo("/sorteringsordning"))
                  .willReturn(okJson("{\"total\": 0, \"items\": []}")));

      given()
            .when().get("/admin/sorteringsordning")
            .then()
            .statusCode(200)
            .body("total", equalTo(0))
            .body("items", empty());
   }

   @Test
   void getSorteringsordningar_forwardsLimitAndOffsetToOul()
   {
      OulManagementWireMock.server.stubFor(
            get(urlPathEqualTo("/sorteringsordning"))
                  .willReturn(okJson("{\"total\": 0, \"items\": []}")));

      given()
            .queryParam("limit", 50)
            .queryParam("offset", 10)
            .when().get("/admin/sorteringsordning")
            .then()
            .statusCode(200);

      OulManagementWireMock.server.verify(
            getRequestedFor(urlPathEqualTo("/sorteringsordning"))
                  .withQueryParam("limit", WireMock.equalTo("50"))
                  .withQueryParam("offset", WireMock.equalTo("10")));
   }

   @Test
   void updateUppgift_returnsMappedUppgiftOnSuccess()
   {
      var uppgiftId = UUID.randomUUID();

      OulManagementWireMock.server.stubFor(
            patch(urlPathEqualTo("/uppgifter/" + uppgiftId))
                  .willReturn(okJson("""
                        {
                          "uppgift_id": "%s",
                          "handlaggning_id": "23ac1ed0-a651-4d7e-9b2f-684e283e3eb7",
                          "skapad": "2025-01-10",
                          "status": "Tilldelad",
                          "regel": "RTF_MANUELL",
                          "roll": "Handläggning",
                          "beskrivning": "Test",
                          "verksamhetslogik": "VAB",
                          "url": "",
                          "individer": [],
                          "handlaggar_id": {"typId": "kortnummer", "varde": "12345"},
                          "planerad_till": null,
                          "utford": null,
                          "erbjudande": {"id": "e1", "namn": "Erbjudande 1"}
                        }
                        """.formatted(uppgiftId))));

      given()
            .contentType("application/json")
            .body("{\"handlaggarId\": {\"typId\": \"kortnummer\", \"varde\": \"12345\"}}")
            .when().patch("/admin/tasks/" + uppgiftId)
            .then()
            .statusCode(200)
            .body("uppgiftId", equalTo(uppgiftId.toString()))
            .body("status", equalTo("Tilldelad"))
            .body("handlaggarId.typId", equalTo("kortnummer"))
            .body("handlaggarId.varde", equalTo("12345"));
   }

   @Test
   void updateUppgift_forwardsHandlaggarIdWithExactOulJson()
   {
      var uppgiftId = UUID.randomUUID();

      OulManagementWireMock.server.stubFor(
            patch(urlPathEqualTo("/uppgifter/" + uppgiftId))
                  .withRequestBody(equalToJson("""
                        {"handlaggar_id": {"typId": "kortnummer", "varde": "99999"}}
                        """, true, true))
                  .willReturn(okJson("""
                        {
                          "uppgift_id": "%s",
                          "handlaggning_id": "edfb5b83-0531-4b17-a012-fc737661cbac",
                          "skapad": "2025-01-11",
                          "status": "Tilldelad",
                          "regel": "RTF_MANUELL",
                          "roll": "Handläggning",
                          "beskrivning": "Test",
                          "verksamhetslogik": "VAB",
                          "url": "",
                          "individer": [],
                          "handlaggar_id": {"typId": "kortnummer", "varde": "99999"},
                          "planerad_till": null,
                          "utford": null,
                          "erbjudande": {"id": "e1", "namn": "Erbjudande 1"}
                        }
                        """.formatted(uppgiftId))));

      given()
            .contentType("application/json")
            .body("{\"handlaggarId\": {\"typId\": \"kortnummer\", \"varde\": \"99999\"}}")
            .when().patch("/admin/tasks/" + uppgiftId)
            .then()
            .statusCode(200);
   }

   @Test
   void updateUppgift_returns404WhenNotFound()
   {
      var uppgiftId = UUID.randomUUID();

      OulManagementWireMock.server.stubFor(
            patch(urlPathEqualTo("/uppgifter/" + uppgiftId))
                  .willReturn(aResponse().withStatus(404)));

      given()
            .contentType("application/json")
            .body("{\"handlaggarId\": null}")
            .when().patch("/admin/tasks/" + uppgiftId)
            .then()
            .statusCode(404);
   }

   @Test
   void createSorteringsordning_returnsCreatedWithBody()
   {
      OulManagementWireMock.server.stubFor(
            post(urlPathEqualTo("/sorteringsordning"))
                  .willReturn(aResponse()
                        .withStatus(201)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                              {
                                "id": "f47ac10b-0001-0001-0001-000000000001",
                                "skapad": "2026-06-11T09:00:00Z",
                                "namn": "test",
                                "entries": [
                                  {
                                    "sort_by": {"field": "skapad", "direction": "asc"}
                                  }
                                ]
                              }
                              """)));

      given()
            .contentType("application/json")
            .body("""
                  {"namn": "test", "entries": [{"sortBy": {"field": "skapad", "direction": "asc"}}]}
                  """)
            .when().post("/admin/sorteringsordning")
            .then()
            .statusCode(201)
            .body("id", equalTo("f47ac10b-0001-0001-0001-000000000001"))
            .body("entries[0].sortBy.field", equalTo("skapad"));
   }

   @Test
   void createSorteringsordning_propagates400FromOul()
   {
      OulManagementWireMock.server.stubFor(
            post(urlPathEqualTo("/sorteringsordning"))
                  .willReturn(aResponse().withStatus(400)));

      given()
            .contentType("application/json")
            .body("""
                  {"namn": "test", "entries": [{"sortBy": {"field": "skapad", "direction": "asc"}}]}
                  """)
            .when().post("/admin/sorteringsordning")
            .then()
            .statusCode(400)
            .body("error", equalTo("Upstream error"));

      OulManagementWireMock.server.verify(1, postRequestedFor(urlPathEqualTo("/sorteringsordning")));
   }

   @Test
   void getSorteringsordning_returnsItemById()
   {
      OulManagementWireMock.server.stubFor(
            get(urlPathEqualTo("/sorteringsordning/f47ac10b-0001-0001-0001-000000000001"))
                  .willReturn(okJson("""
                        {
                          "id": "f47ac10b-0001-0001-0001-000000000001",
                          "skapad": "2026-06-01T10:00:00Z",
                          "namn": "test",
                          "entries": [
                            {
                              "sort_by": {"field": "regel", "direction": "asc"}
                            }
                          ]
                        }
                        """)));

      given()
            .when().get("/admin/sorteringsordning/f47ac10b-0001-0001-0001-000000000001")
            .then()
            .statusCode(200)
            .body("id", equalTo("f47ac10b-0001-0001-0001-000000000001"))
            .body("entries[0].sortBy.field", equalTo("regel"));
   }

   @Test
   void getSorteringsordning_returns404WhenNotFound()
   {
      var sorteringsordningId = UUID.randomUUID();

      OulManagementWireMock.server.stubFor(
            get(urlPathEqualTo("/sorteringsordning/" + sorteringsordningId))
                  .willReturn(aResponse().withStatus(404)));

      given()
            .when().get("/admin/sorteringsordning/" + sorteringsordningId)
            .then()
            .statusCode(404);
   }

   @Test
   void getAktivSorteringsordning_returnsAktivFromOul()
   {
      OulManagementWireMock.server.stubFor(
            get(urlPathEqualTo("/sorteringsordning/aktiv"))
                  .willReturn(okJson("""
                        {
                          "id": "9eb21405-435a-41f0-af6e-69a42f37c3a9",
                          "skapad": "2026-06-01T10:00:00Z",
                          "namn": "aktiv",
                          "entries": [
                            {
                              "sort_by": {"field": "skapad", "direction": "desc"}
                            }
                          ]
                        }
                        """)));

      given()
            .when().get("/admin/sorteringsordning/aktiv")
            .then()
            .statusCode(200)
            .body("id", equalTo("9eb21405-435a-41f0-af6e-69a42f37c3a9"))
            .body("namn", equalTo("aktiv"))
            .body("entries", hasSize(1))
            .body("entries[0].sortBy.field", equalTo("skapad"))
            .body("entries[0].sortBy.direction", equalTo("desc"));
   }

   @Test
   void getAktivSorteringsordning_returns404WhenNotConfigured()
   {
      OulManagementWireMock.server.stubFor(
            get(urlPathEqualTo("/sorteringsordning/aktiv"))
                  .willReturn(aResponse().withStatus(404)));

      given()
            .when().get("/admin/sorteringsordning/aktiv")
            .then()
            .statusCode(404);
   }

   @Test
   void unassignUppgift_returnsMappedUppgiftOnSuccess()
   {
      var uppgiftId = UUID.randomUUID();

      OulManagementWireMock.server.stubFor(
            post(urlPathEqualTo("/uppgifter/" + uppgiftId + "/unassign"))
                  .willReturn(okJson("""
                        {
                          "uppgift_id": "%s",
                          "handlaggning_id": "a6ed5647-8e8c-4144-b773-7381b696df83",
                          "skapad": "2025-01-10",
                          "status": "Ny",
                          "regel": "RTF_MANUELL",
                          "roll": "Handläggning",
                          "beskrivning": "Test",
                          "verksamhetslogik": "VAB",
                          "url": "",
                          "individer": [],
                          "handlaggar_id": null,
                          "planerad_till": null,
                          "utford": null,
                          "erbjudande": {"id": "e1", "namn": "Erbjudande 1"}
                        }
                        """.formatted(uppgiftId))));

      given()
            .when().post("/admin/tasks/" + uppgiftId + "/unassign")
            .then()
            .statusCode(200)
            .body("uppgiftId", equalTo(uppgiftId.toString()))
            .body("status", equalTo("Ny"))
            .body("$", not(hasKey("handlaggarId")));
   }

   @Test
   void unassignUppgift_returns404WhenNotFound()
   {
      var uppgiftId = UUID.randomUUID();

      OulManagementWireMock.server.stubFor(
            post(urlPathEqualTo("/uppgifter/" + uppgiftId + "/unassign"))
                  .willReturn(aResponse().withStatus(404)));

      given()
            .when().post("/admin/tasks/" + uppgiftId + "/unassign")
            .then()
            .statusCode(404);
   }

   @Test
   void previewSorteringsordning_returnsPreviewFromOul()
   {
      OulManagementWireMock.server.stubFor(
            post(urlPathEqualTo("/sorteringsordning/preview"))
                  .willReturn(okJson("""
                        {
                          "total": 1,
                          "items": [
                            {
                              "uppgift_id": "3d6149f5-57fe-4a7b-a8b2-998fe98f2b30",
                              "handlaggning_id": "f3fb7edd-e0d7-4825-8f13-bd51b49c8609",
                              "skapad": "2025-01-10",
                              "status": "Ny",
                              "regel": "RTF_MANUELL",
                              "roll": "Handläggning",
                              "beskrivning": "Test",
                              "verksamhetslogik": "VAB",
                              "url": "",
                              "individer": [],
                              "handlaggar_id": null,
                              "planerad_till": null,
                              "utford": null,
                              "erbjudande": {"id": "e1", "namn": "Erbjudande 1"}
                            }
                          ]
                        }
                        """)));

      given()
            .contentType("application/json")
            .body("""
                  {"namn": "test", "entries": [{"constraints": [{"field": "skapad", "operator": "between", "from": "2026-01-01", "to": "2026-06-30"}], "sortBy": {"field": "skapad", "direction": "desc"}}]}
                  """)
            .queryParam("limit", 10)
            .when().post("/admin/sorteringsordning/preview")
            .then()
            .statusCode(200)
            .body("total", equalTo(1))
            .body("operativaUppgifter", hasSize(1))
            .body("operativaUppgifter[0].uppgiftId", equalTo("3d6149f5-57fe-4a7b-a8b2-998fe98f2b30"))
            .body("operativaUppgifter[0].status", equalTo("Ny"));

      OulManagementWireMock.server.verify(1, postRequestedFor(urlPathEqualTo("/sorteringsordning/preview"))
            .withRequestBody(matchingJsonPath("$.entries[0].constraints[0].field", WireMock.equalTo("skapad")))
            .withRequestBody(matchingJsonPath("$.entries[0].constraints[0].operator", WireMock.equalTo("between")))
            .withRequestBody(matchingJsonPath("$.entries[0].constraints[0].from", WireMock.equalTo("2026-01-01")))
            .withRequestBody(matchingJsonPath("$.entries[0].constraints[0].to", WireMock.equalTo("2026-06-30")))
            .withRequestBody(matchingJsonPath("$.entries[0].sort_by.field", WireMock.equalTo("skapad")))
            .withRequestBody(matchingJsonPath("$.entries[0].sort_by.direction", WireMock.equalTo("desc"))));
   }

   @Test
   void previewSorteringsordning_forwardsLimitAndOffsetToOul()
   {
      OulManagementWireMock.server.stubFor(
            post(urlPathEqualTo("/sorteringsordning/preview"))
                  .willReturn(okJson("{\"total\": 0, \"items\": []}")));

      given()
            .contentType("application/json")
            .body("""
                  {"namn": "test", "entries": [{"constraints": [{"field": "skapad", "operator": "between", "from": "2026-01-01", "to": "2026-06-30"}], "sortBy": {"field": "skapad", "direction": "desc"}}]}
                  """)
            .queryParam("limit", 25)
            .queryParam("offset", 50)
            .when().post("/admin/sorteringsordning/preview")
            .then()
            .statusCode(200);

      OulManagementWireMock.server.verify(
            postRequestedFor(urlPathEqualTo("/sorteringsordning/preview"))
                  .withQueryParam("limit", WireMock.equalTo("25"))
                  .withQueryParam("offset", WireMock.equalTo("50")));
   }

   @Test
   void previewSorteringsordning_propagates400FromOul()
   {
      OulManagementWireMock.server.stubFor(
            post(urlPathEqualTo("/sorteringsordning/preview"))
                  .willReturn(aResponse().withStatus(400)));

      given()
            .contentType("application/json")
            .body("""
                  {"namn": "test", "entries": [{"sortBy": {"field": "skapad", "direction": "asc"}}]}
                  """)
            .queryParam("limit", 10)
            .when().post("/admin/sorteringsordning/preview")
            .then()
            .statusCode(400)
            .body("error", equalTo("Upstream error"));

      OulManagementWireMock.server.verify(1, postRequestedFor(urlPathEqualTo("/sorteringsordning/preview")));
   }

   @Test
   void deleteSorteringsordning_returns204OnSuccess()
   {
      OulManagementWireMock.server.stubFor(
            delete(urlPathEqualTo("/sorteringsordning/f47ac10b-0001-0001-0001-000000000001"))
                  .willReturn(aResponse().withStatus(204)));

      given()
            .when().delete("/admin/sorteringsordning/f47ac10b-0001-0001-0001-000000000001")
            .then()
            .statusCode(204);
   }

   @Test
   void deleteSorteringsordning_returns404WhenNotFound()
   {
      var sorteringsOrdningId = UUID.randomUUID();

      OulManagementWireMock.server.stubFor(
            delete(urlPathEqualTo("/sorteringsordning/" + sorteringsOrdningId))
                  .willReturn(aResponse().withStatus(404)));

      given()
            .when().delete("/admin/sorteringsordning/" + sorteringsOrdningId)
            .then()
            .statusCode(404);
   }

   @Test
   void deleteSorteringsordning_returns409WhenDeletingAktiv()
   {
      OulManagementWireMock.server.stubFor(
            delete(urlPathEqualTo("/sorteringsordning/9eb21405-435a-41f0-af6e-69a42f37c3a9"))
                  .willReturn(aResponse().withStatus(409)));

      given()
            .when().delete("/admin/sorteringsordning/9eb21405-435a-41f0-af6e-69a42f37c3a9")
            .then()
            .statusCode(409);
   }

   @Test
   void setAktivSorteringsordning_returns204OnSuccess()
   {
      OulManagementWireMock.server.stubFor(
            put(urlPathEqualTo("/sorteringsordning/f47ac10b-0001-0001-0001-000000000001/aktiv"))
                  .willReturn(aResponse().withStatus(204)));

      given()
            .when().put("/admin/sorteringsordning/f47ac10b-0001-0001-0001-000000000001/aktiv")
            .then()
            .statusCode(204);
   }

   @Test
   void setAktivSorteringsordning_returns404WhenNotFound()
   {
      var sorteringsordningId = UUID.randomUUID();

      OulManagementWireMock.server.stubFor(
            put(urlPathEqualTo("/sorteringsordning/" + sorteringsordningId + "/aktiv"))
                  .willReturn(aResponse().withStatus(404)));

      given()
            .when().put("/admin/sorteringsordning/" + sorteringsordningId + "/aktiv")
            .then()
            .statusCode(404);
   }

   @Test
   void getAllTasks_callsOulWithLimitAndOffset()
   {
      OulManagementWireMock.server.stubFor(
            get(urlPathEqualTo("/uppgifter"))
                  .willReturn(okJson("{\"total\": 0, \"items\": []}")));

      given()
            .when().get("/admin/tasks")
            .then()
            .statusCode(200);

      OulManagementWireMock.server.verify(
            getRequestedFor(urlPathEqualTo("/uppgifter"))
                  .withQueryParam("limit", WireMock.equalTo("500"))
                  .withQueryParam("offset", WireMock.equalTo("0")));
   }

   @Test
   void getHandlaggare_returnsMockHandlaggareWithKnownTeamServiceIdentities()
   {
      // typId matches HandlaggareIdentitet.TYP_ID in rimfrost-service-team, and rimfrost-portal-bff's
      // equivalent mock list (PBFF-FR-02.3), so the two BFFs share one source of truth for names.
      given()
            .when()
            .get("/admin/handlaggare")
            .then()
            .statusCode(200)
            .body("handlaggare", hasSize(3))
            .body("handlaggare[0].fornamn", equalTo("Lisa"))
            .body("handlaggare[0].efternamn", equalTo("Tass"))
            .body("handlaggare[0].handlaggarId.typId", equalTo("116759e4-18fd-4209-849c-90abbd257d22"))
            .body("handlaggare[0].handlaggarId.varde", equalTo("111111111"))
            .body("handlaggare[1].handlaggarId.varde", equalTo("222222222"))
            .body("handlaggare[2].handlaggarId.varde", equalTo("333333333"));
   }

   @Test
   void createSorteringsordning_mapsEqConstraint()
   {
      OulManagementWireMock.server.stubFor(
            post(urlPathEqualTo("/sorteringsordning"))
                  .willReturn(aResponse()
                        .withStatus(201)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                              {
                                "id": "f47ac10b-0001-0001-0001-000000000001",
                                "skapad": "2026-06-11T09:00:00Z",
                                "namn": "test",
                                "entries": [
                                  {
                                    "constraints": [
                                      {"field": "status", "operator": "eq", "value": "Ny"}
                                    ]
                                  }
                                ]
                              }
                              """)));

      given()
            .contentType("application/json")
            .body("""
                  {"namn": "test", "entries": [{"constraints": [{"field": "status", "operator": "eq", "value": "Ny"}]}]}
                  """)
            .when().post("/admin/sorteringsordning")
            .then()
            .statusCode(201)
            .body("entries[0].constraints", hasSize(1))
            .body("entries[0].constraints[0].field", equalTo("status"))
            .body("entries[0].constraints[0].operator", equalTo("eq"))
            .body("entries[0].constraints[0].value", equalTo("Ny"));

      OulManagementWireMock.server.verify(
            postRequestedFor(urlPathEqualTo("/sorteringsordning"))
                  .withRequestBody(matchingJsonPath("$.entries[0].constraints[0].field", WireMock.equalTo("status")))
                  .withRequestBody(matchingJsonPath("$.entries[0].constraints[0].operator", WireMock.equalTo("eq")))
                  .withRequestBody(matchingJsonPath("$.entries[0].constraints[0].value", WireMock.equalTo("Ny"))));
   }

   @Test
   void createSorteringsordning_mapsContainsConstraint()
   {
      OulManagementWireMock.server.stubFor(
            post(urlPathEqualTo("/sorteringsordning"))
                  .willReturn(aResponse()
                        .withStatus(201)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                              {
                                "id": "f47ac10b-0001-0001-0001-000000000001",
                                "skapad": "2026-06-11T09:00:00Z",
                                "namn": "test",
                                "entries": [
                                  {
                                    "constraints": [
                                      {"field": "regel", "operator": "contains", "value": "RTF"}
                                    ]
                                  }
                                ]
                              }
                              """)));

      given()
            .contentType("application/json")
            .body("""
                  {"namn": "test", "entries": [{"constraints": [{"field": "regel", "operator": "contains", "value": "RTF"}]}]}
                  """)
            .when().post("/admin/sorteringsordning")
            .then()
            .statusCode(201)
            .body("entries[0].constraints", hasSize(1))
            .body("entries[0].constraints[0].field", equalTo("regel"))
            .body("entries[0].constraints[0].operator", equalTo("contains"))
            .body("entries[0].constraints[0].value", equalTo("RTF"));

      OulManagementWireMock.server.verify(
            postRequestedFor(urlPathEqualTo("/sorteringsordning"))
                  .withRequestBody(matchingJsonPath("$.entries[0].constraints[0].field", WireMock.equalTo("regel")))
                  .withRequestBody(matchingJsonPath("$.entries[0].constraints[0].operator", WireMock.equalTo("contains")))
                  .withRequestBody(matchingJsonPath("$.entries[0].constraints[0].value", WireMock.equalTo("RTF"))));
   }

   @Test
   void createSorteringsordning_mapsBetweenConstraint()
   {
      OulManagementWireMock.server.stubFor(
            post(urlPathEqualTo("/sorteringsordning"))
                  .willReturn(aResponse()
                        .withStatus(201)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                              {
                                "id": "f47ac10b-0001-0001-0001-000000000001",
                                "skapad": "2026-06-11T09:00:00Z",
                                "namn": "test",
                                "entries": [
                                  {
                                    "constraints": [
                                      {"field": "skapad", "operator": "between", "from": "2026-01-01", "to": "2026-06-30"}
                                    ]
                                  }
                                ]
                              }
                              """)));

      given()
            .contentType("application/json")
            .body("""
                  {"namn": "test", "entries": [{"constraints": [{"field": "skapad", "operator": "between", "from": "2026-01-01", "to": "2026-06-30"}]}]}
                  """)
            .when().post("/admin/sorteringsordning")
            .then()
            .statusCode(201)
            .body("entries[0].constraints", hasSize(1))
            .body("entries[0].constraints[0].field", equalTo("skapad"))
            .body("entries[0].constraints[0].operator", equalTo("between"))
            .body("entries[0].constraints[0].from", equalTo("2026-01-01"))
            .body("entries[0].constraints[0].to", equalTo("2026-06-30"));

      OulManagementWireMock.server.verify(
            postRequestedFor(urlPathEqualTo("/sorteringsordning"))
                  .withRequestBody(matchingJsonPath("$.entries[0].constraints[0].field", WireMock.equalTo("skapad")))
                  .withRequestBody(matchingJsonPath("$.entries[0].constraints[0].operator", WireMock.equalTo("between")))
                  .withRequestBody(matchingJsonPath("$.entries[0].constraints[0].from", WireMock.equalTo("2026-01-01")))
                  .withRequestBody(matchingJsonPath("$.entries[0].constraints[0].to", WireMock.equalTo("2026-06-30"))));
   }

   @Test
   void createSorteringsordning_mapsOffsetToNowConstraint()
   {
      OulManagementWireMock.server.stubFor(
            post(urlPathEqualTo("/sorteringsordning"))
                  .willReturn(aResponse()
                        .withStatus(201)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                              {
                                "id": "f47ac10b-0001-0001-0001-000000000001",
                                "skapad": "2026-06-11T09:00:00Z",
                                "namn": "test",
                                "entries": [
                                  {
                                    "constraints": [
                                      {"field": "planerad_till", "operator": "offset_to_now", "offset": "-7d"}
                                    ]
                                  }
                                ]
                              }
                              """)));

      given()
            .contentType("application/json")
            .body("""
                  {"namn": "test", "entries": [{"constraints": [{"field": "planerad_till", "operator": "offset_to_now", "offset": "-7d"}]}]}
                  """)
            .when().post("/admin/sorteringsordning")
            .then()
            .statusCode(201)
            .body("entries[0].constraints", hasSize(1))
            .body("entries[0].constraints[0].field", equalTo("planerad_till"))
            .body("entries[0].constraints[0].operator", equalTo("offset_to_now"))
            .body("entries[0].constraints[0].offset", equalTo("-7d"));

      OulManagementWireMock.server.verify(
            postRequestedFor(urlPathEqualTo("/sorteringsordning"))
                  .withRequestBody(matchingJsonPath("$.entries[0].constraints[0].field", WireMock.equalTo("planerad_till")))
                  .withRequestBody(matchingJsonPath("$.entries[0].constraints[0].operator", WireMock.equalTo("offset_to_now")))
                  .withRequestBody(matchingJsonPath("$.entries[0].constraints[0].offset", WireMock.equalTo("-7d"))));
   }

   @Test
   void updateSorteringsordning_returnsMappedSorteringsordningOnSuccess()
   {
      OulManagementWireMock.server.stubFor(
            put(urlPathEqualTo("/sorteringsordning/f47ac10b-0001-0001-0001-000000000001"))
                  .withRequestBody(matchingJsonPath("$.namn", WireMock.equalTo("ny")))
                  .withRequestBody(matchingJsonPath("$.entries[0].sort_by.field", WireMock.equalTo("skapad")))
                  .willReturn(okJson("""
                        {
                          "id": "f47ac10b-0001-0001-0001-000000000001",
                          "skapad": "2026-06-11T09:00:00Z",
                          "namn": "ny",
                          "entries": [
                            {
                              "sort_by": {"field": "skapad", "direction": "asc"}
                            }
                          ]
                        }
                        """)));

      given()
            .contentType("application/json")
            .body("""
                  {"namn": "ny", "entries": [{"sortBy": {"field": "skapad", "direction": "asc"}}]}
                  """)
            .when().put("/admin/sorteringsordning/f47ac10b-0001-0001-0001-000000000001")
            .then()
            .statusCode(200)
            .body("id", equalTo("f47ac10b-0001-0001-0001-000000000001"))
            .body("namn", equalTo("ny"))
            .body("entries[0].sortBy.field", equalTo("skapad"))
            .body("entries[0].sortBy.direction", equalTo("asc"));
   }

   @Test
   void getAllTasks_returns502WhenOulReturnsNullItems()
   {
      OulManagementWireMock.server.stubFor(
            get(urlPathEqualTo("/uppgifter"))
                  .willReturn(okJson("""
                        {"total": 0, "items": null}
                        """)));

      given()
            .when().get("/admin/tasks")
            .then()
            .statusCode(502)
            .body("error", equalTo("Upstream response error"));
   }

   @Test
   void getAktivSorteringsordning_returns502WhenOulReturnsNullEntries()
   {
      OulManagementWireMock.server.stubFor(
            get(urlPathEqualTo("/sorteringsordning/aktiv"))
                  .willReturn(okJson("""
                        {
                          "id": "9eb21405-435a-41f0-af6e-69a42f37c3a9",
                          "skapad": "2026-06-01T10:00:00Z",
                          "namn": "aktiv",
                          "entries": null
                        }
                        """)));

      given()
            .when().get("/admin/sorteringsordning/aktiv")
            .then()
            .statusCode(502)
            .body("error", equalTo("Upstream response error"));
   }

   @Test
   void getAllTasks_returns502WhenOulUnreachable()
   {
      OulManagementWireMock.server.stubFor(
            get(urlPathEqualTo("/uppgifter"))
                  .willReturn(aResponse().withFault(Fault.CONNECTION_RESET_BY_PEER)));

      given()
            .when().get("/admin/tasks")
            .then()
            .statusCode(502)
            .body("error", equalTo("Upstream unavailable"));
   }

   @Test
   void previewSorteringsordning_returns400WithoutCallingOulWhenLimitMissing()
   {
      given()
            .contentType("application/json")
            .body("""
                  {"namn": "test", "entries": [{"sortBy": {"field": "skapad", "direction": "asc"}}]}
                  """)
            .when().post("/admin/sorteringsordning/preview")
            .then()
            .statusCode(400)
            .body("error", equalTo("Bad Request"));

      OulManagementWireMock.server.verify(0, postRequestedFor(urlPathEqualTo("/sorteringsordning/preview")));
   }

   @Test
   void createSorteringsordning_returns400WithoutCallingOulWhenNamnMissing()
   {
      given()
            .contentType("application/json")
            .body("""
                  {"entries": [{"sortBy": {"field": "skapad", "direction": "asc"}}]}
                  """)
            .when().post("/admin/sorteringsordning")
            .then()
            .statusCode(400)
            .body("error", equalTo("Bad Request"));

      OulManagementWireMock.server.verify(0, postRequestedFor(urlPathEqualTo("/sorteringsordning")));
   }

   @Test
   void createSorteringsordning_returns400WithoutCallingOulWhenConstraintValueMissing()
   {
      given()
            .contentType("application/json")
            .body("""
                  {"namn": "test", "entries": [{"constraints": [{"field": "status", "operator": "eq", "value": null}]}]}
                  """)
            .when().post("/admin/sorteringsordning")
            .then()
            .statusCode(400)
            .body("error", equalTo("Bad Request"));

      OulManagementWireMock.server.verify(0, postRequestedFor(urlPathEqualTo("/sorteringsordning")));
   }

   @Test
   void getAllTasks_omitsNullDates()
   {
      OulManagementWireMock.server.stubFor(
            get(urlPathEqualTo("/uppgifter"))
                  .willReturn(okJson("""
                        {
                          "total": 1,
                          "items": [{
                            "uppgift_id": "0f5b7a4e-3c1d-4f6a-9e2b-1a2b3c4d5e6f",
                            "handlaggning_id": "6a7b8c9d-0e1f-4a2b-8c3d-4e5f6a7b8c9d",
                            "skapad": "2025-01-10",
                            "status": "Tilldelad",
                            "regel": "RTF_MANUELL",
                            "roll": "Handläggning",
                            "beskrivning": "Test",
                            "verksamhetslogik": "VAB",
                            "url": "",
                            "individer": [],
                            "handlaggar_id": {"typId": "kortnummer", "varde": "12345"},
                            "planerad_till": null,
                            "utford": null,
                            "erbjudande": {"id": "e1", "namn": "Erbjudande 1"}
                          }]
                        }
                        """)));

      given()
            .when().get("/admin/tasks")
            .then()
            .statusCode(200)
            .body("operativaUppgifter[0]", not(hasKey("planeradTill")))
            .body("operativaUppgifter[0]", not(hasKey("utford")))
            .body("operativaUppgifter[0].handlaggarId.varde", equalTo("12345"));
   }

   @Test
   void getAllTasks_omitsHandlaggarIdWhenUnassigned()
   {
      OulManagementWireMock.server.stubFor(
            get(urlPathEqualTo("/uppgifter"))
                  .willReturn(okJson("""
                        {
                          "total": 1,
                          "items": [{
                            "uppgift_id": "1c2d3e4f-5a6b-4c7d-8e9f-0a1b2c3d4e5f",
                            "handlaggning_id": "7d8e9f0a-1b2c-4d3e-9f4a-5b6c7d8e9f0a",
                            "skapad": "2025-01-10",
                            "status": "Ny",
                            "regel": "RTF_MANUELL",
                            "roll": "Handläggning",
                            "beskrivning": "Test",
                            "verksamhetslogik": "VAB",
                            "url": "",
                            "individer": [],
                            "handlaggar_id": null,
                            "planerad_till": "2025-02-01",
                            "utford": "2025-02-02",
                            "erbjudande": {"id": "e1", "namn": "Erbjudande 1"}
                          }]
                        }
                        """)));

      given()
            .when().get("/admin/tasks")
            .then()
            .statusCode(200)
            .body("operativaUppgifter[0]", not(hasKey("handlaggarId")))
            .body("operativaUppgifter[0].planeradTill", equalTo("2025-02-01"))
            .body("operativaUppgifter[0].utford", equalTo("2025-02-02"));
   }

   @Test
   void getAllTasks_returns502WhenOulReturns200WithInvalidBody()
   {
      OulManagementWireMock.server.stubFor(
            get(urlPathEqualTo("/uppgifter"))
                  .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("<html>")));

      given()
            .when().get("/admin/tasks")
            .then()
            .statusCode(502)
            .body("error", equalTo("Upstream response error"));
   }

   @Test
   void getAllTasks_returns502WhenOulReturnsNullTotal()
   {
      OulManagementWireMock.server.stubFor(
            get(urlPathEqualTo("/uppgifter"))
                  .willReturn(okJson("""
                        {"total": null, "items": []}
                        """)));

      given()
            .when().get("/admin/tasks")
            .then()
            .statusCode(502)
            .body("error", equalTo("Upstream response error"));
   }

   @Test
   void getAllTasks_returns502WhenOulReturnsNullRequiredField()
   {
      OulManagementWireMock.server.stubFor(
            get(urlPathEqualTo("/uppgifter"))
                  .willReturn(okJson("""
                        {
                          "total": 1,
                          "items": [{
                            "uppgift_id": "2d3e4f5a-6b7c-4d8e-9f0a-1b2c3d4e5f6a",
                            "handlaggning_id": "8e9f0a1b-2c3d-4e4f-8a5b-6c7d8e9f0a1b",
                            "skapad": "2025-01-10",
                            "status": null,
                            "regel": "RTF_MANUELL",
                            "roll": "Handläggning",
                            "beskrivning": "Test",
                            "verksamhetslogik": "VAB",
                            "url": "",
                            "individer": [],
                            "handlaggar_id": null,
                            "planerad_till": null,
                            "utford": null,
                            "erbjudande": {"id": "e1", "namn": "Erbjudande 1"}
                          }]
                        }
                        """)));

      given()
            .when().get("/admin/tasks")
            .then()
            .statusCode(502)
            .body("error", equalTo("Upstream response error"));
   }

   @Test
   void getAktivSorteringsordning_returns502WhenOulReturnsNullNamn()
   {
      OulManagementWireMock.server.stubFor(
            get(urlPathEqualTo("/sorteringsordning/aktiv"))
                  .willReturn(okJson("""
                        {
                          "id": "9eb21405-435a-41f0-af6e-69a42f37c3a9",
                          "skapad": "2026-06-01T10:00:00Z",
                          "namn": null,
                          "entries": [
                            {
                              "sort_by": {"field": "skapad", "direction": "desc"}
                            }
                          ]
                        }
                        """)));

      given()
            .when().get("/admin/sorteringsordning/aktiv")
            .then()
            .statusCode(502)
            .body("error", equalTo("Upstream response error"));
   }

   @Test
   void unassignUppgift_acceptsNonJsonContentType()
   {
      var uppgiftId = UUID.randomUUID();

      OulManagementWireMock.server.stubFor(
            post(urlPathEqualTo("/uppgifter/" + uppgiftId + "/unassign"))
                  .willReturn(okJson("""
                        {
                          "uppgift_id": "%s",
                          "handlaggning_id": "a6ed5647-8e8c-4144-b773-7381b696df83",
                          "skapad": "2025-01-10",
                          "status": "Ny",
                          "regel": "RTF_MANUELL",
                          "roll": "Handläggning",
                          "beskrivning": "Test",
                          "verksamhetslogik": "VAB",
                          "url": "",
                          "individer": [],
                          "handlaggar_id": null,
                          "planerad_till": null,
                          "utford": null,
                          "erbjudande": {"id": "e1", "namn": "Erbjudande 1"}
                        }
                        """.formatted(uppgiftId))));

      given()
            .contentType("text/plain")
            .body("ignored")
            .when().post("/admin/tasks/" + uppgiftId + "/unassign")
            .then()
            .statusCode(200)
            .body("uppgiftId", equalTo(uppgiftId.toString()));

      OulManagementWireMock.server.verify(1, postRequestedFor(urlPathEqualTo("/uppgifter/" + uppgiftId + "/unassign")));
   }

   @Test
   void readiness_reportsOulUpWhenOulResponds()
   {
      OulManagementWireMock.server.stubFor(
            head(urlEqualTo("/"))
                  .willReturn(aResponse().withStatus(200)));

      given()
            .when().get("/q/health/ready")
            .then()
            .statusCode(200)
            .body("checks.find { it.name == 'oul-backend' }.status", equalTo("UP"));
   }

   @Test
   void readiness_reportsOulDownWhenOulReturns503()
   {
      OulManagementWireMock.server.stubFor(
            head(urlEqualTo("/"))
                  .willReturn(aResponse().withStatus(503)));

      given()
            .when().get("/q/health/ready")
            .then()
            .statusCode(503)
            .body("checks.find { it.name == 'oul-backend' }.status", equalTo("DOWN"))
            .body("checks.find { it.name == 'oul-backend' }.data.status", equalTo(503));
   }

   @Test
   void getSorteringsordning_returns404WithErrorBodyWhenIdIsNotUuid()
   {
      given()
            .when().get("/admin/sorteringsordning/not-a-uuid")
            .then()
            .statusCode(404)
            .body("error", equalTo("Not Found"));

      OulManagementWireMock.server.verify(0, getRequestedFor(urlPathMatching("/sorteringsordning/.*")));
   }

   @Test
   void getAllTasks_returns502WhenOulClosesConnectionMidBody()
   {
      OulManagementWireMock.server.stubFor(
            get(urlPathEqualTo("/uppgifter"))
                  .willReturn(aResponse().withFault(Fault.MALFORMED_RESPONSE_CHUNK)));

      given()
            .when().get("/admin/tasks")
            .then()
            .statusCode(502)
            .body("error", equalTo("Upstream unavailable"));
   }

   @Test
   void getSorteringsordning_mapsAllConstraintTypesFromOul()
   {
      OulManagementWireMock.server.stubFor(
            get(urlPathEqualTo("/sorteringsordning/f47ac10b-0001-0001-0001-000000000002"))
                  .willReturn(okJson("""
                        {
                          "id": "f47ac10b-0001-0001-0001-000000000002",
                          "skapad": "2026-06-01T10:00:00Z",
                          "namn": "alla constraints",
                          "entries": [
                            {
                              "constraints": [
                                {"field": "regel", "operator": "eq", "value": "RTF_MANUELL"},
                                {"field": "beskrivning", "operator": "contains", "value": "hund"},
                                {"field": "skapad", "operator": "between", "from": "2026-06-01", "to": "2026-06-30"},
                                {"field": "planerad_till", "operator": "offset_to_now", "offset": "-7d"}
                              ],
                              "sort_by": {"field": "planerad_till", "direction": "desc"}
                            }
                          ]
                        }
                        """)));

      given()
            .when().get("/admin/sorteringsordning/f47ac10b-0001-0001-0001-000000000002")
            .then()
            .statusCode(200)
            .body("entries[0].constraints", hasSize(4))
            .body("entries[0].constraints[0].field", equalTo("regel"))
            .body("entries[0].constraints[0].operator", equalTo("eq"))
            .body("entries[0].constraints[0].value", equalTo("RTF_MANUELL"))
            .body("entries[0].constraints[1].field", equalTo("beskrivning"))
            .body("entries[0].constraints[1].operator", equalTo("contains"))
            .body("entries[0].constraints[1].value", equalTo("hund"))
            .body("entries[0].constraints[2].field", equalTo("skapad"))
            .body("entries[0].constraints[2].operator", equalTo("between"))
            .body("entries[0].constraints[2].from", equalTo("2026-06-01"))
            .body("entries[0].constraints[2].to", equalTo("2026-06-30"))
            .body("entries[0].constraints[3].field", equalTo("planerad_till"))
            .body("entries[0].constraints[3].operator", equalTo("offset_to_now"))
            .body("entries[0].constraints[3].offset", equalTo("-7d"))
            .body("entries[0].sortBy.field", equalTo("planerad_till"))
            .body("entries[0].sortBy.direction", equalTo("desc"));
   }
}
