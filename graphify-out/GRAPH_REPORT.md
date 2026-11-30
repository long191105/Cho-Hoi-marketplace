# Graph Report - student-parttime-marketplace  (2026-11-30)

## Corpus Check
- 242 files · ~294,722 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 43 file(s) not represented in the graph (top: .woff2 10, (none) 9, .drawio 8)

## Summary
- 2602 nodes · 8615 edges · 97 communities (61 shown, 36 thin omitted)
- Extraction: 83% EXTRACTED · 17% INFERRED · 0% AMBIGUOUS · INFERRED: 1481 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `c185597a`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- instant
- org.junit.jupiter.api.Tag
- ChatServiceTest.java
- MarketplaceApi
- InboxPage
- org.junit.jupiter.api.Test
- App.tsx
- UserReport
- org.junit.jupiter.params.ParameterizedTest
- package.json
- ListingDraftService
- SellPage.tsx
- .updateAdminStatus
- JwtTestTokens
- org.springframework.transaction.annotation.Transactional
- Listing
- org.springframework.web.bind.annotation.PostMapping
- AdminReportAction
- JwtAuthenticationFilter.java
- ListingController.java
- ListingResponse
- SecurityConfig.java
- ChatReview
- UserNotification
- ChatWebSocketHandler
- GoogleIdentityTokenVerifier.java
- UserAccountRepository
- compilerOptions
- ListingService
- ListingServiceTest
- org.springframework.data.jpa.repository.Query
- ChatMessage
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
- CategoryService.java
- sloplint-render.mjs
- capture.mjs
- UserReportStatus
- install.mjs
- MyListingsPage.tsx
- AuthService.java
- ChatConversation
- clsLits
- twGroup
- picture.mjs
- SellDropdown
- imagegen.mjs
- Category
- checkTailwind
- org.springframework.data.domain.Page
- AdminPage.tsx
- install-hook.mjs
- interface
- UserProfileResponse
- tailwind-fail/Hero.tsx
- org.springframework.web.bind.annotation.RestController
- Feature.vue
- Listing
- BrevoEmailService
- org.springframework.stereotype.Service
- ChatWebSocketConfig.java
- org.springframework.http.ResponseEntity
- DemoApplication.java
- AdminStatsResponse.java
- vercel.json
- AbstractSecuredMvcTest
- ListingServiceTest.java
- ContactDataExposureHttpTest.java
- org.junit.jupiter.api.BeforeEach
- TestDataFactory
- UserAccount
- UserReportService
- .get
- AdminControllerHttpTest
- .process
- Favorite
- AdminController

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
- `ReportButtonProps` --references--> `MarketplaceApi`  [EXTRACTED]
  frontend/src/components/ReportButton.tsx → frontend/src/services/MarketplaceApi.ts
- `AdminController` --references--> `ListingReportService`  [EXTRACTED]
  backend/demo/src/main/java/com/example/demo/controller/AdminController.java → backend/demo/src/main/java/com/example/demo/service/ListingReportService.java
- `ReportController` --references--> `ListingReportService`  [EXTRACTED]
  backend/demo/src/main/java/com/example/demo/controller/ReportController.java → backend/demo/src/main/java/com/example/demo/service/ListingReportService.java
- `ListingController` --references--> `ListingService`  [EXTRACTED]
  backend/demo/src/main/java/com/example/demo/controller/ListingController.java → backend/demo/src/main/java/com/example/demo/service/ListingService.java

## Import Cycles
- None detected.

## Communities (97 total, 36 thin omitted)

### Community 1 - "org.junit.jupiter.api.Tag"
Cohesion: 0.11
Nodes (4): RegisterRequest, VerifyRegistrationRequest, AuthHttpContractTest, AuthServiceTest

### Community 2 - "ChatServiceTest.java"
Cohesion: 0.13
Nodes (5): CategoryInitializerTest, AdminAccountInitializerTest, AuthServiceAdditionalTest, CategoryServiceTest, ListingModerationEmailListenerTest

