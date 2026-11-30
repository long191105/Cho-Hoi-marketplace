# Graph Report - student-parttime-marketplace  (2026-11-30)

## Corpus Check
- 242 files · ~295,408 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 43 file(s) not represented in the graph (top: .woff2 10, (none) 9, .drawio 8)

## Summary
- 2606 nodes · 8653 edges · 100 communities (60 shown, 40 thin omitted)
- Extraction: 83% EXTRACTED · 17% INFERRED · 0% AMBIGUOUS · INFERRED: 1484 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `8ad5ba1f`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- instant
- .getId
- ChatServiceTest.java
- MarketplaceApi
- InboxPage
- .requireUser
- App.tsx
- UserReport
- org.junit.jupiter.params.ParameterizedTest
- package.json
- JwtService
- SellPage.tsx
- .updateAdminStatus
- ListingServiceTest.java
- org.springframework.transaction.annotation.Transactional
- Listing
- ChatController
- AdminReportAction
- ChatWebSocketHandler.java
- ListingController.java
- ListingResponse
- SecurityConfig.java
- ChatReview
- UserNotification
- ChatWebSocketHandler
- CallIceServerService.java
- .loginWithGoogle
- compilerOptions
- ListingService
- org.springframework.data.domain.Page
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
- Category
- sloplint-render.mjs
- capture.mjs
- UserReportStatus
- .getEmail
- install.mjs
- MyListingsPage.tsx
- AuthService
- ChatConversation
- clsLits
- twGroup
- picture.mjs
- SellDropdown
- imagegen.mjs
- UserNotificationType
- checkTailwind
- ListingReportRepository
- AdminPage.tsx
- install-hook.mjs
- ListingServiceTest
- interface
- UserProfileResponse
- tailwind-fail/Hero.tsx
- NotificationController.java
- Feature.vue
- Listing
- GoogleIdentityTokenVerifier.java
- UserAccountRepository
- ChatWebSocketConfig.java
- org.springframework.http.ResponseEntity
- DemoApplication.java
- AdminStatsResponse.java
- vercel.json
- AbstractSecuredMvcTest
- com.example.demo.repository.ListingRepository
- ContactDataExposureHttpTest.java
- BrevoEmailServiceTest.java
- org.junit.jupiter.api.Tag
- UserAccount
- UserReportService
- org.junit.jupiter.api.Tag
- org.junit.jupiter.api.Test
- CurrentUserService
- ListingService
- org.springframework.stereotype.Service
- AdminController
- .submitReview
- ChatConversation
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
- `ReportButtonProps` --references--> `MarketplaceApi`  [EXTRACTED]
  frontend/src/components/ReportButton.tsx → frontend/src/services/MarketplaceApi.ts
- `AuthService` --references--> `BrevoEmailService`  [EXTRACTED]
  backend/demo/src/main/java/com/example/demo/service/AuthService.java → backend/demo/src/main/java/com/example/demo/service/BrevoEmailService.java
- `ListingModerationEmailListener` --references--> `BrevoEmailService`  [EXTRACTED]
  backend/demo/src/main/java/com/example/demo/service/ListingModerationEmailListener.java → backend/demo/src/main/java/com/example/demo/service/BrevoEmailService.java
- `AuthServiceAdditionalTest` --references--> `BrevoEmailService`  [EXTRACTED]
  backend/demo/src/test/java/com/example/demo/service/AuthServiceAdditionalTest.java → backend/demo/src/main/java/com/example/demo/service/BrevoEmailService.java

## Import Cycles
- None detected.

## Communities (100 total, 40 thin omitted)

### Community 0 - "instant"
Cohesion: 0.13
Nodes (7): AdminReportResponse, ListingReportSubmittedResponse, ListingReport, ListingReportStatus, DISMISSED, OPEN, RESOLVED

### Community 2 - "ChatServiceTest.java"
Cohesion: 0.16
Nodes (4): CategoryInitializerTest, AdminAccountInitializerTest, CategoryServiceTest, ListingModerationEmailListenerTest

