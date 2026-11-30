# Graph Report - student-parttime-marketplace  (2026-11-30)

## Corpus Check
- 242 files · ~295,772 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 43 file(s) not represented in the graph (top: .woff2 10, (none) 9, .drawio 8)

## Summary
- 2609 nodes · 8658 edges · 92 communities (64 shown, 28 thin omitted)
- Extraction: 83% EXTRACTED · 17% INFERRED · 0% AMBIGUOUS · INFERRED: 1485 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `e5964151`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- instant
- AdminPage.tsx
- ChatServiceTest.java
- MarketplaceApi
- InboxPage
- .requireUser
- App.tsx
- UserReport
- org.junit.jupiter.params.ParameterizedTest
- package.json
- .doFilterInternal
- SellPage.tsx
- .updateAdminStatus
- UserReportStatus
- ChatService
- Listing
- ChatController
- AdminReportAction
- ChatWebSocketHandler.java
- AdminController.java
- org.springframework.web.bind.annotation.GetMapping
- SecurityConfig.java
- .process
- UserNotification
- ReportController.java
- CallIceServerService
- .loginWithGoogle
- compilerOptions
- org.springframework.data.domain.Page
- .verify
- org.springframework.data.jpa.repository.JpaRepository
- SecurityRouteMatrixTest
- UserReportService.java
- compilerOptions
- sloplint.mjs
- BrevoEmailServiceTest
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
- GoogleIdentityTokenVerifier.java
- org.junit.jupiter.api.BeforeEach
- install.mjs
- AdminPage.tsx
- AuthService
- BrevoEmailService
- clsLits
- twGroup
- picture.mjs
- SellDropdown
- imagegen.mjs
- .invokeSpecification
- checkTailwind
- ListingReportRepository
- install-hook.mjs
- ListingService
- interface
- UserProfileResponse
- tailwind-fail/Hero.tsx
- .acceptsBothLocalViteOriginsForDeleteRequests
- Feature.vue
- Listing
- org.springframework.http.ResponseEntity
- DemoApplication.java
- AdminStatsResponse.java
- vercel.json
- AbstractSecuredMvcTest
- AdminReportServiceTest.java
- ContactDataExposureHttpTest.java
- BrevoEmailService.java
- AdminController
- UserReportService
- org.junit.jupiter.api.Test
- com.example.demo.model.UserAccount
- org.springframework.stereotype.Service
- AuthResponse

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
- `ListingCardProps` --references--> `Listing`  [EXTRACTED]
  frontend/src/components/ListingCard.tsx → frontend/src/domain/Listing.ts
- `FavoritesPageProps` --references--> `Listing`  [EXTRACTED]
  frontend/src/pages/FavoritesPage.tsx → frontend/src/domain/Listing.ts
- `ReportButtonProps` --references--> `MarketplaceApi`  [EXTRACTED]
  frontend/src/components/ReportButton.tsx → frontend/src/services/MarketplaceApi.ts
- `ListingDetailPageProps` --references--> `MarketplaceApi`  [EXTRACTED]
  frontend/src/pages/ListingDetailPage.tsx → frontend/src/services/MarketplaceApi.ts

## Import Cycles
- None detected.

## Communities (92 total, 28 thin omitted)

### Community 0 - "instant"
Cohesion: 0.10
Nodes (4): ChatReview, ChatSale, ChatReviewRepository, ChatSaleRepository

### Community 1 - "AdminPage.tsx"
Cohesion: 0.09
Nodes (21): useAppDialog(), adminNavigation, AdminPage(), acceptUserReport(), applyUserReportStatus(), confirmViolation(), finishInvestigation(), rejectUserReport() (+13 more)

### Community 2 - "ChatServiceTest.java"
Cohesion: 0.11
Nodes (6): CategoryInitializerTest, AdminAccountInitializerTest, AuthServiceAdditionalTest, AuthServiceTest, ListingModerationEmailListenerTest, UserNotificationServiceTest

### Community 4 - "InboxPage"
Cohesion: 0.08
Nodes (44): ActiveCallState, CallHistoryMessage(), CallSignalEvent, CallState, ChatProductContext, ConnectionState, createCoordinatesMapUrl(), formatCallDuration() (+36 more)

