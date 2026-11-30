# Graph Report - student-parttime-marketplace  (2026-11-30)

## Corpus Check
- 241 files · ~290,435 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 43 file(s) not represented in the graph (top: .woff2 10, (none) 9, .drawio 8)

## Summary
- 2585 nodes · 8437 edges · 94 communities (58 shown, 36 thin omitted)
- Extraction: 83% EXTRACTED · 17% INFERRED · 0% AMBIGUOUS · INFERRED: 1433 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `f65b2f89`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- instant
- PendingRegistration
- ChatServiceTest.java
- MarketplaceApi
- InboxPage
- .verify
- App.tsx
- UserReport
- CallIceServerService
- package.json
- UserNotification
- SellPage.tsx
- .updateAdminStatus
- Listing
- NotificationController
- Listing
- AdminReportAction
- ChatWebSocketHandler.java
- ListingDraftService
- ListingController
- SecurityConfig.java
- AbstractSecuredMvcTest
- ChatMessage
- ChatWebSocketHandler
- GoogleIdentityTokenVerifier.java
- compilerOptions
- ListingService
- UserAccountRepository
- org.springframework.data.jpa.repository.JpaRepository
- Category
- org.junit.jupiter.api.BeforeEach
- compilerOptions
- sloplint.mjs
- SecurityRouteMatrixTest
- refcheck.mjs
- ChatController
- org.springframework.stereotype.Component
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
- UserReportStatus
- .getEmail
- install.mjs
- MyListingsPage.tsx
- .loginWithGoogle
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
- HealthController
- interface
- UserProfileServiceTest
- tailwind-fail/Hero.tsx
- org.springframework.web.bind.annotation.GetMapping
- Feature.vue
- BrevoEmailService
- JwtService
- org.springframework.http.ResponseEntity
- FavoriteController
- AdminStatsResponse.java
- vercel.json
- AbstractSecuredMvcTest
- ContactDataExposureHttpTest.java
- org.springframework.transaction.annotation.Transactional
- UserAccount
- UserReportService
- ChatWebSocketConfig.java
- ListingServiceTest
- org.junit.jupiter.api.Test
- SellDropdown
- AdminController

## God Nodes (most connected - your core abstractions)
1. `UserAccount` - 135 edges
2. `report()` - 90 edges
3. `App()` - 72 edges
4. `ListingServiceTest` - 69 edges
5. `MarketplaceApi` - 63 edges
6. `Listing` - 57 edges
7. `ChatServiceTest` - 49 edges
8. `ChatService` - 48 edges
9. `ListingService` - 47 edges
10. `InboxPage()` - 47 edges

## Surprising Connections (you probably didn't know these)
- `handleSaveDraft()` --indirect_call--> `photos()`  [INFERRED]
  frontend/src/pages/SellPage.tsx → .agents/skills/hallmark/scripts/theme.mjs
- `ReportButtonProps` --references--> `MarketplaceApi`  [EXTRACTED]
  frontend/src/components/ReportButton.tsx → frontend/src/services/MarketplaceApi.ts
- `AdminReportServiceTest` --references--> `CurrentUserService`  [EXTRACTED]
  backend/demo/src/test/java/com/example/demo/service/AdminReportServiceTest.java → backend/demo/src/main/java/com/example/demo/service/CurrentUserService.java
- `AdminReportServiceTest` --references--> `ListingReportService`  [EXTRACTED]
  backend/demo/src/test/java/com/example/demo/service/AdminReportServiceTest.java → backend/demo/src/main/java/com/example/demo/service/ListingReportService.java
- `AdminReportServiceTest` --references--> `ListingService`  [EXTRACTED]
  backend/demo/src/test/java/com/example/demo/service/AdminReportServiceTest.java → backend/demo/src/main/java/com/example/demo/service/ListingService.java

## Import Cycles
- None detected.

## Communities (94 total, 36 thin omitted)

### Community 0 - "instant"
Cohesion: 0.10
Nodes (10): AdminReportResponse, ListingReportSubmittedResponse, ChatSale, Favorite, ListingReport, ListingReportStatus, DISMISSED, OPEN (+2 more)

### Community 1 - "PendingRegistration"
Cohesion: 0.14
Nodes (6): RegisterRequest, VerifyRegistrationRequest, PendingRegistration, PendingRegistrationRepository, AuthService, AuthServiceTest

### Community 2 - "ChatServiceTest.java"
Cohesion: 0.15
Nodes (3): CategoryInitializerTest, CategoryServiceTest, ListingModerationEmailListenerTest