### Community 4 - "InboxPage"
Cohesion: 0.08
Nodes (43): ActiveCallState, CallHistoryMessage(), CallSignalEvent, CallState, ChatProductContext, ConnectionState, createCoordinatesMapUrl(), formatCallDuration() (+35 more)

### Community 6 - "App.tsx"
Cohesion: 0.07
Nodes (41): api, AppNavigationEntry, authenticateWithGoogle(), authenticationRequiredViews, isAppView(), NavigationOptions, AppView, MarketplaceLayoutProps (+33 more)

### Community 7 - "UserReport"
Cohesion: 0.12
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

### Community 16 - "ChatController"
Cohesion: 0.24
Nodes (4): ChatController, ChatConversationResponse, ChatReviewResponse, ChatReviewStatusResponse

### Community 17 - "AdminReportAction"
Cohesion: 0.40
Nodes (4): AdminReportAction, DISMISS, LOCK_USER, REMOVE_LISTING

### Community 19 - "ListingController.java"
Cohesion: 0.17
Nodes (6): AuthController, FavoriteController, EmailRequest, GoogleLoginRequest, MessageResponse, UserReportSubmittedResponse

### Community 20 - "ListingResponse"
Cohesion: 0.17
Nodes (6): HealthController, HealthResponse, ListingController, ListingResponse, PhoneResponse, RequiredParameterFixtureController

### Community 21 - "SecurityConfig.java"
Cohesion: 0.11
Nodes (3): MarketplaceUserDetailsService, SecurityConfig, SecurityConfigTest

### Community 27 - "compilerOptions"
Cohesion: 0.10
Nodes (19): compilerOptions, allowArbitraryExtensions, allowImportingTsExtensions, erasableSyntaxOnly, jsx, lib, module, moduleDetection (+11 more)

### Community 28 - "ListingService"
Cohesion: 0.14
Nodes (9): ListingStatus, ACTIVE, DELETED, EXPIRED, HIDDEN, PENDING, REJECTED, SOLD (+1 more)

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
Cohesion: 0.07
Nodes (16): JwtAuthenticationFilterTest, SecurityRouteMatrixTest, Access, ADMIN, AUTHENTICATED, PUBLIC, Actor, ADMIN (+8 more)

### Community 36 - "refcheck.mjs"
Cohesion: 0.04
Nodes (47): args, AS_JSON, BY_BASE, CANON, catalogFaces, clean, exemplarDir, expectations (+39 more)

### Community 38 - "ListingDraftServiceTest"
Cohesion: 0.14
Nodes (6): ListingDraftRequest, DraftPhoto, ListingDraft, ListingDraftRepository, ListingDraftService, ListingDraftServiceTest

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

### Community 50 - "Category"
Cohesion: 0.12
Nodes (6): CategoryInitializer, CategoryController, CategoryResponse, Category, CategoryRepository, CategoryService

### Community 51 - "sloplint-render.mjs"
Cohesion: 0.18
Nodes (21): CHROMES, contrast(), focusRing(), frames(), hideStyles(), inventory(), isUrl(), lineBreaks() (+13 more)

### Community 52 - "capture.mjs"
Cohesion: 0.10
Nodes (15): argv, chrome, CHROMES, HERE, isUrl, made, out, roots (+7 more)

### Community 53 - "UserReportStatus"
Cohesion: 0.11
Nodes (9): AdminUserReportResponse, UserReportStatus, CLEARED, INVESTIGATING, PENDING, REJECTED, RESOLVED, REVIEWED (+1 more)

### Community 54 - ".getEmail"
Cohesion: 0.06
Nodes (3): JwtHttpAuthenticationTest, JwtTestTokens, TestDataFactory

### Community 55 - "install.mjs"
Cohesion: 0.13
Nodes (14): args, copyDir(), DRY, explicit, FLAGS, has(), HERE, HOME (+6 more)

### Community 56 - "MyListingsPage.tsx"
Cohesion: 0.08
Nodes (19): dependencies, lucide-react@^1.48.0, react@^19.2.8, react-dom@^19.2.8, @react-oauth/google@^0.13.5, AppDialogContext, AppDialogContextValue, useAppDialog() (+11 more)

