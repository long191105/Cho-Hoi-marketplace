# Graph Report - student-parttime-marketplace  (2026-11-30)

## Corpus Check
- 242 files · ~295,489 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 43 file(s) not represented in the graph (top: .woff2 10, (none) 9, .drawio 8)

## Summary
- 2607 nodes · 8654 edges · 97 communities (59 shown, 38 thin omitted)
- Extraction: 83% EXTRACTED · 17% INFERRED · 0% AMBIGUOUS · INFERRED: 1484 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `b59a692a`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- instant
- ChatServiceTest.java
- MarketplaceApi
- InboxPage
- .requireUser
- App.tsx
- UserReport
- org.junit.jupiter.params.ParameterizedTest
- package.json
- JwtService
- SellPage.tsx
- .updateAdminStatus
- ListingServiceTest.java
- org.springframework.transaction.annotation.Transactional
- Listing
- ChatController
- AdminReportAction
- ChatWebSocketHandler.java
- list
- ListingResponse
- SecurityConfig.java
- .process
- UserNotification
- ChatWebSocketHandler
- CallIceServerService.java
- .findByEmailIgnoreCase
- compilerOptions
- org.springframework.data.domain.Page
- .verify
- org.springframework.data.jpa.repository.JpaRepository
- .getRole
- compilerOptions
- sloplint.mjs
- SecurityRouteMatrixTest
- refcheck.mjs
- ListingDraftServiceTest
- ListingDraftRequest.java
- ReportButton.tsx
- tsconfig.json
- com.example:demo
- theme.mjs
- report
- resolveVars
- getAttr
- App
- ref_node_fs
- parseColor
- Category
- sloplint-render.mjs
- capture.mjs
- UserReportStatus
- .getEmail
- install.mjs
- MyListingsPage.tsx
- AuthService
- ListingDraftRequest
- clsLits
- twGroup
- picture.mjs
- SellDropdown
- imagegen.mjs
- com.example.demo.model.UserAccount
- checkTailwind
- ListingReportRepository
- AdminPage
- install-hook.mjs
- interface
- tailwind-fail/Hero.tsx
- HealthController
- Feature.vue
- Listing
- AuthService.java
- ChatWebSocketConfig.java
- org.springframework.http.ResponseEntity
- DemoApplication.java
- AdminStatsResponse.java
- vercel.json
- AbstractSecuredMvcTest
- ListingService
- ContactDataExposureHttpTest.java
- BrevoEmailServiceTest.java
- org.junit.jupiter.api.Tag
- UserAccount
- org.junit.jupiter.api.Tag
- AdminControllerHttpTest
- UserReportSourceType
- org.springframework.stereotype.Service
- UserAccountRepository
- AuthController

## God Nodes (most connected - your core abstractions)
1. `UserAccount` - 127 edges
2. `report()` - 90 edges
3. `App()` - 72 edges
4. `ListingServiceTest` - 69 edges
5. `MarketplaceApi` - 63 edges
6. `Listing` - 53 edges
7. `ChatServiceTest` - 49 edges
8. `ChatService` - 48 edges
9. `ListingService` - 47 edges
10. `InboxPage()` - 47 edges

## Surprising Connections (you probably didn't know these)
- `handleSaveDraft()` --indirect_call--> `photos()`  [INFERRED]
  frontend/src/pages/SellPage.tsx → .agents/skills/hallmark/scripts/theme.mjs
- `FavoritesPageProps` --references--> `Listing`  [EXTRACTED]
  frontend/src/pages/FavoritesPage.tsx → frontend/src/domain/Listing.ts
- `ReportButtonProps` --references--> `MarketplaceApi`  [EXTRACTED]
  frontend/src/components/ReportButton.tsx → frontend/src/services/MarketplaceApi.ts
- `ListingDetailPageProps` --references--> `MarketplaceApi`  [EXTRACTED]
  frontend/src/pages/ListingDetailPage.tsx → frontend/src/services/MarketplaceApi.ts
- `App()` --calls--> `ListingDetailPage()`  [EXTRACTED]
  frontend/src/App.tsx → frontend/src/pages/ListingDetailPage.tsx

## Import Cycles
- None detected.

## Communities (97 total, 38 thin omitted)

### Community 0 - "instant"
Cohesion: 0.08
Nodes (8): ChatReviewResponse, ChatReview, ChatSale, ListingDraft, UserFollow, ChatReviewRepository, ChatSaleRepository, UserFollowRepository

### Community 4 - "InboxPage"
Cohesion: 0.08
Nodes (45): ActiveCallState, CallHistoryMessage(), CallSignalEvent, CallState, ChatProductContext, ConnectionState, createCoordinatesMapUrl(), formatCallDuration() (+37 more)