### Community 6 - "App.tsx"
Cohesion: 0.07
Nodes (42): api, AppNavigationEntry, authenticateWithGoogle(), authenticationRequiredViews, isAppView(), NavigationOptions, AppView, MarketplaceLayoutProps (+34 more)

### Community 7 - "UserReport"
Cohesion: 0.13
Nodes (6): UserReport, UserReportSourceType, CHAT, POST, PROFILE, UserNotificationService

### Community 9 - "package.json"
Cohesion: 0.08
Nodes (34): devDependencies, eslint@^10.10.0, @eslint/js@^10.0.1, eslint-plugin-react-hooks@^7.1.1, eslint-plugin-react-refresh@^0.5.6, globals@^17.12.0, @types/node@^24.13.3, @types/react@^19.2.18 (+26 more)

### Community 11 - "SellPage.tsx"
Cohesion: 0.07
Nodes (38): ListingCard(), ListingCardProps, ListingDetailPreview(), ListingDetailPreviewProps, PreviewPhoto, categories, categoryImages, CategoryOption (+30 more)

### Community 13 - "UserReportStatus"
Cohesion: 0.13
Nodes (7): UserReportStatus, CLEARED, INVESTIGATING, PENDING, REJECTED, RESOLVED, REVIEWED

### Community 14 - "ChatService"
Cohesion: 0.05
Nodes (13): ChatWebSocketHandler, ChatWebSocketConfig, ChatMessageResponse, ChatConversation, ChatMessage, ChatMessageType, CALL, IMAGE (+5 more)

### Community 15 - "Listing"
Cohesion: 0.07
Nodes (15): seedListings, Listing, ListingCondition, ListingData, ListingStatus, ListingDetailPageProps, ListingsTab, MyListingsPage() (+7 more)

### Community 16 - "ChatController"
Cohesion: 0.20
Nodes (4): ChatController, ChatConversationResponse, ChatReviewResponse, ChatReviewStatusResponse

### Community 17 - "AdminReportAction"
Cohesion: 0.40
Nodes (4): AdminReportAction, DISMISS, LOCK_USER, REMOVE_LISTING

### Community 18 - "ChatWebSocketHandler.java"
Cohesion: 0.13
Nodes (3): JwtAuthenticationFilter, JwtService, MarketplaceUserDetailsService

### Community 19 - "AdminController.java"
Cohesion: 0.20
Nodes (5): AuthController, HealthController, HealthResponse, EmailRequest, MessageResponse

### Community 20 - "org.springframework.web.bind.annotation.GetMapping"
Cohesion: 0.15
Nodes (4): ListingController, ListingResponse, PhoneResponse, RequiredParameterFixtureController

### Community 22 - ".process"
Cohesion: 0.12
Nodes (7): AdminReportResponse, ListingReportSubmittedResponse, ListingReport, ListingReportStatus, DISMISSED, OPEN, RESOLVED

### Community 23 - "UserNotification"
Cohesion: 0.11
Nodes (9): UserNotificationResponse, UserNotification, UserNotificationType, ACCOUNT_STATUS, LISTING_APPROVED, LISTING_REJECTED, NEW_MESSAGE, REPORT_STATUS (+1 more)

### Community 24 - "ReportController.java"
Cohesion: 0.26
Nodes (3): NotificationController, NotificationFeedResponse, UserReportSubmittedResponse

### Community 26 - ".loginWithGoogle"
Cohesion: 0.13
Nodes (5): UserAccount, UserRole, ADMIN, MEMBER, GoogleIdentity

### Community 27 - "compilerOptions"
Cohesion: 0.10
Nodes (19): compilerOptions, allowArbitraryExtensions, allowImportingTsExtensions, erasableSyntaxOnly, jsx, lib, module, moduleDetection (+11 more)

### Community 28 - "org.springframework.data.domain.Page"
Cohesion: 0.11
Nodes (10): AdminUserReportResponse, ListingStatus, ACTIVE, DELETED, EXPIRED, HIDDEN, PENDING, REJECTED (+2 more)

### Community 30 - "org.springframework.data.jpa.repository.JpaRepository"
Cohesion: 0.21
Nodes (3): ChatConversationRepository, ChatMessageRepository, UserAccountRepository