### Community 57 - "AuthService"
Cohesion: 0.14
Nodes (5): VerifyRegistrationRequest, PendingRegistration, PendingRegistrationRepository, AuthService, AuthServiceTest

### Community 58 - "ChatConversation"
Cohesion: 0.21
Nodes (3): ChatSale, ChatConversationRepository, ChatSaleRepository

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

### Community 64 - "UserNotificationType"
Cohesion: 0.16
Nodes (7): UserNotificationType, ACCOUNT_STATUS, LISTING_APPROVED, LISTING_REJECTED, NEW_MESSAGE, REPORT_STATUS, UserNotificationRepository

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
Nodes (6): UserProfileController, UpdateAvatarRequest, UserProfileResponse, UserFollow, UserFollowRepository, UserProfileService

### Community 72 - "tailwind-fail/Hero.tsx"
Cohesion: 0.33
Nodes (3): badge, Hero(), HeroProps

### Community 83 - "AbstractSecuredMvcTest"
Cohesion: 0.09
Nodes (5): ApiExceptionHandlerCoverageHttpTest, ListingPhoneVerticalSliceTest, OwnershipVerticalSliceTest, AbstractSecuredMvcTest, ApiExceptionHandlerTestApplication

### Community 84 - "com.example.demo.repository.ListingRepository"
Cohesion: 0.40
Nodes (3): ListingReportService, AdminReportServiceTest, ListingReportServiceTest

### Community 85 - "ContactDataExposureHttpTest.java"
Cohesion: 0.08
Nodes (3): ListingPhoneSecurityTest, UserProfileIdorHttpTest, SecuredMvcInfrastructureTest

### Community 87 - "org.junit.jupiter.api.Tag"
Cohesion: 0.11
Nodes (3): RegisterRequest, AuthHttpContractTest, AuthServiceAdditionalTest

### Community 88 - "UserAccount"
Cohesion: 0.10
Nodes (9): UserSummary, AccountStatus, ACTIVE, LOCKED, UserAccount, UserRole, ADMIN, MEMBER (+1 more)

### Community 89 - "UserReportService"
Cohesion: 0.17
Nodes (3): ReportController, CreateReportRequest, UserReportService

### Community 92 - "CurrentUserService"
Cohesion: 0.32
Nodes (4): CurrentUserService, UserNotificationService, ListingAdminSearchTest, UserNotificationServiceTest

### Community 94 - "org.springframework.stereotype.Service"
Cohesion: 0.18
Nodes (4): Favorite, FavoriteRepository, FavoriteService, FavoriteServiceTest

### Community 95 - "AdminController"
Cohesion: 0.11
Nodes (6): AdminController, CreateCategoryRequest, ProcessReportRequest, UpdateUserReportStatusRequest, UpdateUserStatusRequest, AdminUserResponse

## Knowledge Gaps
- **52 isolated node(s):** `DISMISS`, `LOCK_USER`, `REMOVE_LISTING`, `ACCOUNT_STATUS`, `LISTING_APPROVED` (+47 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 539 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **40 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `SellPage()` connect `SellPage.tsx` to `SellDropdown`, `ReportButton.tsx`, `App.tsx`, `App`?**
  _High betweenness centrality (0.074) - this node is a cross-community bridge._
- **What connects `DISMISS`, `LOCK_USER`, `REMOVE_LISTING` to the rest of the system?**
  _52 weakly-connected nodes found - possible missing edges._
- **Should `instant` be split into smaller, more focused modules?**
  _Cohesion score 0.13198653198653199 - nodes in this community are weakly interconnected._
- **Why does `photos()` connect `theme.mjs` to `SellPage.tsx`?**
  _High betweenness centrality (0.072) - this node is a cross-community bridge._
- **Should `.getId` be split into smaller, more focused modules?**
  _Cohesion score 0.14245014245014245 - nodes in this community are weakly interconnected._
- **Why does `handleSaveDraft()` connect `SellPage.tsx` to `theme.mjs`?**
  _High betweenness centrality (0.072) - this node is a cross-community bridge._
- **Should `MarketplaceApi` be split into smaller, more focused modules?**
  _Cohesion score 0.06763285024154589 - nodes in this community are weakly interconnected._