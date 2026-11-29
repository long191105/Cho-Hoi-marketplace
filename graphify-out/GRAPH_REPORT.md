# Graph Report - student-parttime-marketplace  (2026-11-30)

## Corpus Check
- 229 files · ~277,963 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 43 file(s) not represented in the graph (top: .woff2 10, (none) 9, .drawio 8)

## Summary
- 2399 nodes · 7302 edges · 95 communities (63 shown, 32 thin omitted)
- Extraction: 83% EXTRACTED · 17% INFERRED · 0% AMBIGUOUS · INFERRED: 1220 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `b0280519`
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
- com.example.demo.model.UserAccount
- package.json
- UserReportService
- SellPage.tsx
- ListingResponse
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
- compilerOptions
- ListingReportRepository
- AdminPage
- GoogleIdentityTokenVerifier.java
- BrevoEmailService
- org.springframework.data.jpa.repository.JpaRepository
- compilerOptions
- sloplint.mjs
- SecurityRouteMatrixTest
- refcheck.mjs
- org.springframework.web.bind.annotation.PostMapping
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
- JwtService
- .getEmail
- install.mjs
- MyListingsPage.tsx
- AuthService.java
- .run
- clsLits
- twGroup
- picture.mjs
- ListingDraftRequest
- imagegen.mjs
- .loginWithGoogle
- checkTailwind
- MarketplaceLayout.tsx
- install-hook.mjs
- ListingPhoneApiTest.java
- interface
- tailwind-fail/Hero.tsx
- Feature.vue
- ListingServiceTest
- UserNotification
- CallIceServerService.java
- SellDropdown
- org.springframework.http.ResponseEntity
- AdministrativeLocationApi.ts
- AdminStatsResponse.java
- vercel.json
- AbstractSecuredMvcTest
- AuthResponse
- ListingPhoneApiTest.java
- .submitReview
- UserAccount
- ListingModerationEmailEvent
- ChatWebSocketConfig.java
- BuyingGuidePage.tsx
- AccountStatus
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
9. `ListingService` - 45 edges
10. `UserReport` - 44 edges

## Surprising Connections (you probably didn't know these)
- `handleSaveDraft()` --indirect_call--> `photos()`  [INFERRED]
  frontend/src/pages/SellPage.tsx → .agents/skills/hallmark/scripts/theme.mjs
- `ReportButtonProps` --references--> `MarketplaceApi`  [EXTRACTED]
  frontend/src/components/ReportButton.tsx → frontend/src/services/MarketplaceApi.ts
- `changeAvatar()` --calls--> `uploadImageToCloudinary()`  [EXTRACTED]
  frontend/src/pages/ProfilePage.tsx → frontend/src/services/CloudinaryUpload.ts
- `ListingServiceTest` --references--> `CurrentUserService`  [EXTRACTED]
  backend/demo/src/test/java/com/example/demo/service/ListingServiceTest.java → backend/demo/src/main/java/com/example/demo/service/CurrentUserService.java
- `ListingServiceTest` --references--> `ListingDraftService`  [EXTRACTED]
  backend/demo/src/test/java/com/example/demo/service/ListingServiceTest.java → backend/demo/src/main/java/com/example/demo/service/ListingDraftService.java

## Import Cycles
- None detected.

## Communities (95 total, 32 thin omitted)

### Community 0 - "instant"
Cohesion: 0.07
Nodes (13): AdminReportResponse, ChatReviewResponse, ListingReportSubmittedResponse, ChatReview, ListingDraft, ListingReport, ListingReportStatus, DISMISSED (+5 more)

### Community 1 - "PendingRegistration"
Cohesion: 0.14
Nodes (4): MessageResponse, RegisterRequest, VerifyRegistrationRequest, PendingRegistration

### Community 2 - "ChatServiceTest.java"
Cohesion: 0.12
Nodes (4): AdminAccountInitializerTest, AuthServiceAdditionalTest, ListingModerationEmailListenerTest, UserNotificationServiceTest

### Community 3 - "MarketplaceApi"
Cohesion: 0.06
Nodes (3): authenticateWithGoogle(), isCallSocketEvent(), MarketplaceApi

### Community 4 - "InboxPage"
Cohesion: 0.06
Nodes (57): ReportModal(), addEvidence(), ActiveCallState, CallHistoryMessage(), CallSignalEvent, CallState, ChatProductContext, ConnectionState (+49 more)

### Community 6 - "App.tsx"
Cohesion: 0.08
Nodes (40): api, AppNavigationEntry, authenticationRequiredViews, NavigationOptions, AppView, categories, ListingStatus, adminNavigation (+32 more)

### Community 7 - "UserReport"
Cohesion: 0.10
Nodes (13): UserReportSubmittedResponse, UserReport, UserReportReason, HARASSMENT, OTHER, PROHIBITED_ITEM, SCAM, SPAM (+5 more)

