# Graph Report - student-parttime-marketplace  (2026-11-30)

## Corpus Check
- 241 files · ~292,775 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 43 file(s) not represented in the graph (top: .woff2 10, (none) 9, .drawio 8)

## Summary
- 2588 nodes · 8486 edges · 101 communities (59 shown, 42 thin omitted)
- Extraction: 83% EXTRACTED · 17% INFERRED · 0% AMBIGUOUS · INFERRED: 1456 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `64c86d5a`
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
- org.junit.jupiter.api.Test
- package.json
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
- MarketplaceApi.ts
- ChatMessage
- ChatWebSocketHandler
- GoogleIdentityTokenVerifier.java
- .process
- compilerOptions
- ListingService
- org.springframework.data.jpa.repository.JpaRepository
- org.springframework.transaction.annotation.Transactional
- org.junit.jupiter.api.BeforeEach
- compilerOptions
- sloplint.mjs
- SecurityRouteMatrixTest
- refcheck.mjs
- ChatController
- ListingDraftRequest.java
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
- UserReportStatus
- .getEmail
- install.mjs
- MyListingsPage.tsx
- .loginWithGoogle
- ListingServiceTest.java
- clsLits
- twGroup
- picture.mjs
- ChatReview
- imagegen.mjs
- UserAccountRepository
- checkTailwind
- ListingReportRepository
- AdminPage.tsx
- install-hook.mjs
- ChatService.java
- interface
- UserProfileServiceTest
- tailwind-fail/Hero.tsx
- org.springframework.web.bind.annotation.RestController
- Feature.vue
- ListingServiceTest
- BrevoEmailService
- org.springframework.stereotype.Service
- BrevoEmailService.java
- org.springframework.http.ResponseEntity
- Favorite
- AdminStatsResponse.java
- vercel.json
- AbstractSecuredMvcTest
- ContactDataExposureHttpTest.java
- .getId
- ListingController.java
- UserAccount
- UserReportService
- ChatWebSocketConfig.java
- AdminControllerHttpTest
- org.junit.jupiter.api.Test
- .submitReview
- AdminController
- ListingLifecycleHttpTest
- .isAllowedForLockedUser
- AuthResponse
- CurrentUserService
- .rejectsTamperedTokens

## God Nodes (most connected - your core abstractions)
1. `UserAccount` - 130 edges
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
- `AuthServiceAdditionalTest` --references--> `AuthService`  [EXTRACTED]
  backend/demo/src/test/java/com/example/demo/service/AuthServiceAdditionalTest.java → backend/demo/src/main/java/com/example/demo/service/AuthService.java
- `AuthServiceAdditionalTest` --references--> `BrevoEmailService`  [EXTRACTED]
  backend/demo/src/test/java/com/example/demo/service/AuthServiceAdditionalTest.java → backend/demo/src/main/java/com/example/demo/service/BrevoEmailService.java
- `AuthServiceTest` --references--> `AuthService`  [EXTRACTED]
  backend/demo/src/test/java/com/example/demo/service/AuthServiceTest.java → backend/demo/src/main/java/com/example/demo/service/AuthService.java

## Import Cycles
- None detected.

## Communities (101 total, 42 thin omitted)

### Community 0 - "instant"
Cohesion: 0.06
Nodes (13): CategoryInitializer, CategoryResponse, UserNotificationResponse, Category, UserNotification, UserNotificationType, ACCOUNT_STATUS, LISTING_APPROVED (+5 more)

### Community 1 - "PendingRegistration"
Cohesion: 0.12
Nodes (6): MessageResponse, RegisterRequest, VerifyRegistrationRequest, PendingRegistration, PendingRegistrationRepository, AuthServiceTest

### Community 2 - "ChatServiceTest.java"
Cohesion: 0.14
Nodes (6): CategoryInitializerTest, AdminAccountInitializerTest, AdminReportServiceTest, CategoryServiceTest, ListingAdminSearchTest, ListingModerationEmailListenerTest

### Community 4 - "InboxPage"
Cohesion: 0.07
Nodes (51): MarketplaceLayoutProps, ActiveCallState, CallHistoryMessage(), CallSignalEvent, CallState, ChatProductContext, ConnectionState, createCoordinatesMapUrl() (+43 more)

### Community 6 - "App.tsx"
Cohesion: 0.11
Nodes (20): api, AppNavigationEntry, authenticateWithGoogle(), authenticationRequiredViews, isAppView(), NavigationOptions, AppView, buyerSteps (+12 more)

### Community 7 - "UserReport"
Cohesion: 0.12
Nodes (11): UserReport, UserReportReason, HARASSMENT, OTHER, PROHIBITED_ITEM, SCAM, SPAM, UserReportSourceType (+3 more)

### Community 8 - "org.junit.jupiter.api.Test"
Cohesion: 0.12
Nodes (3): AuthHttpContractTest, JwtHttpAuthenticationTest, CallIceServerServiceTest

