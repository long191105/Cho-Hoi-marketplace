# Graph Report - student-parttime-marketplace  (2026-11-30)

## Corpus Check
- 230 files · ~279,175 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 43 file(s) not represented in the graph (top: .woff2 10, (none) 9, .drawio 8)

## Summary
- 2412 nodes · 7452 edges · 87 communities (56 shown, 31 thin omitted)
- Extraction: 83% EXTRACTED · 17% INFERRED · 0% AMBIGUOUS · INFERRED: 1249 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `f4842264`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- instant
- PendingRegistration
- ChatServiceTest.java
- MarketplaceApi
- InboxPage
- UserProfileService
- App.tsx
- UserReport
- org.junit.jupiter.api.BeforeEach
- package.json
- ChatReview
- SellPage.tsx
- FavoriteService
- Listing
- org.springframework.web.bind.annotation.RequestMapping
- Listing
- org.junit.jupiter.api.Test
- AdminReportAction
- ChatWebSocketHandler.java
- list
- ListingResponse
- SecurityConfig.java
- .updateAdminStatus
- org.springframework.transaction.annotation.Transactional
- ChatWebSocketHandler
- Category
- ChatMessageType
- compilerOptions
- UserAccountRepository
- GoogleIdentityTokenVerifier.java
- BrevoEmailService
- org.springframework.data.jpa.repository.JpaRepository
- compilerOptions
- sloplint.mjs
- SurefireTestProfileSafetyTest.java
- refcheck.mjs
- ChatController
- AdminController.java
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
- .getEmail
- install.mjs
- MyListingsPage.tsx
- AuthServiceTest
- org.springframework.security.crypto.password.PasswordEncoder
- clsLits
- twGroup
- picture.mjs
- ListingDraftService
- imagegen.mjs
- UserAccount
- checkTailwind
- ListingReportRepository
- AdminPage.tsx
- install-hook.mjs
- interface
- .follow
- tailwind-fail/Hero.tsx
- Feature.vue
- ListingServiceTest
- JwtService
- SellDropdown
- org.springframework.http.ResponseEntity
- AdminStatsResponse.java
- vercel.json
- AbstractSecuredMvcTest
- ListingPhoneApiTest.java
- .submitReview
- AuthController.java
- ChatWebSocketConfig.java
- ListingService
- AdminController

## God Nodes (most connected - your core abstractions)
1. `UserAccount` - 135 edges
2. `report()` - 90 edges
3. `App()` - 72 edges
4. `MarketplaceApi` - 63 edges
5. `Listing` - 57 edges
6. `ChatServiceTest` - 49 edges
7. `ChatService` - 48 edges
8. `InboxPage()` - 47 edges
9. `OwnershipVerticalSliceTest` - 45 edges
10. `ListingService` - 45 edges

## Surprising Connections (you probably didn't know these)
- `handleSaveDraft()` --indirect_call--> `photos()`  [INFERRED]
  frontend/src/pages/SellPage.tsx → .agents/skills/hallmark/scripts/theme.mjs
- `ReportButtonProps` --references--> `MarketplaceApi`  [EXTRACTED]
  frontend/src/components/ReportButton.tsx → frontend/src/services/MarketplaceApi.ts
- `OwnershipVerticalSliceTest` --references--> `ApiExceptionHandler`  [EXTRACTED]
  backend/demo/src/test/java/com/example/demo/controller/OwnershipVerticalSliceTest.java → backend/demo/src/main/java/com/example/demo/controller/ApiExceptionHandler.java
- `OwnershipVerticalSliceTest` --references--> `ChatController`  [EXTRACTED]
  backend/demo/src/test/java/com/example/demo/controller/OwnershipVerticalSliceTest.java → backend/demo/src/main/java/com/example/demo/controller/ChatController.java
- `OwnershipVerticalSliceTest` --references--> `ListingController`  [EXTRACTED]
  backend/demo/src/test/java/com/example/demo/controller/OwnershipVerticalSliceTest.java → backend/demo/src/main/java/com/example/demo/controller/ListingController.java

## Import Cycles
- None detected.

## Communities (87 total, 31 thin omitted)

### Community 0 - "instant"
Cohesion: 0.11
Nodes (10): UserNotificationResponse, ChatSale, UserFollow, UserNotification, UserNotificationType, ACCOUNT_STATUS, LISTING_APPROVED, LISTING_REJECTED (+2 more)

### Community 1 - "PendingRegistration"
Cohesion: 0.11
Nodes (5): MessageResponse, RegisterRequest, PendingRegistration, PendingRegistrationRepository, AuthService

### Community 4 - "InboxPage"
Cohesion: 0.08
Nodes (43): ActiveCallState, CallHistoryMessage(), CallSignalEvent, CallState, ChatProductContext, ConnectionState, createCoordinatesMapUrl(), formatCallDuration() (+35 more)

