# Graph Report - student-parttime-marketplace  (2026-11-30)

## Corpus Check
- 231 files · ~281,756 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 43 file(s) not represented in the graph (top: .woff2 10, (none) 9, .drawio 8)

## Summary
- 2465 nodes · 7700 edges · 99 communities (59 shown, 40 thin omitted)
- Extraction: 83% EXTRACTED · 17% INFERRED · 0% AMBIGUOUS · INFERRED: 1319 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `b29e9411`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- instant
- PendingRegistration
- ChatServiceTest.java
- MarketplaceApi
- InboxPage
- MarketplaceApi.ts
- App.tsx
- UserReport
- FavoriteServiceTest
- package.json
- ListingServiceTest
- SellPage.tsx
- UserNotification
- Listing
- org.springframework.web.bind.annotation.RequestMapping
- Listing
- .requireUser
- AdminReportAction
- ChatWebSocketHandler.java
- list
- ListingResponse
- SecurityConfig.java
- .updateAdminStatus
- ChatService
- ChatWebSocketHandler
- Category
- ListingReport
- compilerOptions
- .verify
- Favorite
- GoogleIdentityTokenVerifier.java
- BrevoEmailService
- UserReportService
- compilerOptions
- sloplint.mjs
- SecurityRouteMatrixTest
- refcheck.mjs
- ChatController
- CloudinaryUpload.ts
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
- AuthServiceTest
- UserAccountRepository
- clsLits
- twGroup
- picture.mjs
- ListingDraftService
- imagegen.mjs
- .loginWithGoogle
- checkTailwind
- ListingService
- AdminPage.tsx
- install-hook.mjs
- ListingServiceTest.java
- interface
- UserProfileService
- tailwind-fail/Hero.tsx
- Feature.vue
- BrevoEmailService.java
- JwtService
- org.springframework.http.ResponseEntity
- AdminStatsResponse.java
- vercel.json
- AbstractSecuredMvcTest
- ListingPhoneApiTest.java
- .submitReview
- UserReportStatus
- UserAccount
- ChatWebSocketConfig.java
- .from
- org.springframework.data.domain.Page
- AdminController

## God Nodes (most connected - your core abstractions)
1. `UserAccount` - 135 edges
2. `report()` - 90 edges
3. `App()` - 72 edges
4. `ListingServiceTest` - 68 edges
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
- `ListingLifecycleHttpTest` --references--> `JwtTestTokens`  [EXTRACTED]
  backend/demo/src/test/java/com/example/demo/controller/ListingLifecycleHttpTest.java → backend/demo/src/test/java/com/example/demo/support/JwtTestTokens.java
- `ListingDraftServiceTest` --references--> `CurrentUserService`  [EXTRACTED]
  backend/demo/src/test/java/com/example/demo/service/ListingDraftServiceTest.java → backend/demo/src/main/java/com/example/demo/service/CurrentUserService.java
- `ListingServiceTest` --references--> `CurrentUserService`  [EXTRACTED]
  backend/demo/src/test/java/com/example/demo/service/ListingServiceTest.java → backend/demo/src/main/java/com/example/demo/service/CurrentUserService.java

## Import Cycles
- None detected.

## Communities (99 total, 40 thin omitted)

### Community 1 - "PendingRegistration"
Cohesion: 0.14
Nodes (7): MessageResponse, RegisterRequest, VerifyRegistrationRequest, PendingRegistration, PendingRegistrationRepository, AuthService, AuthServiceTest

### Community 2 - "ChatServiceTest.java"
Cohesion: 0.16
Nodes (3): AuthServiceAdditionalTest, ListingModerationEmailListenerTest, UserProfileServiceTest

### Community 4 - "InboxPage"
Cohesion: 0.07
Nodes (51): MarketplaceLayoutProps, ActiveCallState, CallHistoryMessage(), CallSignalEvent, CallState, ChatProductContext, ConnectionState, createCoordinatesMapUrl() (+43 more)

### Community 5 - "MarketplaceApi.ts"
Cohesion: 0.07
Nodes (37): adminNavigation, AdminPage(), acceptUserReport(), applyUserReportStatus(), confirmViolation(), finishInvestigation(), rejectUserReport(), AdminPageProps (+29 more)

### Community 6 - "App.tsx"
Cohesion: 0.11
Nodes (20): api, AppNavigationEntry, authenticateWithGoogle(), authenticationRequiredViews, isAppView(), NavigationOptions, AppView, buyerSteps (+12 more)

### Community 7 - "UserReport"
Cohesion: 0.10
Nodes (12): UserReportSubmittedResponse, UserReport, UserReportReason, HARASSMENT, OTHER, PROHIBITED_ITEM, SCAM, SPAM (+4 more)

