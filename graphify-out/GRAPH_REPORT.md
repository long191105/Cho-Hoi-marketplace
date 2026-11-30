# Graph Report - student-parttime-marketplace  (2026-11-30)

## Corpus Check
- 242 files · ~293,233 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 43 file(s) not represented in the graph (top: .woff2 10, (none) 9, .drawio 8)

## Summary
- 2588 nodes · 8516 edges · 93 communities (59 shown, 34 thin omitted)
- Extraction: 83% EXTRACTED · 17% INFERRED · 0% AMBIGUOUS · INFERRED: 1457 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `6fc83418`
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
- BrevoEmailService.java
- SellPage.tsx
- .updateAdminStatus
- Listing
- ReportController.java
- Listing
- CallIceServerService
- AdminReportAction
- JwtAuthenticationFilter.java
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
- ListingServiceTest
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
- ListingPhoneApiTest
- sloplint-render.mjs
- capture.mjs
- UserReportStatus
- .getEmail
- install.mjs
- MyListingsPage.tsx
- .loginWithGoogle
- PhoneResponse
- clsLits
- twGroup
- picture.mjs
- ChatReview
- imagegen.mjs
- UserAccountRepository
- checkTailwind
- UserReportService.java
- AdminPage.tsx
- install-hook.mjs
- interface
- UserProfileServiceTest
- tailwind-fail/Hero.tsx
- AdminController.java
- Feature.vue
- BrevoEmailService
- JwtService
- org.springframework.http.ResponseEntity
- AdminStatsResponse.java
- vercel.json
- AbstractSecuredMvcTest
- ContactDataExposureHttpTest.java
- ChatConversation
- UserAccount
- UserReportService
- AdminControllerHttpTest
- org.junit.jupiter.params.ParameterizedTest
- org.junit.jupiter.api.Test
- AdminController
- UserAccountRepository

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
- `OwnershipVerticalSliceTest` --references--> `ApiExceptionHandler`  [EXTRACTED]
  backend/demo/src/test/java/com/example/demo/controller/OwnershipVerticalSliceTest.java → backend/demo/src/main/java/com/example/demo/controller/ApiExceptionHandler.java
- `OwnershipVerticalSliceTest` --references--> `ChatController`  [EXTRACTED]
  backend/demo/src/test/java/com/example/demo/controller/OwnershipVerticalSliceTest.java → backend/demo/src/main/java/com/example/demo/controller/ChatController.java
- `OwnershipVerticalSliceTest` --references--> `ListingController`  [EXTRACTED]
  backend/demo/src/test/java/com/example/demo/controller/OwnershipVerticalSliceTest.java → backend/demo/src/main/java/com/example/demo/controller/ListingController.java

## Import Cycles
- None detected.

## Communities (93 total, 34 thin omitted)

### Community 0 - "instant"
Cohesion: 0.06
Nodes (14): CategoryInitializer, CategoryResponse, UserNotificationResponse, Category, UserNotification, UserNotificationType, ACCOUNT_STATUS, LISTING_APPROVED (+6 more)

### Community 1 - "PendingRegistration"
Cohesion: 0.16
Nodes (4): MessageResponse, RegisterRequest, PendingRegistration, AuthService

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
Cohesion: 0.07
Nodes (3): VerifyRegistrationRequest, AuthHttpContractTest, UserProfileServiceTest

### Community 9 - "package.json"
Cohesion: 0.08
Nodes (34): devDependencies, eslint@^10.10.0, @eslint/js@^10.0.1, eslint-plugin-react-hooks@^7.1.1, eslint-plugin-react-refresh@^0.5.6, globals@^17.12.0, @types/node@^24.13.3, @types/react@^19.2.18 (+26 more)

### Community 11 - "SellPage.tsx"
Cohesion: 0.07
Nodes (33): ListingDetailPreview(), ListingDetailPreviewProps, PreviewPhoto, ReportModal(), addEvidence(), SellDropdown(), handleTriggerKeyDown(), openAt() (+25 more)

### Community 13 - "Listing"
Cohesion: 0.09
Nodes (7): Favorite, Listing, ListingCondition, NEW, USED, FavoriteRepository, FavoriteService

### Community 14 - "ReportController.java"
Cohesion: 0.29
Nodes (3): ReportController, CreateReportRequest, UserReportSubmittedResponse

