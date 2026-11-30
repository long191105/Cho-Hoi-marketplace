# Graph Report - student-parttime-marketplace  (2026-11-30)

## Corpus Check
- 242 files · ~294,505 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 43 file(s) not represented in the graph (top: .woff2 10, (none) 9, .drawio 8)

## Summary
- 2601 nodes · 8618 edges · 97 communities (59 shown, 38 thin omitted)
- Extraction: 83% EXTRACTED · 17% INFERRED · 0% AMBIGUOUS · INFERRED: 1478 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `2cfecc85`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- instant
- PendingRegistration
- MarketplaceApi
- InboxPage
- .requireUser
- App.tsx
- UserReport
- org.junit.jupiter.api.Tag
- package.json
- JwtService
- SellPage.tsx
- .updateAdminStatus
- ListingService
- org.springframework.transaction.annotation.Transactional
- Listing
- org.springframework.web.bind.annotation.PostMapping
- AdminReportAction
- JwtAuthenticationFilter.java
- .toResponse
- ListingResponse
- SecurityConfig.java
- ChatReview
- UserNotification
- ChatWebSocketHandler
- GoogleIdentityTokenVerifier.java
- AuthResponse
- compilerOptions
- ListingService
- ListingServiceTest
- org.springframework.data.jpa.repository.JpaRepository
- ChatMessage
- CurrentUserService
- compilerOptions
- sloplint.mjs
- SecurityRouteMatrixTest
- refcheck.mjs
- ListingDraftService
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
- SurefireTestProfileSafetyTest.java
- sloplint-render.mjs
- capture.mjs
- UserReportStatus
- .getEmail
- install.mjs
- MyListingsPage.tsx
- .loginWithGoogle
- .getId
- clsLits
- twGroup
- picture.mjs
- SellDropdown
- imagegen.mjs
- UserAccountRepository
- checkTailwind
- CurrentUserService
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
- org.junit.jupiter.api.BeforeEach
- ContactDataExposureHttpTest.java
- com.example.demo.model.UserAccount
- UserAccount
- UserReportService
- org.junit.jupiter.api.Test
- AdminControllerHttpTest
- AuthController
- .process
- Favorite
- AdminController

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
- `ListingServiceTest` --references--> `CurrentUserService`  [EXTRACTED]
  backend/demo/src/test/java/com/example/demo/service/ListingServiceTest.java → backend/demo/src/main/java/com/example/demo/service/CurrentUserService.java
- `ListingServiceTest` --references--> `ListingDraftService`  [EXTRACTED]
  backend/demo/src/test/java/com/example/demo/service/ListingServiceTest.java → backend/demo/src/main/java/com/example/demo/service/ListingDraftService.java
- `ListingServiceTest` --references--> `ListingService`  [EXTRACTED]
  backend/demo/src/test/java/com/example/demo/service/ListingServiceTest.java → backend/demo/src/main/java/com/example/demo/service/ListingService.java

## Import Cycles
- None detected.

## Communities (97 total, 38 thin omitted)

### Community 0 - "instant"
Cohesion: 0.08
Nodes (6): CategoryInitializer, CategoryResponse, Category, ChatSale, CategoryRepository, CategoryService

### Community 1 - "PendingRegistration"
Cohesion: 0.15
Nodes (4): RegisterRequest, VerifyRegistrationRequest, PendingRegistration, AuthServiceTest

### Community 4 - "InboxPage"
Cohesion: 0.08
Nodes (43): ActiveCallState, CallHistoryMessage(), CallSignalEvent, CallState, ChatProductContext, ConnectionState, createCoordinatesMapUrl(), formatCallDuration() (+35 more)

### Community 6 - "App.tsx"
Cohesion: 0.07
Nodes (41): api, AppNavigationEntry, authenticateWithGoogle(), authenticationRequiredViews, isAppView(), NavigationOptions, AppView, MarketplaceLayoutProps (+33 more)

### Community 7 - "UserReport"
Cohesion: 0.13
Nodes (11): UserReport, UserReportReason, HARASSMENT, OTHER, PROHIBITED_ITEM, SCAM, SPAM, UserReportSourceType (+3 more)

### Community 9 - "package.json"
Cohesion: 0.08
Nodes (34): devDependencies, eslint@^10.10.0, @eslint/js@^10.0.1, eslint-plugin-react-hooks@^7.1.1, eslint-plugin-react-refresh@^0.5.6, globals@^17.12.0, @types/node@^24.13.3, @types/react@^19.2.18 (+26 more)