### Community 4 - "InboxPage"
Cohesion: 0.08
Nodes (43): ActiveCallState, CallHistoryMessage(), CallSignalEvent, CallState, ChatProductContext, ConnectionState, createCoordinatesMapUrl(), formatCallDuration() (+35 more)

### Community 6 - "App.tsx"
Cohesion: 0.07
Nodes (41): api, AppNavigationEntry, authenticateWithGoogle(), authenticationRequiredViews, isAppView(), NavigationOptions, AppView, MarketplaceLayoutProps (+33 more)

### Community 7 - "UserReport"
Cohesion: 0.12
Nodes (12): UserReport, UserReportReason, HARASSMENT, OTHER, PROHIBITED_ITEM, SCAM, SPAM, UserReportSourceType (+4 more)

### Community 9 - "package.json"
Cohesion: 0.08
Nodes (34): devDependencies, eslint@^10.10.0, @eslint/js@^10.0.1, eslint-plugin-react-hooks@^7.1.1, eslint-plugin-react-refresh@^0.5.6, globals@^17.12.0, @types/node@^24.13.3, @types/react@^19.2.18 (+26 more)

### Community 10 - "UserNotification"
Cohesion: 0.14
Nodes (7): UserNotification, UserNotificationType, ACCOUNT_STATUS, LISTING_APPROVED, LISTING_REJECTED, NEW_MESSAGE, REPORT_STATUS

### Community 11 - "SellPage.tsx"
Cohesion: 0.09
Nodes (36): ListingCard(), ListingDetailPreview(), ListingDetailPreviewProps, PreviewPhoto, categories, categoryImages, CategoryOption, featuredCategoryImages (+28 more)

### Community 14 - "NotificationController"
Cohesion: 0.27
Nodes (3): NotificationController, NotificationFeedResponse, UserNotificationResponse

### Community 15 - "Listing"
Cohesion: 0.09
Nodes (10): ListingCardProps, seedListings, Listing, ListingCondition, ListingData, ListingStatus, FavoritesPageProps, ListingDetailPageProps (+2 more)

### Community 17 - "AdminReportAction"
Cohesion: 0.50
Nodes (4): AdminReportAction, DISMISS, LOCK_USER, REMOVE_LISTING

### Community 19 - "ListingDraftService"
Cohesion: 0.07
Nodes (12): CreateListingRequest, ListingDraftRequest, DraftPhoto, RejectListingRequest, StatusRequest, ListingCondition, NEW, USED (+4 more)

### Community 20 - "ListingController"
Cohesion: 0.17
Nodes (4): ListingController, ListingResponse, PhoneResponse, RequiredParameterFixtureController

### Community 22 - "AbstractSecuredMvcTest"
Cohesion: 0.16
Nodes (3): AdminAccountInitializerTest, AuthServiceAdditionalTest, AbstractSecuredMvcTest

### Community 23 - "ChatMessage"
Cohesion: 0.12
Nodes (8): ChatMessage, ChatMessageType, CALL, IMAGE, LOCATION, MISSED_CALL, TEXT, VIDEO

### Community 27 - "compilerOptions"
Cohesion: 0.10
Nodes (19): compilerOptions, allowArbitraryExtensions, allowImportingTsExtensions, erasableSyntaxOnly, jsx, lib, module, moduleDetection (+11 more)

### Community 28 - "ListingService"
Cohesion: 0.07
Nodes (11): AdminUserReportResponse, ListingStatus, ACTIVE, DELETED, EXPIRED, HIDDEN, PENDING, REJECTED (+3 more)

### Community 29 - "UserAccountRepository"
Cohesion: 0.13
Nodes (6): UserAccountRepository, UserReportRepository, MarketplaceUserDetailsService, CurrentUserService, FavoriteService, ListingReportService

### Community 30 - "org.springframework.data.jpa.repository.JpaRepository"
Cohesion: 0.17
Nodes (5): CategoryRepository, ChatConversationRepository, ChatMessageRepository, ChatSaleRepository, UserNotificationRepository

### Community 31 - "Category"
Cohesion: 0.16
Nodes (4): CategoryController, CategoryResponse, Category, CategoryService

### Community 32 - "org.junit.jupiter.api.BeforeEach"
Cohesion: 0.17
Nodes (3): FavoriteServiceTest, UserNotificationServiceTest, UserProfileServiceTest

### Community 33 - "compilerOptions"
Cohesion: 0.12
Nodes (16): compilerOptions, allowImportingTsExtensions, erasableSyntaxOnly, lib, module, moduleDetection, noEmit, noFallthroughCasesInSwitch (+8 more)