### Community 4 - "InboxPage"
Cohesion: 0.08
Nodes (43): ActiveCallState, CallHistoryMessage(), CallSignalEvent, CallState, ChatProductContext, ConnectionState, createCoordinatesMapUrl(), formatCallDuration() (+35 more)

### Community 6 - "App.tsx"
Cohesion: 0.07
Nodes (41): api, AppNavigationEntry, authenticateWithGoogle(), authenticationRequiredViews, isAppView(), NavigationOptions, AppView, MarketplaceLayoutProps (+33 more)

### Community 7 - "UserReport"
Cohesion: 0.11
Nodes (12): UserReportSubmittedResponse, UserReport, UserReportReason, HARASSMENT, OTHER, PROHIBITED_ITEM, SCAM, SPAM (+4 more)

### Community 9 - "package.json"
Cohesion: 0.08
Nodes (34): devDependencies, eslint@^10.10.0, @eslint/js@^10.0.1, eslint-plugin-react-hooks@^7.1.1, eslint-plugin-react-refresh@^0.5.6, globals@^17.12.0, @types/node@^24.13.3, @types/react@^19.2.18 (+26 more)

### Community 10 - "ListingDraftService"
Cohesion: 0.20
Nodes (4): ListingDraftRequest, DraftPhoto, ListingDraftRepository, ListingDraftService

### Community 11 - "SellPage.tsx"
Cohesion: 0.09
Nodes (36): ListingCard(), ListingDetailPreview(), ListingDetailPreviewProps, PreviewPhoto, categories, categoryImages, CategoryOption, featuredCategoryImages (+28 more)

### Community 15 - "Listing"
Cohesion: 0.09
Nodes (10): ListingCardProps, seedListings, Listing, ListingCondition, ListingData, ListingStatus, FavoritesPageProps, ListingDetailPageProps (+2 more)

### Community 16 - "org.springframework.web.bind.annotation.PostMapping"
Cohesion: 0.17
Nodes (6): ChatController, ChatConversationResponse, ChatReviewResponse, ChatReviewStatusResponse, EmailRequest, GoogleLoginRequest

### Community 17 - "AdminReportAction"
Cohesion: 0.40
Nodes (4): AdminReportAction, DISMISS, LOCK_USER, REMOVE_LISTING

### Community 18 - "JwtAuthenticationFilter.java"
Cohesion: 0.08
Nodes (3): JwtAuthenticationFilter, JwtService, JwtServiceTest

### Community 19 - "ListingController.java"
Cohesion: 0.21
Nodes (3): UserProfileController, PhoneResponse, UpdateAvatarRequest

### Community 20 - "ListingResponse"
Cohesion: 0.19
Nodes (3): FavoriteController, ListingController, ListingResponse

### Community 23 - "UserNotification"
Cohesion: 0.15
Nodes (8): UserNotificationResponse, UserNotification, UserNotificationType, ACCOUNT_STATUS, LISTING_APPROVED, LISTING_REJECTED, NEW_MESSAGE, REPORT_STATUS

### Community 27 - "compilerOptions"
Cohesion: 0.10
Nodes (19): compilerOptions, allowArbitraryExtensions, allowImportingTsExtensions, erasableSyntaxOnly, jsx, lib, module, moduleDetection (+11 more)

### Community 28 - "ListingService"
Cohesion: 0.14
Nodes (8): ListingStatus, ACTIVE, DELETED, EXPIRED, HIDDEN, PENDING, REJECTED, SOLD

### Community 31 - "ChatMessage"
Cohesion: 0.15
Nodes (8): ChatMessage, ChatMessageType, CALL, IMAGE, LOCATION, MISSED_CALL, TEXT, VIDEO

### Community 33 - "compilerOptions"
Cohesion: 0.12
Nodes (16): compilerOptions, allowImportingTsExtensions, erasableSyntaxOnly, lib, module, moduleDetection, noEmit, noFallthroughCasesInSwitch (+8 more)