### Community 6 - "App.tsx"
Cohesion: 0.04
Nodes (65): HeroProps, api, AppNavigationEntry, authenticateWithGoogle(), authenticationRequiredViews, isAppView(), NavigationOptions, ChoHoiWordmark() (+57 more)

### Community 7 - "UserReport"
Cohesion: 0.13
Nodes (8): UserReportSubmittedResponse, UserReport, UserReportReason, HARASSMENT, OTHER, PROHIBITED_ITEM, SCAM, SPAM

### Community 9 - "package.json"
Cohesion: 0.08
Nodes (34): devDependencies, eslint@^10.10.0, @eslint/js@^10.0.1, eslint-plugin-react-hooks@^7.1.1, eslint-plugin-react-refresh@^0.5.6, globals@^17.12.0, @types/node@^24.13.3, @types/react@^19.2.18 (+26 more)

### Community 11 - "SellPage.tsx"
Cohesion: 0.08
Nodes (36): ListingCard(), ListingDetailPreview(), ListingDetailPreviewProps, PreviewPhoto, categories, categoryImages, CategoryOption, featuredCategoryImages (+28 more)

### Community 13 - "ListingServiceTest.java"
Cohesion: 0.13
Nodes (3): UserNotificationService, SearchCall, UserNotificationServiceTest

### Community 14 - "org.springframework.transaction.annotation.Transactional"
Cohesion: 0.10
Nodes (11): ChatMessageResponse, ChatConversation, ChatMessage, ChatMessageType, CALL, IMAGE, LOCATION, MISSED_CALL (+3 more)

### Community 15 - "Listing"
Cohesion: 0.08
Nodes (15): ListingCardProps, seedListings, Listing, ListingCondition, ListingData, ListingStatus, ListingDetailPageProps, ListingsTab (+7 more)

### Community 16 - "ChatController"
Cohesion: 0.21
Nodes (4): ChatController, ChatConversationResponse, ChatReviewStatusResponse, RequiredParameterFixtureController

### Community 17 - "AdminReportAction"
Cohesion: 0.40
Nodes (4): AdminReportAction, DISMISS, LOCK_USER, REMOVE_LISTING

### Community 19 - "list"
Cohesion: 0.14
Nodes (6): CategoryController, NotificationController, ReportController, CreateReportRequest, UserProfileController, UpdateAvatarRequest

### Community 20 - "ListingResponse"
Cohesion: 0.26
Nodes (3): ListingController, CreateListingRequest, ListingResponse

### Community 21 - "SecurityConfig.java"
Cohesion: 0.10
Nodes (3): MarketplaceUserDetailsService, SecurityConfig, SecurityConfigTest

### Community 22 - ".process"
Cohesion: 0.12
Nodes (7): AdminReportResponse, ListingReportSubmittedResponse, ListingReport, ListingReportStatus, DISMISSED, OPEN, RESOLVED

### Community 23 - "UserNotification"
Cohesion: 0.10
Nodes (10): NotificationFeedResponse, UserNotificationResponse, UserNotification, UserNotificationType, ACCOUNT_STATUS, LISTING_APPROVED, LISTING_REJECTED, NEW_MESSAGE (+2 more)

### Community 26 - ".findByEmailIgnoreCase"
Cohesion: 0.24
Nodes (4): AccountStatus, ACTIVE, LOCKED, AdminAccountInitializerTest

### Community 27 - "compilerOptions"
Cohesion: 0.10
Nodes (19): compilerOptions, allowArbitraryExtensions, allowImportingTsExtensions, erasableSyntaxOnly, jsx, lib, module, moduleDetection (+11 more)

### Community 28 - "org.springframework.data.domain.Page"
Cohesion: 0.10
Nodes (11): AdminUserReportResponse, ListingStatus, ACTIVE, DELETED, EXPIRED, HIDDEN, PENDING, REJECTED (+3 more)

### Community 33 - "compilerOptions"
Cohesion: 0.12
Nodes (16): compilerOptions, allowImportingTsExtensions, erasableSyntaxOnly, lib, module, moduleDetection, noEmit, noFallthroughCasesInSwitch (+8 more)

### Community 34 - "sloplint.mjs"
Cohesion: 0.03
Nodes (72): ANSWERED, APP_SKIP, args, BUILD_DIRS, check25(), check62(), check76(), CHECKS (+64 more)

### Community 35 - "SecurityRouteMatrixTest"
Cohesion: 0.12
Nodes (13): JwtAuthenticationFilterTest, SecurityRouteMatrixTest, Access, ADMIN, AUTHENTICATED, PUBLIC, Actor, ADMIN (+5 more)