### Community 15 - "Listing"
Cohesion: 0.08
Nodes (28): ListingCard(), ListingCardProps, categories, categoryImages, CategoryOption, featuredCategoryImages, locations, seedListings (+20 more)

### Community 17 - "AdminReportAction"
Cohesion: 0.50
Nodes (4): AdminReportAction, DISMISS, LOCK_USER, REMOVE_LISTING

### Community 19 - "ListingDraftService"
Cohesion: 0.15
Nodes (6): ListingDraftRequest, DraftPhoto, ListingDraft, ListingDraftRepository, ListingDraftService, ListingDraftServiceTest

### Community 20 - "ListingController"
Cohesion: 0.18
Nodes (4): ListingController, CreateListingRequest, ListingResponse, StatusRequest

### Community 21 - "SecurityConfig.java"
Cohesion: 0.07
Nodes (4): ChatWebSocketConfig, DemoApplication, SecurityConfig, SecurityConfigTest

### Community 22 - "MarketplaceApi.ts"
Cohesion: 0.07
Nodes (37): adminNavigation, AdminPage(), acceptUserReport(), applyUserReportStatus(), confirmViolation(), finishInvestigation(), rejectUserReport(), AdminPageProps (+29 more)

### Community 23 - "ChatMessage"
Cohesion: 0.15
Nodes (8): ChatMessage, ChatMessageType, CALL, IMAGE, LOCATION, MISSED_CALL, TEXT, VIDEO

### Community 26 - ".process"
Cohesion: 0.17
Nodes (7): AdminReportResponse, ListingReportSubmittedResponse, ListingReport, ListingReportStatus, DISMISSED, OPEN, RESOLVED

### Community 27 - "compilerOptions"
Cohesion: 0.10
Nodes (19): compilerOptions, allowArbitraryExtensions, allowImportingTsExtensions, erasableSyntaxOnly, jsx, lib, module, moduleDetection (+11 more)

### Community 28 - "ListingService"
Cohesion: 0.11
Nodes (10): ListingStatus, ACTIVE, DELETED, EXPIRED, HIDDEN, PENDING, REJECTED, SOLD (+2 more)

### Community 32 - "org.junit.jupiter.api.BeforeEach"
Cohesion: 0.11
Nodes (8): CategoryInitializerTest, AdminAccountInitializerTest, AuthServiceAdditionalTest, CategoryServiceTest, FavoriteServiceTest, ListingAdminSearchTest, ListingModerationEmailListenerTest, UserNotificationServiceTest

### Community 33 - "compilerOptions"
Cohesion: 0.12
Nodes (16): compilerOptions, allowImportingTsExtensions, erasableSyntaxOnly, lib, module, moduleDetection, noEmit, noFallthroughCasesInSwitch (+8 more)

### Community 34 - "sloplint.mjs"
Cohesion: 0.03
Nodes (72): ANSWERED, APP_SKIP, args, BUILD_DIRS, check25(), check62(), check76(), CHECKS (+64 more)

### Community 35 - "SecurityRouteMatrixTest"
Cohesion: 0.07
Nodes (15): JwtAuthenticationFilterTest, Access, ADMIN, AUTHENTICATED, PUBLIC, Actor, ADMIN, ANONYMOUS (+7 more)

### Community 36 - "refcheck.mjs"
Cohesion: 0.04
Nodes (47): args, AS_JSON, BY_BASE, CANON, catalogFaces, clean, exemplarDir, expectations (+39 more)

### Community 38 - "ChatController"
Cohesion: 0.21
Nodes (4): ChatController, ChatConversationResponse, ChatReviewResponse, ChatReviewStatusResponse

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
Cohesion: 0.12
Nodes (9): AdminUserReportResponse, UserReportStatus, CLEARED, INVESTIGATING, PENDING, REJECTED, RESOLVED, REVIEWED (+1 more)

### Community 55 - "install.mjs"
Cohesion: 0.13
Nodes (14): args, copyDir(), DRY, explicit, FLAGS, has(), HERE, HOME (+6 more)

### Community 56 - "MyListingsPage.tsx"
Cohesion: 0.06
Nodes (22): dependencies, lucide-react@^1.48.0, react@^19.2.8, react-dom@^19.2.8, @react-oauth/google@^0.13.5, AppDialogContext, AppDialogContextValue, useAppDialog() (+14 more)