### Community 34 - "sloplint.mjs"
Cohesion: 0.03
Nodes (72): ANSWERED, APP_SKIP, args, BUILD_DIRS, check25(), check62(), check76(), CHECKS (+64 more)

### Community 35 - "SecurityRouteMatrixTest"
Cohesion: 0.08
Nodes (15): JwtAuthenticationFilterTest, SecurityRouteMatrixTest, Access, ADMIN, AUTHENTICATED, PUBLIC, Actor, ADMIN (+7 more)

### Community 36 - "refcheck.mjs"
Cohesion: 0.04
Nodes (47): args, AS_JSON, BY_BASE, CANON, catalogFaces, clean, exemplarDir, expectations (+39 more)

### Community 39 - "ListingDraftRequest.java"
Cohesion: 0.12
Nodes (6): CreateListingRequest, RejectListingRequest, StatusRequest, ListingCondition, NEW, USED

### Community 40 - "ReportButton.tsx"
Cohesion: 0.09
Nodes (23): reasons, ReportButton(), ReportButtonProps, ReportContext, ReportModal(), addEvidence(), ReportModalProps, addReviewImages() (+15 more)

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

### Community 50 - "CategoryService.java"
Cohesion: 0.24
Nodes (3): CategoryController, CategoryResponse, CategoryService

### Community 51 - "sloplint-render.mjs"
Cohesion: 0.18
Nodes (21): CHROMES, contrast(), focusRing(), frames(), hideStyles(), inventory(), isUrl(), lineBreaks() (+13 more)

### Community 52 - "capture.mjs"
Cohesion: 0.10
Nodes (15): argv, chrome, CHROMES, HERE, isUrl, made, out, roots (+7 more)

### Community 53 - "UserReportStatus"
Cohesion: 0.12
Nodes (9): UpdateUserReportStatusRequest, AdminUserReportResponse, UserReportStatus, CLEARED, INVESTIGATING, PENDING, REJECTED, RESOLVED (+1 more)

### Community 55 - "install.mjs"
Cohesion: 0.13
Nodes (14): args, copyDir(), DRY, explicit, FLAGS, has(), HERE, HOME (+6 more)

### Community 56 - "MyListingsPage.tsx"
Cohesion: 0.08
Nodes (19): dependencies, lucide-react@^1.48.0, react@^19.2.8, react-dom@^19.2.8, @react-oauth/google@^0.13.5, AppDialogContext, AppDialogContextValue, useAppDialog() (+11 more)

### Community 57 - "AuthService.java"
Cohesion: 0.07
Nodes (11): AuthController, AuthResponse, LoginRequest, MessageResponse, PendingRegistration, UserRole, ADMIN, MEMBER (+3 more)

### Community 58 - "ChatConversation"
Cohesion: 0.18
Nodes (4): ChatConversation, ChatSale, ChatConversationRepository, ChatSaleRepository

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

### Community 64 - "Category"
Cohesion: 0.17
Nodes (4): CategoryInitializer, Category, CategoryRepository, AdminAccountInitializer

### Community 65 - "checkTailwind"
Cohesion: 0.23
Nodes (12): checkComponentText(), checkTailwind(), closeIndex(), compInner(), directChildren(), tw54(), tw67(), twDataText() (+4 more)

### Community 67 - "AdminPage.tsx"
Cohesion: 0.04
Nodes (40): HeroProps, ChoHoiWordmark(), ChoHoiWordmarkProps, GoogleAuthButton(), GoogleAuthButtonProps, MarketplaceLayout(), ScrollToTopButton(), adminNavigation (+32 more)

### Community 68 - "install-hook.mjs"
Cohesion: 0.22
Nodes (6): args, HERE, hookEntry, ourHook(), settings, withoutOurs()

### Community 70 - "interface"
Cohesion: 0.25
Nodes (7): dependencies, interface, default_prompts, display_name, short_description, policy, allow_implicit_invocation