### Community 11 - "SellPage.tsx"
Cohesion: 0.09
Nodes (36): ListingCard(), ListingDetailPreview(), ListingDetailPreviewProps, PreviewPhoto, categories, categoryImages, CategoryOption, featuredCategoryImages (+28 more)

### Community 15 - "Listing"
Cohesion: 0.09
Nodes (10): ListingCardProps, seedListings, Listing, ListingCondition, ListingData, ListingStatus, FavoritesPageProps, ListingDetailPageProps (+2 more)

### Community 16 - "org.springframework.web.bind.annotation.PostMapping"
Cohesion: 0.23
Nodes (4): ChatController, ChatConversationResponse, ChatReviewStatusResponse, GoogleLoginRequest

### Community 17 - "AdminReportAction"
Cohesion: 0.50
Nodes (4): AdminReportAction, DISMISS, LOCK_USER, REMOVE_LISTING

### Community 20 - "ListingResponse"
Cohesion: 0.17
Nodes (5): ListingController, CreateListingRequest, ListingResponse, PhoneResponse, StatusRequest

### Community 21 - "SecurityConfig.java"
Cohesion: 0.11
Nodes (3): MarketplaceUserDetailsService, SecurityConfig, SecurityConfigTest

### Community 22 - "ChatReview"
Cohesion: 0.11
Nodes (3): ChatReviewResponse, ChatReview, ChatReviewRepository

### Community 23 - "UserNotification"
Cohesion: 0.13
Nodes (9): UserNotificationResponse, UserNotification, UserNotificationType, ACCOUNT_STATUS, LISTING_APPROVED, LISTING_REJECTED, NEW_MESSAGE, REPORT_STATUS (+1 more)

### Community 27 - "compilerOptions"
Cohesion: 0.10
Nodes (19): compilerOptions, allowArbitraryExtensions, allowImportingTsExtensions, erasableSyntaxOnly, jsx, lib, module, moduleDetection (+11 more)

### Community 28 - "ListingService"
Cohesion: 0.12
Nodes (9): ListingStatus, ACTIVE, DELETED, EXPIRED, HIDDEN, PENDING, REJECTED, SOLD (+1 more)

### Community 31 - "ChatMessage"
Cohesion: 0.14
Nodes (8): ChatMessage, ChatMessageType, CALL, IMAGE, LOCATION, MISSED_CALL, TEXT, VIDEO

### Community 32 - "CurrentUserService"
Cohesion: 0.25
Nodes (4): ChatConversationRepository, CurrentUserService, UserNotificationService, UserNotificationServiceTest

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

### Community 38 - "ListingDraftService"
Cohesion: 0.13
Nodes (6): ListingDraftRequest, DraftPhoto, ListingDraft, ListingDraftRepository, ListingDraftService, ListingDraftServiceTest

### Community 39 - "ListingDraftRequest.java"
Cohesion: 0.13
Nodes (5): EmailRequest, RejectListingRequest, ListingCondition, NEW, USED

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

### Community 50 - "SurefireTestProfileSafetyTest.java"
Cohesion: 0.18
Nodes (3): SurefireTestProfileSafetyTest, RequireTestProfile, TestDatasourceSafetyTest

### Community 51 - "sloplint-render.mjs"
Cohesion: 0.18
Nodes (21): CHROMES, contrast(), focusRing(), frames(), hideStyles(), inventory(), isUrl(), lineBreaks() (+13 more)

### Community 52 - "capture.mjs"
Cohesion: 0.10
Nodes (15): argv, chrome, CHROMES, HERE, isUrl, made, out, roots (+7 more)

### Community 53 - "UserReportStatus"
Cohesion: 0.17
Nodes (9): AdminUserReportResponse, UserReportStatus, CLEARED, INVESTIGATING, PENDING, REJECTED, RESOLVED, REVIEWED (+1 more)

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

### Community 62 - "SellDropdown"
Cohesion: 0.20
Nodes (5): SellDropdown(), handleTriggerKeyDown(), openAt(), SellDropdownOption, SellDropdownProps

### Community 63 - "imagegen.mjs"
Cohesion: 0.15
Nodes (7): args, hash, n, prompt, stem, steps, [w, h]