### Community 31 - "SecurityRouteMatrixTest"
Cohesion: 0.07
Nodes (16): JwtAuthenticationFilterTest, SecurityRouteMatrixTest, Access, ADMIN, AUTHENTICATED, PUBLIC, Actor, ADMIN (+8 more)

### Community 32 - "UserReportService.java"
Cohesion: 0.18
Nodes (6): UserReportReason, HARASSMENT, OTHER, PROHIBITED_ITEM, SCAM, SPAM

### Community 33 - "compilerOptions"
Cohesion: 0.12
Nodes (16): compilerOptions, allowImportingTsExtensions, erasableSyntaxOnly, lib, module, moduleDetection, noEmit, noFallthroughCasesInSwitch (+8 more)

### Community 34 - "sloplint.mjs"
Cohesion: 0.03
Nodes (72): ANSWERED, APP_SKIP, args, BUILD_DIRS, check25(), check62(), check76(), CHECKS (+64 more)

### Community 36 - "refcheck.mjs"
Cohesion: 0.04
Nodes (47): args, AS_JSON, BY_BASE, CANON, catalogFaces, clean, exemplarDir, expectations (+39 more)

### Community 38 - "ListingDraftServiceTest"
Cohesion: 0.14
Nodes (6): ListingDraftRequest, DraftPhoto, ListingDraft, ListingDraftRepository, ListingDraftService, ListingDraftServiceTest

### Community 39 - "ListingDraftRequest.java"
Cohesion: 0.11
Nodes (8): CreateListingRequest, GoogleLoginRequest, RejectListingRequest, StatusRequest, UpdateAvatarRequest, ListingCondition, NEW, USED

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

### Community 50 - "Category"
Cohesion: 0.09
Nodes (8): CategoryInitializer, CategoryController, CategoryResponse, Category, CategoryRepository, AdminAccountInitializer, CategoryService, CategoryServiceTest

### Community 51 - "sloplint-render.mjs"
Cohesion: 0.18
Nodes (21): CHROMES, contrast(), focusRing(), frames(), hideStyles(), inventory(), isUrl(), lineBreaks() (+13 more)

### Community 52 - "capture.mjs"
Cohesion: 0.10
Nodes (15): argv, chrome, CHROMES, HERE, isUrl, made, out, roots (+7 more)

### Community 54 - "org.junit.jupiter.api.BeforeEach"
Cohesion: 0.07
Nodes (3): AdminControllerHttpTest, JwtTestTokens, TestDataFactory

### Community 55 - "install.mjs"
Cohesion: 0.13
Nodes (14): args, copyDir(), DRY, explicit, FLAGS, has(), HERE, HOME (+6 more)

### Community 56 - "AdminPage.tsx"
Cohesion: 0.05
Nodes (32): HeroProps, dependencies, lucide-react@^1.48.0, react@^19.2.8, react-dom@^19.2.8, @react-oauth/google@^0.13.5, AppDialogContext, AppDialogContextValue (+24 more)

### Community 57 - "AuthService"
Cohesion: 0.14
Nodes (5): RegisterRequest, VerifyRegistrationRequest, PendingRegistration, PendingRegistrationRepository, AuthService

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
Cohesion: 0.29
Nodes (3): SellDropdown(), handleTriggerKeyDown(), openAt()

### Community 63 - "imagegen.mjs"
Cohesion: 0.15
Nodes (7): args, hash, n, prompt, stem, steps, [w, h]

### Community 65 - "checkTailwind"
Cohesion: 0.23
Nodes (12): checkComponentText(), checkTailwind(), closeIndex(), compInner(), directChildren(), tw54(), tw67(), twDataText() (+4 more)

### Community 68 - "install-hook.mjs"
Cohesion: 0.22
Nodes (6): args, HERE, hookEntry, ourHook(), settings, withoutOurs()

### Community 70 - "interface"
Cohesion: 0.25
Nodes (7): dependencies, interface, default_prompts, display_name, short_description, policy, allow_implicit_invocation

### Community 71 - "UserProfileResponse"
Cohesion: 0.13
Nodes (5): UserProfileController, UserProfileResponse, UserFollow, UserFollowRepository, UserProfileService