### Community 6 - "App.tsx"
Cohesion: 0.07
Nodes (41): api, AppNavigationEntry, authenticateWithGoogle(), authenticationRequiredViews, isAppView(), NavigationOptions, AppView, MarketplaceLayoutProps (+33 more)

### Community 7 - "UserReport"
Cohesion: 0.11
Nodes (13): AdminUserReportResponse, UserReport, UserReportReason, HARASSMENT, OTHER, PROHIBITED_ITEM, SCAM, SPAM (+5 more)

### Community 8 - "org.junit.jupiter.api.BeforeEach"
Cohesion: 0.17
Nodes (3): FavoriteServiceTest, ListingDraftServiceTest, UserNotificationServiceTest

### Community 9 - "package.json"
Cohesion: 0.08
Nodes (34): devDependencies, eslint@^10.10.0, @eslint/js@^10.0.1, eslint-plugin-react-hooks@^7.1.1, eslint-plugin-react-refresh@^0.5.6, globals@^17.12.0, @types/node@^24.13.3, @types/react@^19.2.18 (+26 more)

### Community 10 - "ChatReview"
Cohesion: 0.14
Nodes (3): ChatReviewResponse, ChatReview, ChatReviewRepository

### Community 11 - "SellPage.tsx"
Cohesion: 0.09
Nodes (36): ListingCard(), ListingDetailPreview(), ListingDetailPreviewProps, PreviewPhoto, categories, categoryImages, CategoryOption, featuredCategoryImages (+28 more)

### Community 13 - "Listing"
Cohesion: 0.05
Nodes (14): AdminReportResponse, ListingReportSubmittedResponse, Favorite, Listing, ListingCondition, NEW, USED, ListingReport (+6 more)

### Community 14 - "org.springframework.web.bind.annotation.RequestMapping"
Cohesion: 0.14
Nodes (8): CategoryController, HealthController, HealthResponse, NotificationController, ReportController, CreateReportRequest, NotificationFeedResponse, UserReportSubmittedResponse

### Community 15 - "Listing"
Cohesion: 0.09
Nodes (10): ListingCardProps, seedListings, Listing, ListingCondition, ListingData, ListingStatus, FavoritesPageProps, ListingDetailPageProps (+2 more)

### Community 17 - "AdminReportAction"
Cohesion: 0.40
Nodes (4): AdminReportAction, DISMISS, LOCK_USER, REMOVE_LISTING

### Community 20 - "ListingResponse"
Cohesion: 0.22
Nodes (4): ListingController, CreateListingRequest, ListingResponse, PhoneResponse

### Community 21 - "SecurityConfig.java"
Cohesion: 0.10
Nodes (3): MarketplaceUserDetailsService, SecurityConfig, SecurityConfigTest

### Community 23 - "org.springframework.transaction.annotation.Transactional"
Cohesion: 0.10
Nodes (4): ChatMessageResponse, ChatConversation, ChatMessage, ChatService

### Community 25 - "Category"
Cohesion: 0.16
Nodes (4): CategoryResponse, Category, CategoryRepository, CategoryService

### Community 26 - "ChatMessageType"
Cohesion: 0.25
Nodes (7): ChatMessageType, CALL, IMAGE, LOCATION, MISSED_CALL, TEXT, VIDEO

### Community 27 - "compilerOptions"
Cohesion: 0.10
Nodes (19): compilerOptions, allowArbitraryExtensions, allowImportingTsExtensions, erasableSyntaxOnly, jsx, lib, module, moduleDetection (+11 more)

### Community 28 - "UserAccountRepository"
Cohesion: 0.15
Nodes (9): ChatConversationRepository, UserAccountRepository, UserFollowRepository, UserReportRepository, CurrentUserService, ListingReportService, UserProfileService, UserReportService (+1 more)

### Community 31 - "BrevoEmailService"
Cohesion: 0.12
Nodes (3): BrevoEmailService, ListingModerationEmailListener, BrevoEmailServiceTest

### Community 33 - "compilerOptions"
Cohesion: 0.12
Nodes (16): compilerOptions, allowImportingTsExtensions, erasableSyntaxOnly, lib, module, moduleDetection, noEmit, noFallthroughCasesInSwitch (+8 more)

### Community 34 - "sloplint.mjs"
Cohesion: 0.03
Nodes (72): ANSWERED, APP_SKIP, args, BUILD_DIRS, check25(), check62(), check76(), CHECKS (+64 more)

### Community 35 - "SurefireTestProfileSafetyTest.java"
Cohesion: 0.18
Nodes (3): SurefireTestProfileSafetyTest, RequireTestProfile, TestDatasourceSafetyTest

### Community 36 - "refcheck.mjs"
Cohesion: 0.04
Nodes (47): args, AS_JSON, BY_BASE, CANON, catalogFaces, clean, exemplarDir, expectations (+39 more)