### Community 8 - "com.example.demo.model.UserAccount"
Cohesion: 0.23
Nodes (3): FavoriteServiceTest, ListingDraftServiceTest, UserProfileServiceTest

### Community 9 - "package.json"
Cohesion: 0.07
Nodes (41): dependencies, lucide-react@^1.48.0, react@^19.2.8, react-dom@^19.2.8, @react-oauth/google@^0.13.5, devDependencies, eslint@^10.10.0, @eslint/js@^10.0.1 (+33 more)

### Community 11 - "SellPage.tsx"
Cohesion: 0.09
Nodes (29): HeroProps, ListingCard(), ListingDetailPreview(), ListingDetailPreviewProps, PreviewPhoto, SellDropdownOption, SellDropdownProps, categoryImages (+21 more)

### Community 12 - "ListingResponse"
Cohesion: 0.20
Nodes (4): FavoriteController, Favorite, FavoriteRepository, FavoriteService

### Community 14 - "org.springframework.web.bind.annotation.RequestMapping"
Cohesion: 0.14
Nodes (7): AuthController, HealthController, HealthResponse, NotificationController, ReportController, CreateReportRequest, NotificationFeedResponse

### Community 15 - "Listing"
Cohesion: 0.09
Nodes (10): ListingCardProps, seedListings, Listing, ListingCondition, ListingData, FavoritesPageProps, ListingDetailPageProps, SearchPageProps (+2 more)

### Community 17 - "AdminReportAction"
Cohesion: 0.40
Nodes (4): AdminReportAction, DISMISS, LOCK_USER, REMOVE_LISTING

### Community 19 - "list"
Cohesion: 0.13
Nodes (5): RejectListingRequest, StatusRequest, ListingCondition, NEW, USED

### Community 20 - "ListingResponse"
Cohesion: 0.18
Nodes (4): ListingController, CreateListingRequest, ListingResponse, PhoneResponse

### Community 21 - "SecurityConfig.java"
Cohesion: 0.09
Nodes (3): MarketplaceUserDetailsService, SecurityConfig, SecurityConfigTest

### Community 22 - ".updateAdminStatus"
Cohesion: 0.17
Nodes (9): UserReportStatus, CLEARED, INVESTIGATING, PENDING, REJECTED, RESOLVED, REVIEWED, UserReportRepository (+1 more)

### Community 23 - "org.springframework.transaction.annotation.Transactional"
Cohesion: 0.09
Nodes (11): ChatMessageResponse, ChatConversation, ChatMessage, ChatMessageType, CALL, IMAGE, LOCATION, MISSED_CALL (+3 more)

### Community 25 - "Category"
Cohesion: 0.13
Nodes (6): CategoryInitializer, CategoryController, CategoryResponse, Category, CategoryRepository, CategoryService

### Community 27 - "compilerOptions"
Cohesion: 0.10
Nodes (19): compilerOptions, allowArbitraryExtensions, allowImportingTsExtensions, erasableSyntaxOnly, jsx, lib, module, moduleDetection (+11 more)

### Community 28 - "ListingReportRepository"
Cohesion: 0.14
Nodes (3): ListingReportRepository, ListingReportService, ListingReportServiceTest

### Community 29 - "AdminPage"
Cohesion: 0.12
Nodes (12): AdminPage(), acceptUserReport(), applyUserReportStatus(), confirmViolation(), finishInvestigation(), rejectUserReport(), formatDateInput(), formatTime() (+4 more)

### Community 32 - "org.springframework.data.jpa.repository.JpaRepository"
Cohesion: 0.13
Nodes (5): ChatSale, ChatConversationRepository, ChatMessageRepository, ChatSaleRepository, UserNotificationRepository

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

### Community 38 - "org.springframework.web.bind.annotation.PostMapping"
Cohesion: 0.18
Nodes (5): ChatController, ChatConversationResponse, ChatReviewStatusResponse, EmailRequest, GoogleLoginRequest

### Community 39 - "AdminController.java"
Cohesion: 0.14
Nodes (4): AdminUserReportResponse, UserAccountRepository, UserFollowRepository, UserProfileService

### Community 40 - "ReportButton.tsx"
Cohesion: 0.12
Nodes (13): reasons, ReportButton(), ReportButtonProps, ReportContext, ReportModalProps, ProfilePage(), changeAvatar(), ProfilePageProps (+5 more)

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
Nodes (35): App(), authenticationSucceeded(), changeStatus(), connectToBackend(), createListing(), editSavedDraft(), enterAdminRoute(), getCurrentNavigationEntry() (+27 more)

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
Cohesion: 0.10
Nodes (4): UserProfileResponse, UserProfileIdorHttpTest, JwtTestTokens, TestDataFactory