### Community 72 - "tailwind-fail/Hero.tsx"
Cohesion: 0.33
Nodes (3): badge, Hero(), HeroProps

### Community 75 - "Listing"
Cohesion: 0.08
Nodes (3): ChatReviewRequest, Listing, ListingPhoneApiTest

### Community 83 - "AbstractSecuredMvcTest"
Cohesion: 0.09
Nodes (5): ApiExceptionHandlerCoverageHttpTest, ListingPhoneVerticalSliceTest, OwnershipVerticalSliceTest, AbstractSecuredMvcTest, ApiExceptionHandlerTestApplication

### Community 84 - "AdminReportServiceTest.java"
Cohesion: 0.19
Nodes (5): CurrentUserService, ListingReportService, AdminReportServiceTest, ListingAdminSearchTest, ListingReportServiceTest

### Community 85 - "ContactDataExposureHttpTest.java"
Cohesion: 0.08
Nodes (3): ListingPhoneSecurityTest, UserProfileIdorHttpTest, SecuredMvcInfrastructureTest

### Community 88 - "AdminController"
Cohesion: 0.12
Nodes (9): AdminController, CreateCategoryRequest, ProcessReportRequest, UpdateUserReportStatusRequest, UpdateUserStatusRequest, AdminUserResponse, AccountStatus, ACTIVE (+1 more)

### Community 89 - "UserReportService"
Cohesion: 0.17
Nodes (4): ReportController, CreateReportRequest, UserReportRepository, UserReportService

### Community 90 - "org.junit.jupiter.api.Test"
Cohesion: 0.09
Nodes (3): AuthHttpContractTest, ContactDataExposureHttpTest, JwtHttpAuthenticationTest

### Community 94 - "org.springframework.stereotype.Service"
Cohesion: 0.19
Nodes (4): FavoriteController, Favorite, FavoriteRepository, FavoriteService

### Community 98 - "AuthResponse"
Cohesion: 0.19
Nodes (4): AuthResponse, LoginRequest, UserSummary, AuthControllerTest

## Knowledge Gaps
- **52 isolated node(s):** `CLEARED`, `INVESTIGATING`, `PENDING`, `REJECTED`, `RESOLVED` (+47 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 541 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **28 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `UserAccount` connect `.loginWithGoogle` to `instant`, `ChatServiceTest.java`, `.requireUser`, `UserReport`, `.doFilterInternal`, `.updateAdminStatus`, `ChatService`, `ChatWebSocketHandler.java`, `AdminController.java`, `.process`, `UserNotification`, `CallIceServerService`, `org.springframework.data.domain.Page`, `org.springframework.data.jpa.repository.JpaRepository`, `UserReportService.java`, `ListingDraftServiceTest`, `ListingDraftRequest.java`, `Category`, `org.junit.jupiter.api.BeforeEach`, `AuthService`, `UserProfileResponse`, `Listing`, `GoogleIdentityTokenVerifier.java`, `AuthService.java`, `ContactDataExposureHttpTest.java`, `AdminController`, `UserReportService`, `org.springframework.stereotype.Service`, `AuthResponse`?**
  _High betweenness centrality (0.069) - this node is a cross-community bridge._
- **What connects `CLEARED`, `INVESTIGATING`, `PENDING` to the rest of the system?**
  _52 weakly-connected nodes found - possible missing edges._
- **Should `instant` be split into smaller, more focused modules?**
  _Cohesion score 0.09701492537313433 - nodes in this community are weakly interconnected._
- **Why does `SellPage()` connect `SellPage.tsx` to `SellDropdown`, `ReportButton.tsx`, `App.tsx`, `App`?**
  _High betweenness centrality (0.063) - this node is a cross-community bridge._
- **Should `AdminPage.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.09195402298850575 - nodes in this community are weakly interconnected._
- **Why does `photos()` connect `theme.mjs` to `SellPage.tsx`?**
  _High betweenness centrality (0.061) - this node is a cross-community bridge._
- **Should `ChatServiceTest.java` be split into smaller, more focused modules?**
  _Cohesion score 0.10848861283643893 - nodes in this community are weakly interconnected._