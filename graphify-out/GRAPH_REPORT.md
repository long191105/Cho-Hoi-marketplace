# Graph Report - student-parttime-marketplace  (2026-11-30)

## Corpus Check
- 236 files · ~285,479 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 43 file(s) not represented in the graph (top: .woff2 10, (none) 9, .drawio 8)

## Summary
- 2534 nodes · 8099 edges · 100 communities (59 shown, 41 thin omitted)
- Extraction: 83% EXTRACTED · 17% INFERRED · 0% AMBIGUOUS · INFERRED: 1370 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `940480e6`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- instant
- PendingRegistration
- ChatServiceTest.java
- MarketplaceApi
- InboxPage
- .requireUser
- App.tsx
- UserReport
- CallIceServerService
- package.json
- ListingDraftServiceTest
- SellPage.tsx
- .updateAdminStatus
- Listing
- NotificationController
- Listing
- .verify
- AdminReportAction
- ChatWebSocketHandler.java
- list
- ListingController
- SecurityConfig.java
- AbstractSecuredMvcTest
- ListingService
- ChatWebSocketHandler
- GoogleIdentityTokenVerifier.java
- ListingReport
- compilerOptions
- org.springframework.data.domain.Page
- UserAccountRepository
- BrevoEmailService.java
- com.example.demo.model.UserAccount
- compilerOptions
- sloplint.mjs
- SecurityRouteMatrixTest
- refcheck.mjs
- ChatController
- ListingResponse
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
- DemoApplication.java
- sloplint-render.mjs
- capture.mjs
- ListingStatus
- com.example.demo.model.UserAccount
- install.mjs
- MyListingsPage.tsx
- .loginWithGoogle
- JwtTestTokens
- clsLits
- twGroup
- picture.mjs
- ChatReview
- imagegen.mjs
- AuthService.java
- checkTailwind
- ListingReportRepository
- AdminPage.tsx
- install-hook.mjs
- ListingLifecycleHttpTest
- interface
- UserProfileServiceTest
- tailwind-fail/Hero.tsx
- org.springframework.web.bind.annotation.GetMapping
- Feature.vue
- ListingServiceTest
- BrevoEmailService
- JwtService
- org.springframework.http.ResponseEntity
- AuthService
- AdminStatsResponse.java
- vercel.json
- AbstractSecuredMvcTest
- ContactDataExposureHttpTest.java
- org.springframework.transaction.annotation.Transactional
- SurefireTestProfileSafetyTest.java
- UserAccount
- UserReportService
- ChatWebSocketConfig.java
- .create
- ContactDataExposureHttpTest
- SellDropdown
- AdminController
- AuthResponse
- UserProfileController
- .isAllowedForLockedUser

## God Nodes (most connected - your core abstractions)
1. `UserAccount` - 135 edges
2. `report()` - 90 edges
3. `App()` - 72 edges
4. `ListingServiceTest` - 69 edges
5. `MarketplaceApi` - 63 edges
6. `Listing` - 57 edges
7. `ChatServiceTest` - 49 edges
8. `ChatService` - 48 edges
9. `InboxPage()` - 47 edges
10. `ListingService` - 45 edges

## Surprising Connections (you probably didn't know these)
- `handleSaveDraft()` --indirect_call--> `photos()`  [INFERRED]
  frontend/src/pages/SellPage.tsx → .agents/skills/hallmark/scripts/theme.mjs
- `ReportButtonProps` --references--> `MarketplaceApi`  [EXTRACTED]
  frontend/src/components/ReportButton.tsx → frontend/src/services/MarketplaceApi.ts
- `StatusRequest` --references--> `ListingStatus`  [EXTRACTED]
  backend/demo/src/main/java/com/example/demo/dto/StatusRequest.java → backend/demo/src/main/java/com/example/demo/model/ListingStatus.java
- `ListingModerationEmailEvent` --references--> `ListingStatus`  [EXTRACTED]
  backend/demo/src/main/java/com/example/demo/service/ListingModerationEmailEvent.java → backend/demo/src/main/java/com/example/demo/model/ListingStatus.java
- `AuthResponse` --references--> `UserSummary`  [EXTRACTED]
  backend/demo/src/main/java/com/example/demo/dto/AuthResponse.java → backend/demo/src/main/java/com/example/demo/dto/UserSummary.java

## Import Cycles
- None detected.

## Communities (100 total, 41 thin omitted)

### Community 0 - "instant"
Cohesion: 0.07
Nodes (12): CategoryInitializer, CategoryResponse, Category, ChatSale, Favorite, ListingDraft, UserFollow, CategoryRepository (+4 more)

### Community 1 - "PendingRegistration"
Cohesion: 0.24
Nodes (3): VerifyRegistrationRequest, PendingRegistration, AuthServiceTest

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

### Community 11 - "SellPage.tsx"
Cohesion: 0.09
Nodes (36): ListingCard(), ListingDetailPreview(), ListingDetailPreviewProps, PreviewPhoto, categories, categoryImages, CategoryOption, featuredCategoryImages (+28 more)