### Community 55 - "install.mjs"
Cohesion: 0.13
Nodes (14): args, copyDir(), DRY, explicit, FLAGS, has(), HERE, HOME (+6 more)

### Community 56 - "MyListingsPage.tsx"
Cohesion: 0.11
Nodes (12): AppDialogContext, AppDialogContextValue, useAppDialog(), AppDialogProvider(), DialogRequest, ListingsTab, MyListingsPage(), MyListingsPageProps (+4 more)

### Community 57 - "AuthService.java"
Cohesion: 0.17
Nodes (3): PendingRegistrationRepository, AuthService, AuthServiceTest

### Community 58 - ".run"
Cohesion: 0.19
Nodes (4): UserRole, ADMIN, MEMBER, AdminAccountInitializer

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

### Community 67 - "MarketplaceLayout.tsx"
Cohesion: 0.08
Nodes (19): ChoHoiWordmark(), ChoHoiWordmarkProps, GoogleAuthButton(), GoogleAuthButtonProps, MarketplaceLayout(), MarketplaceLayoutProps, ScrollToTopButton(), AuthPage() (+11 more)

### Community 68 - "install-hook.mjs"
Cohesion: 0.22
Nodes (6): args, HERE, hookEntry, ourHook(), settings, withoutOurs()

### Community 69 - "ListingPhoneApiTest.java"
Cohesion: 0.19
Nodes (3): CurrentUserService, ListingDraftService, ListingPhoneApiTest

### Community 70 - "interface"
Cohesion: 0.25
Nodes (7): dependencies, interface, default_prompts, display_name, short_description, policy, allow_implicit_invocation

### Community 72 - "tailwind-fail/Hero.tsx"
Cohesion: 0.33
Nodes (3): badge, Hero(), HeroProps

### Community 76 - "UserNotification"
Cohesion: 0.13
Nodes (8): UserNotificationResponse, UserNotification, UserNotificationType, ACCOUNT_STATUS, LISTING_APPROVED, LISTING_REJECTED, NEW_MESSAGE, REPORT_STATUS

### Community 78 - "SellDropdown"
Cohesion: 0.29
Nodes (3): SellDropdown(), handleTriggerKeyDown(), openAt()

### Community 80 - "AdministrativeLocationApi.ts"
Cohesion: 0.44
Nodes (9): ApiProvince, getProvinceCodeIndex(), getProvinceWards(), isApiProvince(), isLocationOption(), isRecord(), LocationOption, normalizeProvinceName() (+1 more)

### Community 88 - "UserAccount"
Cohesion: 0.12
Nodes (3): UserSummary, UserAccount, AuthControllerTest

### Community 91 - "BuyingGuidePage.tsx"
Cohesion: 0.40
Nodes (4): buyerSteps, BuyingGuidePage(), BuyingGuidePageProps, sellerSteps

### Community 92 - "AccountStatus"
Cohesion: 0.67
Nodes (3): AccountStatus, ACTIVE, LOCKED

### Community 93 - "ListingService"
Cohesion: 0.08
Nodes (10): ListingStatus, ACTIVE, DELETED, EXPIRED, HIDDEN, PENDING, REJECTED, SOLD (+2 more)

### Community 95 - "AdminController"
Cohesion: 0.12
Nodes (6): AdminController, CreateCategoryRequest, ProcessReportRequest, UpdateUserReportStatusRequest, UpdateUserStatusRequest, AdminUserResponse

## Knowledge Gaps
- **52 isolated node(s):** `DISMISSED`, `OPEN`, `RESOLVED`, `DISMISS`, `LOCK_USER` (+47 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 530 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **32 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `SellPage()` connect `SellPage.tsx` to `InboxPage`, `App.tsx`, `SellDropdown`, `App`, `AdministrativeLocationApi.ts`?**
  _High betweenness centrality (0.079) - this node is a cross-community bridge._
- **Are the 18 inferred relationships involving `App()` (e.g. with `restoreNavigation()` and `.withStatus()`) actually correct?**
  _`App()` has 18 INFERRED edges - model-reasoned connections that need verification._
- **What connects `DISMISSED`, `OPEN`, `RESOLVED` to the rest of the system?**
  _52 weakly-connected nodes found - possible missing edges._
- **Should `instant` be split into smaller, more focused modules?**
  _Cohesion score 0.07031463748290014 - nodes in this community are weakly interconnected._
- **Why does `photos()` connect `theme.mjs` to `SellPage.tsx`?**
  _High betweenness centrality (0.077) - this node is a cross-community bridge._
- **Should `PendingRegistration` be split into smaller, more focused modules?**
  _Cohesion score 0.14366998577524892 - nodes in this community are weakly interconnected._
- **Why does `handleSaveDraft()` connect `SellPage.tsx` to `theme.mjs`?**
  _High betweenness centrality (0.077) - this node is a cross-community bridge._