### Community 36 - "refcheck.mjs"
Cohesion: 0.04
Nodes (47): args, AS_JSON, BY_BASE, CANON, catalogFaces, clean, exemplarDir, expectations (+39 more)

### Community 40 - "ReportButton.tsx"
Cohesion: 0.07
Nodes (26): AppDialogContextValue, useAppDialog(), reasons, ReportButton(), ReportButtonProps, ReportContext, ReportModal(), addEvidence() (+18 more)

### Community 43 - "theme.mjs"
Cohesion: 0.09
Nodes (51): addLog(), ADJUST, args, ASK, BASE_CUSTOM, buildIndex(), check(), contrastOf() (+43 more)

### Community 44 - "report"
Cohesion: 0.08
Nodes (40): applyWaivers(), appSkip(), baseGate(), check10(), check10Motion(), check11(), check15(), check17() (+32 more)

### Community 45 - "resolveVars"
Cohesion: 0.11
Nodes (39): baseSelector(), check1(), check11Lift(), check12(), check15Fade(), check23(), check24a(), check37() (+31 more)

### Community 46 - "getAttr"
Cohesion: 0.12
Nodes (35): accentedHeads(), accentedWordInHero(), ancestorMap(), capsRatio(), check28(), check3(), check30(), check33() (+27 more)

### Community 47 - "App"
Cohesion: 0.10
Nodes (34): App(), authenticationSucceeded(), changeStatus(), connectToBackend(), createListing(), editSavedDraft(), enterAdminRoute(), getCurrentNavigationEntry() (+26 more)

### Community 48 - "ref_node_fs"
Cohesion: 0.13
Nodes (10): globalRoot(), script, png, script, main(), OK(), script, dir (+2 more)

### Community 49 - "parseColor"
Cohesion: 0.11
Nodes (30): bannedGradient(), check2(), check29Glow(), check48(), check65(), check7(), firstFamily(), gradientHues() (+22 more)

### Community 50 - "Category"
Cohesion: 0.10
Nodes (6): CategoryInitializer, CategoryResponse, Category, CategoryRepository, CategoryService, CategoryServiceTest

### Community 51 - "sloplint-render.mjs"
Cohesion: 0.18
Nodes (21): CHROMES, contrast(), focusRing(), frames(), hideStyles(), inventory(), isUrl(), lineBreaks() (+13 more)

### Community 52 - "capture.mjs"
Cohesion: 0.10
Nodes (15): argv, chrome, CHROMES, HERE, isUrl, made, out, roots (+7 more)

### Community 53 - "UserReportStatus"
Cohesion: 0.13
Nodes (7): UserReportStatus, CLEARED, INVESTIGATING, PENDING, REJECTED, RESOLVED, REVIEWED

### Community 54 - ".getEmail"
Cohesion: 0.08
Nodes (5): UpdateUserStatusRequest, PhoneResponse, UserProfileResponse, UserProfileIdorHttpTest, JwtTestTokens

### Community 55 - "install.mjs"
Cohesion: 0.13
Nodes (14): args, copyDir(), DRY, explicit, FLAGS, has(), HERE, HOME (+6 more)

### Community 56 - "MyListingsPage.tsx"
Cohesion: 0.09
Nodes (13): dependencies, lucide-react@^1.48.0, react@^19.2.8, react-dom@^19.2.8, @react-oauth/google@^0.13.5, AppDialogContext, AppDialogProvider(), DialogRequest (+5 more)

### Community 57 - "AuthService"
Cohesion: 0.18
Nodes (4): EmailRequest, MessageResponse, PendingRegistration, AuthService

### Community 58 - "ListingDraftRequest"
Cohesion: 0.22
Nodes (5): ListingDraftRequest, DraftPhoto, ListingCondition, NEW, USED

### Community 59 - "clsLits"
Cohesion: 0.24
Nodes (16): braceEnd(), classCalls(), clsLits(), cutGlued(), jsxPseudo(), el(), js(), jsScan() (+8 more)

### Community 60 - "twGroup"
Cohesion: 0.15
Nodes (16): buildContext(), buildTokens(), check26(), check27(), check34(), checkF16(), importsOf(), linksOf() (+8 more)

### Community 61 - "picture.mjs"
Cohesion: 0.13
Nodes (11): chrome, CHROMES, cssPath, HERE, out, page, roots, [slug, pageArg, yArg] (+3 more)

### Community 62 - "SellDropdown"
Cohesion: 0.20
Nodes (5): SellDropdown(), handleTriggerKeyDown(), openAt(), SellDropdownOption, SellDropdownProps