### Community 14 - "NotificationController"
Cohesion: 0.27
Nodes (3): NotificationController, ReportController, CreateReportRequest

### Community 15 - "Listing"
Cohesion: 0.09
Nodes (10): ListingCardProps, seedListings, Listing, ListingCondition, ListingData, ListingStatus, FavoritesPageProps, ListingDetailPageProps (+2 more)

### Community 17 - "AdminReportAction"
Cohesion: 0.40
Nodes (4): AdminReportAction, DISMISS, LOCK_USER, REMOVE_LISTING

### Community 19 - "list"
Cohesion: 0.13
Nodes (5): RejectListingRequest, StatusRequest, ListingCondition, NEW, USED

### Community 20 - "ListingController"
Cohesion: 0.17
Nodes (4): ListingController, ListingDraftRequest, DraftPhoto, PhoneResponse

### Community 21 - "SecurityConfig.java"
Cohesion: 0.11
Nodes (3): MarketplaceUserDetailsService, SecurityConfig, SecurityConfigTest

### Community 22 - "AbstractSecuredMvcTest"
Cohesion: 0.14
Nodes (3): AdminAccountInitializerTest, AuthServiceAdditionalTest, AbstractSecuredMvcTest

### Community 23 - "ListingService"
Cohesion: 0.17
Nodes (8): FavoriteRepository, ListingDraftRepository, CurrentUserService, FavoriteService, ListingDraftService, ListingService, UserNotificationService, UserNotificationServiceTest

### Community 26 - "ListingReport"
Cohesion: 0.17
Nodes (7): AdminReportResponse, ListingReportSubmittedResponse, ListingReport, ListingReportStatus, DISMISSED, OPEN, RESOLVED

### Community 27 - "compilerOptions"
Cohesion: 0.10
Nodes (19): compilerOptions, allowArbitraryExtensions, allowImportingTsExtensions, erasableSyntaxOnly, jsx, lib, module, moduleDetection (+11 more)

### Community 28 - "org.springframework.data.domain.Page"
Cohesion: 0.12
Nodes (10): UpdateUserReportStatusRequest, AdminUserReportResponse, UserReportStatus, CLEARED, INVESTIGATING, PENDING, REJECTED, RESOLVED (+2 more)

### Community 29 - "UserAccountRepository"
Cohesion: 0.15
Nodes (6): ChatConversationRepository, ChatMessageRepository, UserAccountRepository, UserReportRepository, ListingReportService, ListingReportServiceTest

### Community 33 - "compilerOptions"
Cohesion: 0.12
Nodes (16): compilerOptions, allowImportingTsExtensions, erasableSyntaxOnly, lib, module, moduleDetection, noEmit, noFallthroughCasesInSwitch (+8 more)

### Community 34 - "sloplint.mjs"
Cohesion: 0.03
Nodes (72): ANSWERED, APP_SKIP, args, BUILD_DIRS, check25(), check62(), check76(), CHECKS (+64 more)

### Community 35 - "SecurityRouteMatrixTest"
Cohesion: 0.17
Nodes (12): SecurityRouteMatrixTest, Access, ADMIN, AUTHENTICATED, PUBLIC, Actor, ADMIN, ANONYMOUS (+4 more)

### Community 36 - "refcheck.mjs"
Cohesion: 0.04
Nodes (47): args, AS_JSON, BY_BASE, CANON, catalogFaces, clean, exemplarDir, expectations (+39 more)

### Community 38 - "ChatController"
Cohesion: 0.26
Nodes (3): ChatController, ChatConversationResponse, ChatReviewStatusResponse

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

### Community 51 - "sloplint-render.mjs"
Cohesion: 0.18
Nodes (21): CHROMES, contrast(), focusRing(), frames(), hideStyles(), inventory(), isUrl(), lineBreaks() (+13 more)

### Community 52 - "capture.mjs"
Cohesion: 0.10
Nodes (15): argv, chrome, CHROMES, HERE, isUrl, made, out, roots (+7 more)

### Community 53 - "ListingStatus"
Cohesion: 0.15
Nodes (8): ListingStatus, ACTIVE, DELETED, EXPIRED, HIDDEN, PENDING, REJECTED, SOLD

### Community 55 - "install.mjs"
Cohesion: 0.13
Nodes (14): args, copyDir(), DRY, explicit, FLAGS, has(), HERE, HOME (+6 more)

### Community 56 - "MyListingsPage.tsx"
Cohesion: 0.08
Nodes (19): dependencies, lucide-react@^1.48.0, react@^19.2.8, react-dom@^19.2.8, @react-oauth/google@^0.13.5, AppDialogContext, AppDialogContextValue, useAppDialog() (+11 more)

### Community 59 - "clsLits"
Cohesion: 0.24
Nodes (16): braceEnd(), classCalls(), clsLits(), cutGlued(), jsxPseudo(), el(), js(), jsScan() (+8 more)