### Community 57 - ".loginWithGoogle"
Cohesion: 0.18
Nodes (4): AuthResponse, LoginRequest, GoogleIdentity, AuthServiceTest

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
Cohesion: 0.08
Nodes (18): HeroProps, ChoHoiWordmark(), ChoHoiWordmarkProps, GoogleAuthButton(), GoogleAuthButtonProps, MarketplaceLayout(), ScrollToTopButton(), AuthPage() (+10 more)

### Community 68 - "install-hook.mjs"
Cohesion: 0.22
Nodes (6): args, HERE, hookEntry, ourHook(), settings, withoutOurs()

### Community 70 - "interface"
Cohesion: 0.25
Nodes (7): dependencies, interface, default_prompts, display_name, short_description, policy, allow_implicit_invocation

### Community 71 - "UserProfileServiceTest"
Cohesion: 0.19
Nodes (6): UserProfileController, UpdateAvatarRequest, UserProfileResponse, UserFollow, UserFollowRepository, UserProfileService

### Community 72 - "tailwind-fail/Hero.tsx"
Cohesion: 0.33
Nodes (3): badge, Hero(), HeroProps

### Community 73 - "AdminController.java"
Cohesion: 0.18
Nodes (8): AuthController, CategoryController, HealthController, HealthResponse, NotificationController, EmailRequest, NotificationFeedResponse, RequiredParameterFixtureController

### Community 79 - "org.springframework.http.ResponseEntity"
Cohesion: 0.27
Nodes (3): ApiExceptionHandler, ApiError, FavoriteController

### Community 83 - "AbstractSecuredMvcTest"
Cohesion: 0.09
Nodes (4): ListingPhoneVerticalSliceTest, OwnershipVerticalSliceTest, AbstractSecuredMvcTest, ApiExceptionHandlerTestApplication

### Community 85 - "ContactDataExposureHttpTest.java"
Cohesion: 0.07
Nodes (4): ListingPhoneSecurityTest, UserProfileIdorHttpTest, SecuredMvcInfrastructureTest, SecurityRouteMatrixTest

### Community 86 - "ChatConversation"
Cohesion: 0.13
Nodes (3): ChatConversation, ChatSale, ChatSaleRepository

### Community 88 - "UserAccount"
Cohesion: 0.08
Nodes (11): UpdateUserStatusRequest, AdminUserResponse, UserSummary, AccountStatus, ACTIVE, LOCKED, UserAccount, UserRole (+3 more)

### Community 93 - "org.junit.jupiter.api.Test"
Cohesion: 0.09
Nodes (3): ApiExceptionHandlerCoverageHttpTest, ContactDataExposureHttpTest, JwtHttpAuthenticationTest

### Community 95 - "AdminController"
Cohesion: 0.14
Nodes (4): AdminController, CreateCategoryRequest, ProcessReportRequest, UpdateUserReportStatusRequest

### Community 99 - "UserAccountRepository"
Cohesion: 0.16
Nodes (7): ChatConversationRepository, UserAccountRepository, MarketplaceUserDetailsService, CurrentUserService, ListingReportService, UserNotificationService, ListingReportServiceTest

## Knowledge Gaps
- **52 isolated node(s):** `ACCOUNT_STATUS`, `LISTING_APPROVED`, `LISTING_REJECTED`, `NEW_MESSAGE`, `REPORT_STATUS` (+47 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 536 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **34 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `SellPage()` connect `SellPage.tsx` to `theme.mjs`, `App.tsx`, `App`?**
  _High betweenness centrality (0.075) - this node is a cross-community bridge._
- **What connects `ACCOUNT_STATUS`, `LISTING_APPROVED`, `LISTING_REJECTED` to the rest of the system?**
  _52 weakly-connected nodes found - possible missing edges._
- **Should `instant` be split into smaller, more focused modules?**
  _Cohesion score 0.05813234384662956 - nodes in this community are weakly interconnected._
- **Why does `handleSaveDraft()` connect `theme.mjs` to `SellPage.tsx`?**
  _High betweenness centrality (0.074) - this node is a cross-community bridge._
- **Should `ChatServiceTest.java` be split into smaller, more focused modules?**
  _Cohesion score 0.12429378531073447 - nodes in this community are weakly interconnected._
- **Should `MarketplaceApi` be split into smaller, more focused modules?**
  _Cohesion score 0.058823529411764705 - nodes in this community are weakly interconnected._
- **Should `InboxPage` be split into smaller, more focused modules?**
  _Cohesion score 0.06662770309760374 - nodes in this community are weakly interconnected._