### Community 9 - "package.json"
Cohesion: 0.08
Nodes (34): devDependencies, eslint@^10.10.0, @eslint/js@^10.0.1, eslint-plugin-react-hooks@^7.1.1, eslint-plugin-react-refresh@^0.5.6, globals@^17.12.0, @types/node@^24.13.3, @types/react@^19.2.18 (+26 more)

### Community 11 - "SellPage.tsx"
Cohesion: 0.07
Nodes (33): ListingDetailPreview(), ListingDetailPreviewProps, PreviewPhoto, ReportModal(), addEvidence(), SellDropdown(), handleTriggerKeyDown(), openAt() (+25 more)

### Community 12 - "UserNotification"
Cohesion: 0.13
Nodes (8): UserNotificationResponse, UserNotification, UserNotificationType, ACCOUNT_STATUS, LISTING_APPROVED, LISTING_REJECTED, NEW_MESSAGE, REPORT_STATUS

### Community 14 - "org.springframework.web.bind.annotation.RequestMapping"
Cohesion: 0.15
Nodes (8): AuthController, CategoryController, HealthController, HealthResponse, NotificationController, ReportController, CreateReportRequest, NotificationFeedResponse

### Community 15 - "Listing"
Cohesion: 0.08
Nodes (28): ListingCard(), ListingCardProps, categories, categoryImages, CategoryOption, featuredCategoryImages, locations, seedListings (+20 more)

### Community 17 - "AdminReportAction"
Cohesion: 0.40
Nodes (4): AdminReportAction, DISMISS, LOCK_USER, REMOVE_LISTING

### Community 19 - "list"
Cohesion: 0.11
Nodes (7): GoogleLoginRequest, RejectListingRequest, StatusRequest, UpdateAvatarRequest, ListingCondition, NEW, USED

### Community 20 - "ListingResponse"
Cohesion: 0.14
Nodes (4): ListingController, CreateListingRequest, ListingResponse, PhoneResponse

### Community 21 - "SecurityConfig.java"
Cohesion: 0.12
Nodes (3): MarketplaceUserDetailsService, SecurityConfig, SecurityConfigTest

### Community 23 - "ChatService"
Cohesion: 0.05
Nodes (17): ChatMessageResponse, ChatConversation, ChatMessage, ChatMessageType, CALL, IMAGE, LOCATION, MISSED_CALL (+9 more)

### Community 25 - "Category"
Cohesion: 0.12
Nodes (5): CategoryInitializer, CategoryResponse, Category, CategoryRepository, CategoryService

### Community 26 - "ListingReport"
Cohesion: 0.17
Nodes (7): AdminReportResponse, ListingReportSubmittedResponse, ListingReport, ListingReportStatus, DISMISSED, OPEN, RESOLVED

### Community 27 - "compilerOptions"
Cohesion: 0.10
Nodes (19): compilerOptions, allowArbitraryExtensions, allowImportingTsExtensions, erasableSyntaxOnly, jsx, lib, module, moduleDetection (+11 more)

### Community 29 - "Favorite"
Cohesion: 0.27
Nodes (3): Favorite, FavoriteRepository, FavoriteService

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
Cohesion: 0.15
Nodes (6): ChatController, ChatConversationResponse, ChatReviewResponse, ChatReviewStatusResponse, EmailRequest, CallIceServerService

### Community 40 - "CloudinaryUpload.ts"
Cohesion: 0.27
Nodes (7): ProfilePage(), changeAvatar(), CloudinaryUploadError, SUPPORTED_TYPES, uploadChatMediaToCloudinary(), uploadImageToCloudinary(), validateCloudinaryImage()

### Community 43 - "theme.mjs"
Cohesion: 0.09
Nodes (52): addLog(), ADJUST, args, ASK, BASE_CUSTOM, buildIndex(), check(), contrastOf() (+44 more)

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

### Community 54 - "com.example.demo.model.UserAccount"
Cohesion: 0.11
Nodes (3): JwtHttpAuthenticationTest, JwtTestTokens, TestDataFactory

### Community 55 - "install.mjs"
Cohesion: 0.13
Nodes (14): args, copyDir(), DRY, explicit, FLAGS, has(), HERE, HOME (+6 more)

### Community 56 - "MyListingsPage.tsx"
Cohesion: 0.06
Nodes (22): dependencies, lucide-react@^1.48.0, react@^19.2.8, react-dom@^19.2.8, @react-oauth/google@^0.13.5, AppDialogContext, AppDialogContextValue, useAppDialog() (+14 more)