### Community 9 - "package.json"
Cohesion: 0.08
Nodes (34): devDependencies, eslint@^10.10.0, @eslint/js@^10.0.1, eslint-plugin-react-hooks@^7.1.1, eslint-plugin-react-refresh@^0.5.6, globals@^17.12.0, @types/node@^24.13.3, @types/react@^19.2.18 (+26 more)

### Community 11 - "SellPage.tsx"
Cohesion: 0.07
Nodes (33): ListingDetailPreview(), ListingDetailPreviewProps, PreviewPhoto, ReportModal(), addEvidence(), SellDropdown(), handleTriggerKeyDown(), openAt() (+25 more)

### Community 13 - "Listing"
Cohesion: 0.10
Nodes (6): CreateListingRequest, Listing, ListingCondition, NEW, USED, ListingPhoneApiTest

### Community 15 - "Listing"
Cohesion: 0.08
Nodes (28): ListingCard(), ListingCardProps, categories, categoryImages, CategoryOption, featuredCategoryImages, locations, seedListings (+20 more)

### Community 17 - "AdminReportAction"
Cohesion: 0.50
Nodes (4): AdminReportAction, DISMISS, LOCK_USER, REMOVE_LISTING

### Community 19 - "ListingDraftService"
Cohesion: 0.13
Nodes (6): ListingDraftRequest, DraftPhoto, ListingDraft, ListingDraftRepository, ListingDraftService, ListingDraftServiceTest

### Community 20 - "ListingController"
Cohesion: 0.20
Nodes (3): ListingController, ListingResponse, RequiredParameterFixtureController

### Community 22 - "MarketplaceApi.ts"
Cohesion: 0.07
Nodes (37): adminNavigation, AdminPage(), acceptUserReport(), applyUserReportStatus(), confirmViolation(), finishInvestigation(), rejectUserReport(), AdminPageProps (+29 more)

### Community 26 - ".process"
Cohesion: 0.15
Nodes (7): AdminReportResponse, ListingReportSubmittedResponse, ListingReport, ListingReportStatus, DISMISSED, OPEN, RESOLVED

### Community 27 - "compilerOptions"
Cohesion: 0.10
Nodes (19): compilerOptions, allowArbitraryExtensions, allowImportingTsExtensions, erasableSyntaxOnly, jsx, lib, module, moduleDetection (+11 more)

### Community 28 - "ListingService"
Cohesion: 0.07
Nodes (11): ListingStatus, ACTIVE, DELETED, EXPIRED, HIDDEN, PENDING, REJECTED, SOLD (+3 more)

### Community 31 - "org.springframework.transaction.annotation.Transactional"
Cohesion: 0.14
Nodes (3): ChatMessageResponse, ChatConversationRepository, ChatService

### Community 32 - "org.junit.jupiter.api.BeforeEach"
Cohesion: 0.21
Nodes (3): FavoriteServiceTest, UserNotificationServiceTest, UserProfileServiceTest

### Community 33 - "compilerOptions"
Cohesion: 0.12
Nodes (16): compilerOptions, allowImportingTsExtensions, erasableSyntaxOnly, lib, module, moduleDetection, noEmit, noFallthroughCasesInSwitch (+8 more)

### Community 34 - "sloplint.mjs"
Cohesion: 0.03
Nodes (72): ANSWERED, APP_SKIP, args, BUILD_DIRS, check25(), check62(), check76(), CHECKS (+64 more)

### Community 35 - "SecurityRouteMatrixTest"
Cohesion: 0.09
Nodes (15): SecurityRouteMatrixTest, Access, ADMIN, AUTHENTICATED, PUBLIC, Actor, ADMIN, ANONYMOUS (+7 more)

### Community 36 - "refcheck.mjs"
Cohesion: 0.04
Nodes (47): args, AS_JSON, BY_BASE, CANON, catalogFaces, clean, exemplarDir, expectations (+39 more)

### Community 38 - "ChatController"
Cohesion: 0.32
Nodes (3): ChatController, ChatConversationResponse, ChatReviewStatusResponse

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

### Community 53 - "UserReportStatus"
Cohesion: 0.14
Nodes (9): AdminUserReportResponse, UserReportStatus, CLEARED, INVESTIGATING, PENDING, REJECTED, RESOLVED, REVIEWED (+1 more)

### Community 54 - ".getEmail"
Cohesion: 0.09
Nodes (4): UserProfileResponse, UserProfileIdorHttpTest, JwtTestTokens, TestDataFactory

### Community 55 - "install.mjs"
Cohesion: 0.13
Nodes (14): args, copyDir(), DRY, explicit, FLAGS, has(), HERE, HOME (+6 more)