### Community 60 - "twGroup"
Cohesion: 0.15
Nodes (16): buildContext(), buildTokens(), check26(), check27(), check34(), checkF16(), importsOf(), linksOf() (+8 more)

### Community 61 - "picture.mjs"
Cohesion: 0.13
Nodes (11): chrome, CHROMES, cssPath, HERE, out, page, roots, [slug, pageArg, yArg] (+3 more)

### Community 62 - "ChatReview"
Cohesion: 0.15
Nodes (3): ChatReviewResponse, ChatReview, ChatReviewRepository

### Community 63 - "imagegen.mjs"
Cohesion: 0.15
Nodes (7): args, hash, n, prompt, stem, steps, [w, h]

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

### Community 71 - "UserProfileServiceTest"
Cohesion: 0.19
Nodes (3): UserProfileResponse, UserProfileService, UserProfileServiceTest

### Community 72 - "tailwind-fail/Hero.tsx"
Cohesion: 0.33
Nodes (3): badge, Hero(), HeroProps

### Community 73 - "org.springframework.web.bind.annotation.GetMapping"
Cohesion: 0.18
Nodes (7): AuthController, CategoryController, HealthController, HealthResponse, EmailRequest, GoogleLoginRequest, RequiredParameterFixtureController

### Community 79 - "org.springframework.http.ResponseEntity"
Cohesion: 0.27
Nodes (3): ApiExceptionHandler, ApiError, FavoriteController

### Community 80 - "AuthService"
Cohesion: 0.22
Nodes (3): MessageResponse, RegisterRequest, AuthService

### Community 83 - "AbstractSecuredMvcTest"
Cohesion: 0.13
Nodes (4): ApiExceptionHandlerCoverageHttpTest, ListingPhoneVerticalSliceTest, OwnershipVerticalSliceTest, ApiExceptionHandlerTestApplication

### Community 85 - "ContactDataExposureHttpTest.java"
Cohesion: 0.07
Nodes (4): ListingPhoneSecurityTest, UserProfileIdorHttpTest, JwtHttpAuthenticationTest, SecuredMvcInfrastructureTest

### Community 86 - "org.springframework.transaction.annotation.Transactional"
Cohesion: 0.09
Nodes (11): ChatMessageResponse, ChatConversation, ChatMessage, ChatMessageType, CALL, IMAGE, LOCATION, MISSED_CALL (+3 more)

### Community 87 - "SurefireTestProfileSafetyTest.java"
Cohesion: 0.18
Nodes (3): SurefireTestProfileSafetyTest, RequireTestProfile, TestDatasourceSafetyTest

### Community 88 - "UserAccount"
Cohesion: 0.09
Nodes (9): UserSummary, AccountStatus, ACTIVE, LOCKED, UserAccount, UserRole, ADMIN, MEMBER (+1 more)

### Community 93 - "ContactDataExposureHttpTest"
Cohesion: 0.06
Nodes (11): NotificationFeedResponse, UserNotificationResponse, UserNotification, UserNotificationType, ACCOUNT_STATUS, LISTING_APPROVED, LISTING_REJECTED, NEW_MESSAGE (+3 more)

### Community 94 - "SellDropdown"
Cohesion: 0.20
Nodes (5): SellDropdown(), handleTriggerKeyDown(), openAt(), SellDropdownOption, SellDropdownProps

### Community 95 - "AdminController"
Cohesion: 0.12
Nodes (5): AdminController, CreateCategoryRequest, ProcessReportRequest, UpdateUserStatusRequest, AdminUserResponse

## Knowledge Gaps
- **52 isolated node(s):** `DISMISS`, `LOCK_USER`, `REMOVE_LISTING`, `CALL`, `IMAGE` (+47 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 537 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **41 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `SellPage()` connect `SellPage.tsx` to `ReportButton.tsx`, `SellDropdown`, `App.tsx`, `App`?**
  _High betweenness centrality (0.077) - this node is a cross-community bridge._
- **Are the 18 inferred relationships involving `App()` (e.g. with `restoreNavigation()` and `.withStatus()`) actually correct?**
  _`App()` has 18 INFERRED edges - model-reasoned connections that need verification._
- **What connects `DISMISS`, `LOCK_USER`, `REMOVE_LISTING` to the rest of the system?**
  _52 weakly-connected nodes found - possible missing edges._
- **Should `instant` be split into smaller, more focused modules?**
  _Cohesion score 0.0652014652014652 - nodes in this community are weakly interconnected._
- **Why does `photos()` connect `theme.mjs` to `SellPage.tsx`?**
  _High betweenness centrality (0.076) - this node is a cross-community bridge._
- **Should `ChatServiceTest.java` be split into smaller, more focused modules?**
  _Cohesion score 0.12401693889897157 - nodes in this community are weakly interconnected._
- **Why does `handleSaveDraft()` connect `SellPage.tsx` to `theme.mjs`?**
  _High betweenness centrality (0.076) - this node is a cross-community bridge._