### Community 71 - "UserProfileResponse"
Cohesion: 0.19
Nodes (3): UserProfileResponse, UserProfileService, UserProfileServiceTest

### Community 72 - "tailwind-fail/Hero.tsx"
Cohesion: 0.33
Nodes (3): badge, Hero(), HeroProps

### Community 73 - "org.springframework.web.bind.annotation.RestController"
Cohesion: 0.18
Nodes (5): HealthController, HealthResponse, NotificationController, NotificationFeedResponse, RequiredParameterFixtureController

### Community 76 - "BrevoEmailService"
Cohesion: 0.10
Nodes (4): BrevoEmailService, ListingModerationEmailEvent, ListingModerationEmailListener, BrevoEmailServiceTest

### Community 83 - "AbstractSecuredMvcTest"
Cohesion: 0.09
Nodes (6): ApiExceptionHandlerCoverageHttpTest, ListingPhoneVerticalSliceTest, OwnershipVerticalSliceTest, TestDatasourceSafetyTest, AbstractSecuredMvcTest, ApiExceptionHandlerTestApplication

### Community 84 - "ListingServiceTest.java"
Cohesion: 0.13
Nodes (9): CurrentUserService, ListingReportService, ListingService, UserNotificationService, AdminReportServiceTest, ListingAdminSearchTest, ListingReportServiceTest, SearchCall (+1 more)

### Community 85 - "ContactDataExposureHttpTest.java"
Cohesion: 0.08
Nodes (3): ListingPhoneSecurityTest, UserProfileIdorHttpTest, SecuredMvcInfrastructureTest

### Community 88 - "UserAccount"
Cohesion: 0.08
Nodes (9): AdminUserResponse, UserSummary, AccountStatus, ACTIVE, LOCKED, UserAccount, UserFollow, UserFollowRepository (+1 more)

### Community 89 - "UserReportService"
Cohesion: 0.12
Nodes (5): ReportController, CreateReportRequest, ChatMessageRepository, UserReportRepository, UserReportService

### Community 93 - ".process"
Cohesion: 0.18
Nodes (7): AdminReportResponse, ListingReportSubmittedResponse, ListingReport, ListingReportStatus, DISMISSED, OPEN, RESOLVED

### Community 94 - "Favorite"
Cohesion: 0.25
Nodes (3): Favorite, FavoriteRepository, FavoriteService

### Community 95 - "AdminController"
Cohesion: 0.14
Nodes (4): AdminController, CreateCategoryRequest, ProcessReportRequest, UpdateUserStatusRequest

## Knowledge Gaps
- **52 isolated node(s):** `DISMISS`, `LOCK_USER`, `REMOVE_LISTING`, `ACCOUNT_STATUS`, `LISTING_APPROVED` (+47 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 540 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **36 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `SellPage()` connect `SellPage.tsx` to `SellDropdown`, `ReportButton.tsx`, `App.tsx`, `App`?**
  _High betweenness centrality (0.074) - this node is a cross-community bridge._
- **What connects `DISMISS`, `LOCK_USER`, `REMOVE_LISTING` to the rest of the system?**
  _52 weakly-connected nodes found - possible missing edges._
- **Should `org.junit.jupiter.api.Tag` be split into smaller, more focused modules?**
  _Cohesion score 0.10631229235880399 - nodes in this community are weakly interconnected._
- **Why does `photos()` connect `theme.mjs` to `SellPage.tsx`?**
  _High betweenness centrality (0.073) - this node is a cross-community bridge._
- **Should `ChatServiceTest.java` be split into smaller, more focused modules?**
  _Cohesion score 0.13387978142076504 - nodes in this community are weakly interconnected._
- **Why does `handleSaveDraft()` connect `SellPage.tsx` to `theme.mjs`?**
  _High betweenness centrality (0.073) - this node is a cross-community bridge._
- **Should `MarketplaceApi` be split into smaller, more focused modules?**
  _Cohesion score 0.06763285024154589 - nodes in this community are weakly interconnected._