### Community 56 - "MyListingsPage.tsx"
Cohesion: 0.06
Nodes (22): dependencies, lucide-react@^1.48.0, react@^19.2.8, react-dom@^19.2.8, @react-oauth/google@^0.13.5, AppDialogContext, AppDialogContextValue, useAppDialog() (+14 more)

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
Cohesion: 0.17
Nodes (3): ChatReviewResponse, ChatReview, ChatReviewRepository

### Community 63 - "imagegen.mjs"
Cohesion: 0.15
Nodes (7): args, hash, n, prompt, stem, steps, [w, h]

### Community 64 - "UserAccountRepository"
Cohesion: 0.20
Nodes (3): UserAccountRepository, AdminAccountInitializer, AuthService

### Community 65 - "checkTailwind"
Cohesion: 0.23
Nodes (12): checkComponentText(), checkTailwind(), closeIndex(), compInner(), directChildren(), tw54(), tw67(), twDataText() (+4 more)

### Community 66 - "ListingReportRepository"
Cohesion: 0.13
Nodes (5): ReportController, CreateReportRequest, ListingReportRepository, ListingReportService, ListingReportServiceTest

### Community 67 - "AdminPage.tsx"
Cohesion: 0.08
Nodes (18): HeroProps, ChoHoiWordmark(), ChoHoiWordmarkProps, GoogleAuthButton(), GoogleAuthButtonProps, MarketplaceLayout(), ScrollToTopButton(), AuthPage() (+10 more)

### Community 68 - "install-hook.mjs"
Cohesion: 0.22
Nodes (6): args, HERE, hookEntry, ourHook(), settings, withoutOurs()

### Community 69 - "ChatService.java"
Cohesion: 0.14
Nodes (9): ChatMessageType, CALL, IMAGE, LOCATION, MISSED_CALL, TEXT, VIDEO, ChatSale (+1 more)

### Community 70 - "interface"
Cohesion: 0.25
Nodes (7): dependencies, interface, default_prompts, display_name, short_description, policy, allow_implicit_invocation

### Community 71 - "UserProfileServiceTest"
Cohesion: 0.20
Nodes (3): UserFollow, UserFollowRepository, UserProfileService

### Community 72 - "tailwind-fail/Hero.tsx"
Cohesion: 0.33
Nodes (3): badge, Hero(), HeroProps

### Community 73 - "org.springframework.web.bind.annotation.RestController"
Cohesion: 0.19
Nodes (7): AuthController, CategoryController, HealthController, HealthResponse, EmailRequest, GoogleLoginRequest, UserReportSubmittedResponse

### Community 77 - "org.springframework.stereotype.Service"
Cohesion: 0.15
Nodes (3): JwtAuthenticationFilter, JwtService, MarketplaceUserDetailsService

### Community 80 - "Favorite"
Cohesion: 0.15
Nodes (4): FavoriteController, Favorite, FavoriteRepository, FavoriteService

### Community 83 - "AbstractSecuredMvcTest"
Cohesion: 0.08
Nodes (6): ApiExceptionHandlerCoverageHttpTest, ListingPhoneVerticalSliceTest, OwnershipVerticalSliceTest, AuthServiceAdditionalTest, AbstractSecuredMvcTest, ApiExceptionHandlerTestApplication

### Community 88 - "UserAccount"
Cohesion: 0.08
Nodes (11): UpdateUserStatusRequest, AdminUserResponse, UserSummary, AccountStatus, ACTIVE, LOCKED, UserAccount, UserRole (+3 more)

### Community 95 - "AdminController"
Cohesion: 0.16
Nodes (4): AdminController, CreateCategoryRequest, ProcessReportRequest, UpdateUserReportStatusRequest

## Knowledge Gaps
- **52 isolated node(s):** `PUBLIC`, `AUTHENTICATED`, `ADMIN`, `ANONYMOUS`, `MEMBER` (+47 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 536 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **42 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `SellPage()` connect `SellPage.tsx` to `theme.mjs`, `App.tsx`, `App`?**
  _High betweenness centrality (0.076) - this node is a cross-community bridge._
- **Are the 18 inferred relationships involving `App()` (e.g. with `restoreNavigation()` and `.withStatus()`) actually correct?**
  _`App()` has 18 INFERRED edges - model-reasoned connections that need verification._
- **What connects `PUBLIC`, `AUTHENTICATED`, `ADMIN` to the rest of the system?**
  _52 weakly-connected nodes found - possible missing edges._
- **Should `instant` be split into smaller, more focused modules?**
  _Cohesion score 0.05813234384662956 - nodes in this community are weakly interconnected._
- **Why does `handleSaveDraft()` connect `theme.mjs` to `SellPage.tsx`?**
  _High betweenness centrality (0.075) - this node is a cross-community bridge._
- **Should `PendingRegistration` be split into smaller, more focused modules?**
  _Cohesion score 0.11829268292682926 - nodes in this community are weakly interconnected._
- **Should `ChatServiceTest.java` be split into smaller, more focused modules?**
  _Cohesion score 0.13690476190476192 - nodes in this community are weakly interconnected._