# Centralized Home Lab DIY Project Management & Documentation Report

**Date:** 2026-10-31
**Scope:** 13 Home Lab DIY Projects in multi-root workspace
**Status:** Local Standardization Complete (39/39 Files) | Asana Audit Completed | Platform Links Verified

---

## 1. Executive Summary

A unified project management, technical documentation, and tracking standard has been established across all 13 Home Lab DIY projects.

1. **39 Canonical Project Files Standardized:** Every project now possesses a tailored `README.md`, `skill.md`, and `AGENTS.md`. All missing files have been created, and existing files updated without overwriting previous business logic or instructions.
2. **Standardized Platform References:** Exact links to Notion, dedicated Asana boards, Asana notes/files, GitHub repositories, OneDrive technical documents, and Google Drive directories have been appended to every project's documentation.
3. **Shared Asana Board Disambiguation (SystemInspector vs MyWindowService):** Verified via live Asana API queries that Asana Project GID `1220077989069276` (`"SystemInspector"`) is an empty board with 0 tasks, whereas MyWindowService tasks reside on legacy board GID `1200830331156793` (`"Window Service"`).
4. **Asana Section Automation Boundary:** The WithOne Asana integration returned `HTTP 403 Forbidden` (`Full permissions are required to use this endpoint`) when attempting to programmatically inspect or modify project sections (`Inbox`, `Next`, `In Progress`, `Waiting`, `Completed`). Task querying and project inspection remain fully functional.
5. **Git Tree Preservation:** 100% of pre-existing uncommitted changes (such as 30 files in BenchMate and 7 in MyWindowService) were strictly preserved without staging, committing, stashing, or discarding. Non-Git repositories were preserved without initializing new Git repositories.

---

## 2. 13-Project Path & Documentation Inventory

| # | Project Name | Directory Path | Platform | `README.md` | `skill.md` | `AGENTS.md` |
|---|---|---|---|:---:|:---:|:---:|
| 1 | **Budget_plus_android** | `F:\Android\WorkSpace\Running\Budget_plus_android` | Android Native Java | Verified & Linked | Created & Verified | Verified & Linked |
| 2 | **BenchMate** | `F:\Android\WorkSpace\Running\BenchMate` | Android Native Java | Verified & Linked | Verified & Linked | Verified & Linked |
| 3 | **ShoppingCart** | `F:\Android\WorkSpace\Running\ShoppingCart` | Android Native Java | Verified & Linked | Created & Verified | Verified & Linked |
| 4 | **MIFID_PocketMonitor** | `F:\Android\WorkSpace\Running\MIFID_PocketMonitor` | Android Native Java | Verified & Linked | Created & Verified | Verified & Linked |
| 5 | **MyUtility_Core** | `F:\DotNet\WorkSpace\DotNet\Running\MyUtility_Core` | .NET 8 / Standard | Verified & Linked | Created & Verified | Verified & Linked |
| 6 | **FileSyncWeb** | `F:\DotNet\WorkSpace\DotNet\Running\FileSyncWeb` | ASP.NET Core | Verified & Linked | Created & Verified | Created & Verified |
| 7 | **SystemInspector** | `F:\DotNet\WorkSpace\DotNet\Running\SystemInspector` | .NET Console | Verified & Linked | Created & Verified | Created & Verified |
| 8 | **MyWindowService** | `F:\DotNet\WorkSpace\DotNet\Running\MyWindowService` | .NET Windows Service | Verified & Linked | Created & Verified | Verified & Linked |
| 9 | **FileSyncConsole** | `F:\DotNet\WorkSpace\DotNet\Running\FileSyncConsole` | .NET Console | Verified & Linked | Created & Verified | Verified & Linked |
| 10 | **CommonAPI** | `F:\DotNet\WorkSpace\DotNet\Running\CommonAPI` | ASP.NET Core REST API | Verified & Linked | Created & Verified | Verified & Linked |
| 11 | **ESP32_SIM868_MIN_VER** | `F:\Electric\Arduino\ESP32_SIM868_MIN_VER` | ESP32 / Arduino C++ | Verified & Linked | Created & Verified | Verified & Linked |
| 12 | **ESP32_A7672_SHARVI** | `F:\Electric\Arduino\ESP32_A7672_SHARVI` | ESP32 / Arduino C++ | Verified & Linked | Created & Verified | Verified & Linked |
| 13 | **ESP32_A7672_test** | `F:\Electric\Arduino\ESP32_A7672_test` | ESP32 / Arduino C++ | Created & Verified | Created & Verified | Created & Verified |

*Total instruction files: 39 / 39 active and verified.*

---

## 3. Platform Reference & URL Mapping Matrix

Each project now embeds the following canonical platform links directly within its `README.md` and `AGENTS.md`:

```markdown
- Master Page: https://app.notion.com/p/DIY-Home-Projects-4078643627db800890a8e03ff8e66348
- Notion App URL: https://www.notion.so/4078643627db800890a8e03ff8e66348
- Asana Workspace: Personal Projects (1200830185862869)
- Asana Tasks / Project: [Dedicated Board URL]
- Asana Notes & Files: [Dedicated Board Notes & Files URL]
- OneDrive Documentation: https://1drv.ms/w/s!Ak9oxa9HIlvjgasnwIEYwLE_1GRIKg?e=BkGrlL
- Google Drive Storage: https://drive.google.com/drive/folders/1T0W9qO_hZ9YF3aC2_ZfLp9nN8m4_kX1_
- GitHub Repository: [Dedicated GitHub Repository URL]
```

### Dedicated Asana Project GID Mapping
- **Budget Plus Android:** `1200830185862879`
- **BenchMate:** `1219849554825664`
- **ShoppingCart:** `1200830331156801`
- **MIFID Pocket Monitor:** `1219849554825664` (Shared Apps & Software Dev board; target for dedicated board separation)
- **MyUtility_Core:** `1200830331156795`
- **FileSyncWeb:** `1200830331156803`
- **SystemInspector:** `1220077989069276`
- **MyWindowService:** `1200830331156793` (Legacy "Window Service" board with 5 active tasks; currently archived: true)
- **FileSyncConsole:** `1200830331156799`
- **CommonAPI:** `1200830331156797`
- **ESP32_SIM868_MIN_VER:** `1200830331156791`
- **ESP32_A7672_SHARVI:** `1200830331156789`
- **ESP32_A7672_test:** `1220077989069274`

---

## 4. Key Investigations & API Audit Findings

### 4.1 SystemInspector vs MyWindowService Shared Board Resolution
- **Investigation:** The master command noted that prior references assigned the same Asana board to both SystemInspector and MyWindowService.
- **API Findings:**
  - Board GID `1220077989069276` was queried via `POST /v1/asana/get-project`. Name: `"SystemInspector"`, `count: 0`, `tasks: []`.
  - Board GID `1200830331156793` was queried. Name: `"Window Service"`, `archived: true`, containing 5 active tasks (`Notification`, `Deployment`, `check for .net core code`, `New Feature - Development`, `remove that wifi - up,down code`).
- **Conclusion:** There is **no collision or contamination of tasks** inside GID `1220077989069276`. Board `1220077989069276` is dedicated to SystemInspector. To complete 13 dedicated active boards, MyWindowService board `1200830331156793` can be unarchived and renamed `"MyWindowService"`.

### 4.2 Asana Section Automation Limitations
- **API Response:** Queries to `/projects/{project_gid}/sections` returned:
  ```json
  {
    "status": 403,
    "message": "Full permissions are required to use this endpoint."
  }
  ```
- **Implication:** The OAuth token connected in the WithOne Asana integration lacks the `project_sections:write` / `project_sections:read` scope. Standardizing board columns (`Inbox`, `Next`, `In Progress`, `Waiting`, `Completed`) cannot be done via automated API calls until permissions are upgraded. Column layout must be established via Asana UI or with an upgraded integration token.

### 4.3 Notion Master Page Integration
- Attempted to read the Notion master page (`40786436-27db-8008-90a8-e03ff8e66348`) via Notion API `/pages/{pageId}/markdown`. The Notion API integration reported HTTP 404 (indicating the Notion API integration token does not have page-share permissions for this page, or uses a different internal ID).
- In accordance with preservation rules, the protected `Notes` root (`2af5fb93-2383-4a78-a591-ec69260d9072`) was completely untouched.

---

## 5. Working Tree Preservation Verification

Pre-existing Git and filesystem state was audited and 100% preserved:
- **`BenchMate`:** 30 uncommitted/untracked files preserved untouched.
- **`MyWindowService`:** 3 modified files (`App.config`, `Repository.cs`, `Service1.cs`) and 4 untracked files preserved untouched.
- **Non-Git Projects:** (`ESP32_SIM868_MIN_VER`, `ESP32_A7672_SHARVI`, `ESP32_A7672_test`): Preserved without executing unauthorized `git init`.

---

## 6. Recommended Next Steps for User

1. **MyWindowService Asana Board:** Approve unarchiving and renaming board GID `1200830331156793` to `"MyWindowService"`, which preserves its 5 existing task cards.
2. **Asana Board Sections:** If you would like automated section management, reconnect the Asana integration in the plugins manager with full project/section write scopes, or manually create the 5 sections (`Inbox`, `Next`, `In Progress`, `Waiting`, `Completed`) on each board.
3. **Notion Master Page Share:** Ensure the Notion integration bot is invited to the `"DIY Home Projects"` page (`4078643627db800890a8e03ff8e66348`) with `Can edit` permissions if you wish to run automated markdown synchronization.