### Community 63 - "imagegen.mjs"
Cohesion: 0.15
Nodes (7): args, hash, n, prompt, stem, steps, [w, h]

### Community 65 - "checkTailwind"
Cohesion: 0.23
Nodes (12): checkComponentText(), checkTailwind(), closeIndex(), compInner(), directChildren(), tw54(), tw67(), twDataText() (+4 more)

### Community 67 - "AdminPage"
Cohesion: 0.12
Nodes (12): AdminPage(), acceptUserReport(), applyUserReportStatus(), confirmViolation(), finishInvestigation(), rejectUserReport(), formatDateInput(), formatTime() (+4 more)

### Community 68 - "install-hook.mjs"
Cohesion: 0.22
Nodes (6): args, HERE, hookEntry, ourHook(), settings, withoutOurs()

### Community 70 - "interface"
Cohesion: 0.25
Nodes (7): dependencies, interface, default_prompts, display_name, short_description, policy, allow_implicit_invocation

### Community 72 - "tailwind-fail/Hero.tsx"
Cohesion: 0.33
Nodes (3): badge, Hero(), HeroProps

### Community 77 - "AuthService.java"
Cohesion: 0.11
Nodes (3): PendingRegistrationRepository, AdminAccountInitializer, GoogleIdentityTokenVerifier

### Community 83 - "AbstractSecuredMvcTest"
Cohesion: 0.06
Nodes (9): ApiExceptionHandlerCoverageHttpTest, ListingPhoneVerticalSliceTest, OwnershipVerticalSliceTest, SecuredMvcInfrastructureTest, SurefireTestProfileSafetyTest, RequireTestProfile, TestDatasourceSafetyTest, AbstractSecuredMvcTest (+1 more)

### Community 84 - "ListingService"
Cohesion: 0.18
Nodes (8): ListingDraftRepository, CurrentUserService, ListingDraftService, ListingReportService, ListingService, AdminReportServiceTest, ListingAdminSearchTest, ListingReportServiceTest

### Community 87 - "org.junit.jupiter.api.Tag"
Cohesion: 0.08
Nodes (6): RegisterRequest, VerifyRegistrationRequest, GoogleIdentity, AuthHttpContractTest, AuthServiceAdditionalTest, AuthServiceTest

### Community 88 - "UserAccount"
Cohesion: 0.15
Nodes (4): UserAccount, UserRole, ADMIN, MEMBER

### Community 92 - "UserReportSourceType"
Cohesion: 0.40
Nodes (4): UserReportSourceType, CHAT, POST, PROFILE

### Community 94 - "org.springframework.stereotype.Service"
Cohesion: 0.16
Nodes (4): FavoriteController, Favorite, FavoriteRepository, FavoriteService

### Community 95 - "UserAccountRepository"
Cohesion: 0.12
Nodes (9): AdminController, CreateCategoryRequest, ProcessReportRequest, UpdateUserReportStatusRequest, ChatConversationRepository, ChatMessageRepository, UserAccountRepository, UserProfileService (+1 more)

### Community 98 - "AuthController"
Cohesion: 0.16
Nodes (6): AuthController, AuthResponse, GoogleLoginRequest, LoginRequest, UserSummary, AuthControllerTest

## Knowledge Gaps
- **52 isolated node(s):** `DISMISSED`, `OPEN`, `RESOLVED`, `DISMISS`, `LOCK_USER` (+47 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 540 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **38 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `SellPage()` connect `SellPage.tsx` to `SellDropdown`, `ReportButton.tsx`, `App.tsx`, `App`?**
  _High betweenness centrality (0.062) - this node is a cross-community bridge._
- **What connects `DISMISSED`, `OPEN`, `RESOLVED` to the rest of the system?**
  _52 weakly-connected nodes found - possible missing edges._
- **Should `instant` be split into smaller, more focused modules?**
  _Cohesion score 0.07658227848101266 - nodes in this community are weakly interconnected._
- **Why does `photos()` connect `theme.mjs` to `SellPage.tsx`?**
  _High betweenness centrality (0.061) - this node is a cross-community bridge._
- **Should `.getId` be split into smaller, more focused modules?**
  _Cohesion score 0.13709677419354838 - nodes in this community are weakly interconnected._
- **Why does `handleSaveDraft()` connect `SellPage.tsx` to `theme.mjs`?**
  _High betweenness centrality (0.061) - this node is a cross-community bridge._
- **Should `ChatServiceTest.java` be split into smaller, more focused modules?**
  _Cohesion score 0.1447811447811448 - nodes in this community are weakly interconnected._