### Community 34 - "sloplint.mjs"
Cohesion: 0.03
Nodes (72): ANSWERED, APP_SKIP, args, BUILD_DIRS, check25(), check62(), check76(), CHECKS (+64 more)

### Community 35 - "SecurityRouteMatrixTest"
Cohesion: 0.07
Nodes (16): JwtAuthenticationFilterTest, SecurityRouteMatrixTest, Access, ADMIN, AUTHENTICATED, PUBLIC, Actor, ADMIN (+8 more)

### Community 36 - "refcheck.mjs"
Cohesion: 0.04
Nodes (47): args, AS_JSON, BY_BASE, CANON, catalogFaces, clean, exemplarDir, expectations (+39 more)

### Community 38 - "ChatController"
Cohesion: 0.24
Nodes (4): ChatController, ChatConversationResponse, ChatReviewResponse, ChatReviewStatusResponse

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

### Community 53 - "UserReportStatus"
Cohesion: 0.13
Nodes (7): UserReportStatus, CLEARED, INVESTIGATING, PENDING, REJECTED, RESOLVED, REVIEWED

### Community 54 - ".getEmail"
Cohesion: 0.05
Nodes (5): AdminControllerHttpTest, ListingLifecycleHttpTest, JwtHttpAuthenticationTest, JwtTestTokens, TestDataFactory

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
Cohesion: 0.13
Nodes (7): UserProfileController, UpdateAvatarRequest, UserProfileResponse, UserFollow, UserFollowRepository, UserProfileService, UserProfileIdorHttpTest

### Community 72 - "tailwind-fail/Hero.tsx"
Cohesion: 0.33
Nodes (3): badge, Hero(), HeroProps

### Community 73 - "org.springframework.web.bind.annotation.GetMapping"
Cohesion: 0.15
Nodes (7): AuthController, ReportController, CreateReportRequest, EmailRequest, GoogleLoginRequest, MessageResponse, UserReportSubmittedResponse

### Community 76 - "BrevoEmailService"
Cohesion: 0.10
Nodes (4): BrevoEmailService, ListingModerationEmailEvent, ListingModerationEmailListener, BrevoEmailServiceTest

### Community 83 - "AbstractSecuredMvcTest"
Cohesion: 0.13
Nodes (6): ApiExceptionHandlerCoverageHttpTest, ListingPhoneVerticalSliceTest, OwnershipVerticalSliceTest, AdminReportServiceTest, ListingAdminSearchTest, ApiExceptionHandlerTestApplication

### Community 86 - "org.springframework.transaction.annotation.Transactional"
Cohesion: 0.10
Nodes (3): ChatMessageResponse, ChatConversation, ChatService

### Community 88 - "UserAccount"
Cohesion: 0.09
Nodes (10): AdminUserResponse, UserSummary, AccountStatus, ACTIVE, LOCKED, UserAccount, UserRole, ADMIN (+2 more)

### Community 94 - "SellDropdown"
Cohesion: 0.20
Nodes (5): SellDropdown(), handleTriggerKeyDown(), openAt(), SellDropdownOption, SellDropdownProps

### Community 95 - "AdminController"
Cohesion: 0.16
Nodes (5): AdminController, CreateCategoryRequest, ProcessReportRequest, UpdateUserReportStatusRequest, UpdateUserStatusRequest

## Knowledge Gaps
- **52 isolated node(s):** `DISMISS`, `LOCK_USER`, `REMOVE_LISTING`, `NEW`, `USED` (+47 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 536 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **36 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `SellPage()` connect `SellPage.tsx` to `ReportButton.tsx`, `SellDropdown`, `App.tsx`, `App`?**
  _High betweenness centrality (0.068) - this node is a cross-community bridge._
- **Are the 18 inferred relationships involving `App()` (e.g. with `restoreNavigation()` and `.withStatus()`) actually correct?**
  _`App()` has 18 INFERRED edges - model-reasoned connections that need verification._
- **What connects `DISMISS`, `LOCK_USER`, `REMOVE_LISTING` to the rest of the system?**
  _52 weakly-connected nodes found - possible missing edges._
- **Should `instant` be split into smaller, more focused modules?**
  _Cohesion score 0.10288461538461538 - nodes in this community are weakly interconnected._
- **Why does `photos()` connect `theme.mjs` to `SellPage.tsx`?**
  _High betweenness centrality (0.066) - this node is a cross-community bridge._
- **Should `PendingRegistration` be split into smaller, more focused modules?**
  _Cohesion score 0.1440185830429733 - nodes in this community are weakly interconnected._
- **Why does `handleSaveDraft()` connect `SellPage.tsx` to `theme.mjs`?**
  _High betweenness centrality (0.066) - this node is a cross-community bridge._