### Community 58 - "UserAccountRepository"
Cohesion: 0.26
Nodes (3): UserAccountRepository, AdminAccountInitializer, AdminAccountInitializerTest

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
Cohesion: 0.14
Nodes (6): ListingDraftRequest, DraftPhoto, ListingDraft, ListingDraftRepository, ListingDraftService, ListingDraftServiceTest

### Community 63 - "imagegen.mjs"
Cohesion: 0.15
Nodes (7): args, hash, n, prompt, stem, steps, [w, h]

### Community 64 - ".loginWithGoogle"
Cohesion: 0.19
Nodes (3): AuthResponse, LoginRequest, GoogleIdentity

### Community 65 - "checkTailwind"
Cohesion: 0.23
Nodes (12): checkComponentText(), checkTailwind(), closeIndex(), compInner(), directChildren(), tw54(), tw67(), twDataText() (+4 more)

### Community 66 - "ListingService"
Cohesion: 0.10
Nodes (6): ListingReportRepository, CurrentUserService, ListingReportService, ListingService, UserNotificationService, ListingReportServiceTest

### Community 67 - "AdminPage.tsx"
Cohesion: 0.08
Nodes (18): HeroProps, ChoHoiWordmark(), ChoHoiWordmarkProps, GoogleAuthButton(), GoogleAuthButtonProps, MarketplaceLayout(), ScrollToTopButton(), AuthPage() (+10 more)

### Community 68 - "install-hook.mjs"
Cohesion: 0.22
Nodes (6): args, HERE, hookEntry, ourHook(), settings, withoutOurs()

### Community 70 - "interface"
Cohesion: 0.25
Nodes (7): dependencies, interface, default_prompts, display_name, short_description, policy, allow_implicit_invocation

### Community 71 - "UserProfileService"
Cohesion: 0.18
Nodes (4): UserProfileController, UserProfileResponse, UserFollowRepository, UserProfileService

### Community 72 - "tailwind-fail/Hero.tsx"
Cohesion: 0.33
Nodes (3): badge, Hero(), HeroProps

### Community 79 - "org.springframework.http.ResponseEntity"
Cohesion: 0.27
Nodes (3): ApiExceptionHandler, ApiError, FavoriteController

### Community 83 - "AbstractSecuredMvcTest"
Cohesion: 0.10
Nodes (3): OwnershipVerticalSliceTest, SecuredMvcInfrastructureTest, AbstractSecuredMvcTest

### Community 87 - "UserReportStatus"
Cohesion: 0.25
Nodes (7): UserReportStatus, CLEARED, INVESTIGATING, PENDING, REJECTED, RESOLVED, REVIEWED

### Community 88 - "UserAccount"
Cohesion: 0.11
Nodes (9): UserSummary, AccountStatus, ACTIVE, LOCKED, UserAccount, UserRole, ADMIN, MEMBER (+1 more)

### Community 93 - "org.springframework.data.domain.Page"
Cohesion: 0.15
Nodes (3): AdminUserReportResponse, ListingRepository, UserNotificationRepository

### Community 95 - "AdminController"
Cohesion: 0.14
Nodes (5): AdminController, CreateCategoryRequest, ProcessReportRequest, UpdateUserReportStatusRequest, UpdateUserStatusRequest

## Knowledge Gaps
- **52 isolated node(s):** `ACCOUNT_STATUS`, `LISTING_APPROVED`, `LISTING_REJECTED`, `NEW_MESSAGE`, `REPORT_STATUS` (+47 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 533 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **40 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `SellPage()` connect `SellPage.tsx` to `theme.mjs`, `App.tsx`, `App`?**
  _High betweenness centrality (0.086) - this node is a cross-community bridge._
- **Are the 18 inferred relationships involving `App()` (e.g. with `restoreNavigation()` and `.withStatus()`) actually correct?**
  _`App()` has 18 INFERRED edges - model-reasoned connections that need verification._
- **What connects `ACCOUNT_STATUS`, `LISTING_APPROVED`, `LISTING_REJECTED` to the rest of the system?**
  _52 weakly-connected nodes found - possible missing edges._
- **Should `PendingRegistration` be split into smaller, more focused modules?**
  _Cohesion score 0.14146341463414633 - nodes in this community are weakly interconnected._
- **Why does `handleSaveDraft()` connect `theme.mjs` to `SellPage.tsx`?**
  _High betweenness centrality (0.085) - this node is a cross-community bridge._
- **Should `MarketplaceApi` be split into smaller, more focused modules?**
  _Cohesion score 0.058823529411764705 - nodes in this community are weakly interconnected._
- **Should `InboxPage` be split into smaller, more focused modules?**
  _Cohesion score 0.06662770309760374 - nodes in this community are weakly interconnected._