### Community 38 - "ChatController"
Cohesion: 0.13
Nodes (5): ChatController, ChatConversationResponse, ChatReviewStatusResponse, CallIceServerService, CallIceServerServiceTest

### Community 39 - "AdminController.java"
Cohesion: 0.13
Nodes (7): UserReportStatus, CLEARED, INVESTIGATING, PENDING, REJECTED, RESOLVED, REVIEWED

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

### Community 54 - ".getEmail"
Cohesion: 0.05
Nodes (16): JwtAuthenticationFilterTest, JwtHttpAuthenticationTest, SecurityRouteMatrixTest, Access, ADMIN, AUTHENTICATED, PUBLIC, Actor (+8 more)

### Community 55 - "install.mjs"
Cohesion: 0.13
Nodes (14): args, copyDir(), DRY, explicit, FLAGS, has(), HERE, HOME (+6 more)

### Community 56 - "MyListingsPage.tsx"
Cohesion: 0.08
Nodes (19): dependencies, lucide-react@^1.48.0, react@^19.2.8, react-dom@^19.2.8, @react-oauth/google@^0.13.5, AppDialogContext, AppDialogContextValue, useAppDialog() (+11 more)

### Community 57 - "AuthServiceTest"
Cohesion: 0.13
Nodes (4): VerifyRegistrationRequest, AuthHttpContractTest, AuthServiceAdditionalTest, AuthServiceTest

### Community 59 - "clsLits"
Cohesion: 0.24
Nodes (16): braceEnd(), classCalls(), clsLits(), cutGlued(), jsxPseudo(), el(), js(), jsScan() (+8 more)

### Community 60 - "twGroup"
Cohesion: 0.15
Nodes (16): buildContext(), buildTokens(), check26(), check27(), check34(), checkF16(), importsOf(), linksOf() (+8 more)

### Community 61 - "picture.mjs"
Cohesion: 0.13
Nodes (11): chrome, CHROMES, cssPath, HERE, out, page, roots, [slug, pageArg, yArg] (+3 more)

### Community 62 - "ListingDraftService"
Cohesion: 0.19
Nodes (5): ListingDraftRequest, DraftPhoto, ListingDraft, ListingDraftRepository, ListingDraftService

### Community 63 - "imagegen.mjs"
Cohesion: 0.15
Nodes (7): args, hash, n, prompt, stem, steps, [w, h]

### Community 64 - "UserAccount"
Cohesion: 0.09
Nodes (9): LoginRequest, AccountStatus, ACTIVE, LOCKED, UserAccount, UserRole, ADMIN, MEMBER (+1 more)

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

### Community 72 - "tailwind-fail/Hero.tsx"
Cohesion: 0.33
Nodes (3): badge, Hero(), HeroProps

### Community 78 - "SellDropdown"
Cohesion: 0.20
Nodes (5): SellDropdown(), handleTriggerKeyDown(), openAt(), SellDropdownOption, SellDropdownProps

### Community 88 - "AuthController.java"
Cohesion: 0.20
Nodes (6): AuthController, AuthResponse, EmailRequest, GoogleLoginRequest, UserSummary, AuthControllerTest

### Community 93 - "ListingService"
Cohesion: 0.07
Nodes (12): ListingStatus, ACTIVE, DELETED, EXPIRED, HIDDEN, PENDING, REJECTED, SOLD (+4 more)

### Community 95 - "AdminController"
Cohesion: 0.12
Nodes (6): AdminController, CreateCategoryRequest, ProcessReportRequest, UpdateUserReportStatusRequest, UpdateUserStatusRequest, AdminUserResponse

## Knowledge Gaps
- **52 isolated node(s):** `DISMISSED`, `OPEN`, `RESOLVED`, `DISMISS`, `LOCK_USER` (+47 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 526 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **31 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `SellPage()` connect `SellPage.tsx` to `ReportButton.tsx`, `SellDropdown`, `App.tsx`, `App`?**
  _High betweenness centrality (0.086) - this node is a cross-community bridge._
- **Are the 18 inferred relationships involving `App()` (e.g. with `restoreNavigation()` and `.withStatus()`) actually correct?**
  _`App()` has 18 INFERRED edges - model-reasoned connections that need verification._
- **What connects `DISMISSED`, `OPEN`, `RESOLVED` to the rest of the system?**
  _52 weakly-connected nodes found - possible missing edges._
- **Should `instant` be split into smaller, more focused modules?**
  _Cohesion score 0.1056547619047619 - nodes in this community are weakly interconnected._
- **Why does `photos()` connect `theme.mjs` to `SellPage.tsx`?**
  _High betweenness centrality (0.083) - this node is a cross-community bridge._
- **Should `PendingRegistration` be split into smaller, more focused modules?**
  _Cohesion score 0.10810810810810811 - nodes in this community are weakly interconnected._
- **Why does `handleSaveDraft()` connect `SellPage.tsx` to `theme.mjs`?**
  _High betweenness centrality (0.083) - this node is a cross-community bridge._