### Community 64 - "UserAccountRepository"
Cohesion: 0.16
Nodes (4): PendingRegistrationRepository, UserAccountRepository, AdminAccountInitializer, AuthService

### Community 65 - "checkTailwind"
Cohesion: 0.23
Nodes (12): checkComponentText(), checkTailwind(), closeIndex(), compInner(), directChildren(), tw54(), tw67(), twDataText() (+4 more)

### Community 66 - "CurrentUserService"
Cohesion: 0.12
Nodes (4): ReportController, CreateReportRequest, ListingReportRepository, ListingReportService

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
Cohesion: 0.11
Nodes (7): UserProfileController, UpdateAvatarRequest, UserProfileResponse, UserFollow, UserFollowRepository, UserProfileService, UserProfileIdorHttpTest

### Community 72 - "tailwind-fail/Hero.tsx"
Cohesion: 0.33
Nodes (3): badge, Hero(), HeroProps

### Community 73 - "org.springframework.web.bind.annotation.RestController"
Cohesion: 0.14
Nodes (7): CategoryController, HealthController, HealthResponse, NotificationController, NotificationFeedResponse, UserReportSubmittedResponse, RequiredParameterFixtureController

### Community 83 - "AbstractSecuredMvcTest"
Cohesion: 0.08
Nodes (7): ApiExceptionHandlerCoverageHttpTest, ListingPhoneVerticalSliceTest, OwnershipVerticalSliceTest, SecuredMvcInfrastructureTest, AuthServiceAdditionalTest, AbstractSecuredMvcTest, ApiExceptionHandlerTestApplication

### Community 84 - "org.junit.jupiter.api.BeforeEach"
Cohesion: 0.10
Nodes (7): CategoryInitializerTest, AdminAccountInitializerTest, AdminReportServiceTest, CategoryServiceTest, ListingAdminSearchTest, ListingModerationEmailListenerTest, ListingReportServiceTest

### Community 88 - "UserAccount"
Cohesion: 0.09
Nodes (10): AdminUserResponse, UserSummary, AccountStatus, ACTIVE, LOCKED, UserAccount, UserRole, ADMIN (+2 more)

### Community 90 - "org.junit.jupiter.api.Test"
Cohesion: 0.09
Nodes (3): ContactDataExposureHttpTest, JwtHttpAuthenticationTest, CallIceServerServiceTest

### Community 93 - ".process"
Cohesion: 0.13
Nodes (7): AdminReportResponse, ListingReportSubmittedResponse, ListingReport, ListingReportStatus, DISMISSED, OPEN, RESOLVED

### Community 94 - "Favorite"
Cohesion: 0.16
Nodes (4): FavoriteController, Favorite, FavoriteRepository, FavoriteService

### Community 95 - "AdminController"
Cohesion: 0.17
Nodes (5): AdminController, CreateCategoryRequest, ProcessReportRequest, UpdateUserReportStatusRequest, UpdateUserStatusRequest

## Knowledge Gaps
- **52 isolated node(s):** `DISMISS`, `LOCK_USER`, `REMOVE_LISTING`, `ACCOUNT_STATUS`, `LISTING_APPROVED` (+47 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 538 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **38 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `SellPage()` connect `SellPage.tsx` to `SellDropdown`, `ReportButton.tsx`, `App.tsx`, `App`?**
  _High betweenness centrality (0.077) - this node is a cross-community bridge._
- **What connects `DISMISS`, `LOCK_USER`, `REMOVE_LISTING` to the rest of the system?**
  _52 weakly-connected nodes found - possible missing edges._
- **Should `instant` be split into smaller, more focused modules?**
  _Cohesion score 0.08025308025308026 - nodes in this community are weakly interconnected._
- **Why does `photos()` connect `theme.mjs` to `SellPage.tsx`?**
  _High betweenness centrality (0.076) - this node is a cross-community bridge._
- **Should `ChatServiceTest.java` be split into smaller, more focused modules?**
  _Cohesion score 0.14950166112956811 - nodes in this community are weakly interconnected._
- **Why does `handleSaveDraft()` connect `SellPage.tsx` to `theme.mjs`?**
  _High betweenness centrality (0.076) - this node is a cross-community bridge._
- **Should `MarketplaceApi` be split into smaller, more focused modules?**
  _Cohesion score 0.06763285024154589 - nodes in this community are weakly interconnected._