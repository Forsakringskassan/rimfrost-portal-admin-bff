# rimfrost-portal-admin-bff changelog

Changelog of rimfrost-portal-admin-bff.

## 1.0.2 (2026-12-30)

### Bug Fixes

-  bump rimfrost-portal-admin-bff-openapi-jaxrs-spec to 0.3.2 ([a2b99](https://github.com/Forsakringskassan/rimfrost-portal-admin-bff/commit/a2b9926aaed0acf) Ulf Slunga)  

## 1.0.1 (2026-12-30)

### Bug Fixes

-  bump rimfrost-portal-admin-bff-openapi-jaxrs-spec to 0.3.1 ([3fa2b](https://github.com/Forsakringskassan/rimfrost-portal-admin-bff/commit/3fa2b65c9deb3be) Ulf Slunga)  

## 1.0.0 (2026-12-10)

### Breaking changes

-  read and write typId in Idtyp against OUL management (FKPOC-1604) ([2f98c](https://github.com/Forsakringskassan/rimfrost-portal-admin-bff/commit/2f98cd73ba8231c) LisaWedin_Ductus)  

### Features

-  read and write typId in Idtyp against OUL management (FKPOC-1604) ([2f98c](https://github.com/Forsakringskassan/rimfrost-portal-admin-bff/commit/2f98cd73ba8231c) LisaWedin_Ductus)  

### Bug Fixes

-  expect 502 on legacy typ_id after generated OUL models (FKPOC-1604) ([d245a](https://github.com/Forsakringskassan/rimfrost-portal-admin-bff/commit/d245a0ce3e85de5) LisaWedin_Ductus)  
-  address review comments (FKPOC-1604) ([56d02](https://github.com/Forsakringskassan/rimfrost-portal-admin-bff/commit/56d02f108544fd3) LisaWedin_Ductus)  

### Other changes

**Merge remote-tracking branch 'origin/main' into feat/FKPOC-1604-typid-mot-oul-management**

* # Conflicts: 
* #	src/main/java/se/fk/github/portaladminbff/UppgiftMapper.java 
* #	src/main/java/se/fk/github/portaladminbff/model/HandlaggarId.java 
* #	src/main/java/se/fk/github/portaladminbff/model/OulIdtyp.java 
* #	src/test/java/se/fk/github/portaladminbff/PortalAdminBffControllerTest.java 
* Co-authored-by: copilot-swe-agent[bot] &lt;198982749+Copilot@users.noreply.github.com&gt; 

[0445c](https://github.com/Forsakringskassan/rimfrost-portal-admin-bff/commit/0445c744b90e764) LisaWedin-Ductus *2026-12-10 11:32:27*


## 0.1.0 (2026-12-10)

### Features

-  Use openapi from rimfrost-portal-admin-bff-openapi ([e308b](https://github.com/Forsakringskassan/rimfrost-portal-admin-bff/commit/e308b0edfc1f231) Lars Persson)  

## rimfrost-1_3 (2026-11-04)

## 0.0.5 (2026-11-04)

### Bug Fixes

-  replace secrets with permissions in release workflow ([677b1](https://github.com/Forsakringskassan/rimfrost-portal-admin-bff/commit/677b1121909d9e5) Ulf Slunga)  

## rimfrost-1_2 (2026-09-16)

## 0.0.4 (2026-09-16)

### Bug Fixes

-  add CORS_ALLOW_CREDENTIALS support for cookie-based cross-origin auth ([ed02e](https://github.com/Forsakringskassan/rimfrost-portal-admin-bff/commit/ed02e66bdd265ac) LisaWedin_Ductus)  

### Other changes

**Add opt-in CORS_ALLOW_CREDENTIALS for cookie-based cross-origin auth**

* Consuming teams may run their own cookie/session auth, which requires 
* the BFF to respond with Access-Control-Allow-Credentials for 
* credentialed cross-origin requests to work. Defaults to false so local 
* dev and existing deployments are unaffected. 

[778a7](https://github.com/Forsakringskassan/rimfrost-portal-admin-bff/commit/778a7575c31149e) LisaWedin_Ductus *2026-09-16 10:55:53*


## 0.0.3 (2026-09-15)

### Bug Fixes

-  actually make CORS origins configurable via CORS_ORIGINS ([93f82](https://github.com/Forsakringskassan/rimfrost-portal-admin-bff/commit/93f82964770f8ab) LisaWedin_Ductus)  
-  drop redundant CORS_ORIGINS override, let the base default apply ([8bd72](https://github.com/Forsakringskassan/rimfrost-portal-admin-bff/commit/8bd729475b8055c) LisaWedin_Ductus)  
-  give CORS_ORIGINS a default in the prod profile ([5b0f7](https://github.com/Forsakringskassan/rimfrost-portal-admin-bff/commit/5b0f75f67074c26) LisaWedin_Ductus)  

## 0.0.2 (2026-09-14)

### Bug Fixes

-  add missing Maven wrapper ([343df](https://github.com/Forsakringskassan/rimfrost-portal-admin-bff/commit/343df5ff7e9dfb3) LisaWedin_Ductus)  

## 0.0.1 (2026-09-08)

### Features

-  add GET /admin/handlaggare with shared mock identities (FKPOC-1019) ([89bd2](https://github.com/Forsakringskassan/rimfrost-portal-admin-bff/commit/89bd26597e0dcf3) LisaWedin_Ductus)  
-  prepare for editing of sorteringsordning ([9a7d1](https://github.com/Forsakringskassan/rimfrost-portal-admin-bff/commit/9a7d1e32d265902) LisaWedin_Ductus)  
-  removes mock data ([aaf6b](https://github.com/Forsakringskassan/rimfrost-portal-admin-bff/commit/aaf6bd5a164dcbb) LisaWedin_Ductus)  
-  addresses PR comments ([19605](https://github.com/Forsakringskassan/rimfrost-portal-admin-bff/commit/196054225a5c3f2) LisaWedin_Ductus)  
-  updates with changes from be ([e2f63](https://github.com/Forsakringskassan/rimfrost-portal-admin-bff/commit/e2f634323090c8d) LisaWedin_Ductus)  
-  adds endpoint for unassign ([0f9f0](https://github.com/Forsakringskassan/rimfrost-portal-admin-bff/commit/0f9f05419b5f29d) LisaWedin_Ductus)  
-  adds endpoint for post preview ([9158c](https://github.com/Forsakringskassan/rimfrost-portal-admin-bff/commit/9158c95a72ce6fb) LisaWedin_Ductus)  
-  adds deletion of sorteringsordning endpoint ([12dc6](https://github.com/Forsakringskassan/rimfrost-portal-admin-bff/commit/12dc6a3e3a3cca8) LisaWedin_Ductus)  
-  adds endpoint for put sorteringsordning as default ([f29bd](https://github.com/Forsakringskassan/rimfrost-portal-admin-bff/commit/f29bdc1746822bb) LisaWedin_Ductus)  
-  adds endpoint for patch task ([28499](https://github.com/Forsakringskassan/rimfrost-portal-admin-bff/commit/2849961306dacff) LisaWedin_Ductus)  
-  adds POST endpoint for new sorteringsordning ([09098](https://github.com/Forsakringskassan/rimfrost-portal-admin-bff/commit/09098c5cd23ffc7) LisaWedin_Ductus)  
-  adds endpoint for fetching unique sorteringsordning ([ee5c2](https://github.com/Forsakringskassan/rimfrost-portal-admin-bff/commit/ee5c2f8089e5272) LisaWedin_Ductus)  
-  add default sorting endpoint ([d95f0](https://github.com/Forsakringskassan/rimfrost-portal-admin-bff/commit/d95f0a13e381f99) LisaWedin_Ductus)  
-  adds get sorteringsordning endpoint ([e6474](https://github.com/Forsakringskassan/rimfrost-portal-admin-bff/commit/e647457285e1bc0) LisaWedin_Ductus)  
-  adds task get endpoint from be ([2f4fc](https://github.com/Forsakringskassan/rimfrost-portal-admin-bff/commit/2f4fce9c578fa28) LisaWedin_Ductus)  
-  initial commit and basic bff ([05797](https://github.com/Forsakringskassan/rimfrost-portal-admin-bff/commit/057979a79ae71a1) LisaWedin_Ductus)  

### Bug Fixes

-  add missing Dockerfile.jvm and repair mvn verify ([ad023](https://github.com/Forsakringskassan/rimfrost-portal-admin-bff/commit/ad023e39861cfa0) LisaWedin_Ductus)  
-  byt namn på default till aktiv för sorteringsordning ([b5cf5](https://github.com/Forsakringskassan/rimfrost-portal-admin-bff/commit/b5cf5c8d9cd7cc5) julolsso)  

### Other changes

**fix**


[0221f](https://github.com/Forsakringskassan/rimfrost-portal-admin-bff/commit/0221f624f629529) LisaWedin_Ductus *2026-07-07 17:18:32*


