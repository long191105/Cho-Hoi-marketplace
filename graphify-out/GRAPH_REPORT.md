# Graph Report - student-parttime-marketplace  (2026-12-01)

## Corpus Check
- 247 files · ~298,186 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 43 file(s) not represented in the graph (top: .woff2 10, (none) 9, .drawio 8)

## Summary
- 2655 nodes · 8878 edges · 102 communities (60 shown, 42 thin omitted)
- Extraction: 82% EXTRACTED · 18% INFERRED · 0% AMBIGUOUS · INFERRED: 1555 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `967c22ad`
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
- JwtService
- SellPage.tsx
- .updateAdminStatus
- UserReportStatus
- org.springframework.transaction.annotation.Transactional
- Listing
- ChatController
- AdminReportAction
- ChatWebSocketHandler.java
- AdminController.java
- org.springframework.web.bind.annotation.GetMapping
- SecurityConfig.java
- UserNotification
- ChatConversation
- CallIceServerService
- .loginWithGoogle
- compilerOptions
- org.springframework.data.domain.Page
- .verify
- org.springframework.data.jpa.repository.JpaRepository
- SecurityRouteMatrixTest
- ChatWebSocketHandler
- compilerOptions
- sloplint.mjs
- BrevoEmailService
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
- CategoryRepository
- sloplint-render.mjs
- capture.mjs
- GoogleIdentityTokenVerifier.java
- org.junit.jupiter.api.BeforeEach
- install.mjs
- AdminPage.tsx
- AuthService
- .from
- clsLits
- twGroup
- picture.mjs
- SellDropdown
- imagegen.mjs
- org.junit.jupiter.api.Test
- checkTailwind
- ListingReportRepository
- ChatReview
- install-hook.mjs
- .create
- interface
- UserProfileResponse
- tailwind-fail/Hero.tsx
- react
- Feature.vue
- Listing
- AuthService.java
- ChatService.java
- org.springframework.http.ResponseEntity
- DemoApplication.java
- AdminStatsResponse.java
- vercel.json
- AbstractSecuredMvcTest
- AdminReportServiceTest.java
- ContactDataExposureHttpTest.java
- AdminController
- SurefireTestProfileSafetyTest.java
- UserAccount
- UserReportService
- .get
- UserProfileResponse
- ChatWebSocketConfig.java
- org.junit.jupiter.api.BeforeEach
- GeminiDescriptionService
- HealthController
- AuthResponse

## God Nodes (most connected - your core abstractions)
1. `UserAccount` - 111 edges
2. `report()` - 90 edges
3. `Listing` - 89 edges
4. `App()` - 73 edges
5. `ListingServiceTest` - 69 edges
6. `MarketplaceApi` - 64 edges
7. `ChatConversation` - 55 edges
8. `ChatServiceTest` - 54 edges
9. `ChatService` - 51 edges
10. `ListingService` - 49 edges

## Surprising Connections (you probably didn't know these)
- `handleSaveDraft()` --indirect_call--> `photos()`  [INFERRED]
  frontend/src/pages/SellPage.tsx → .agents/skills/hallmark/scripts/theme.mjs
- `ReportButtonProps` --references--> `MarketplaceApi`  [EXTRACTED]
  frontend/src/components/ReportButton.tsx → frontend/src/services/MarketplaceApi.ts
- `ChatWebSocketHandler` --references--> `ChatService`  [EXTRACTED]
  backend/demo/src/main/java/com/example/demo/chat/ChatWebSocketHandler.java → backend/demo/src/main/java/com/example/demo/service/ChatService.java
- `ChatWebSocketConfig` --references--> `ChatWebSocketHandler`  [EXTRACTED]
  backend/demo/src/main/java/com/example/demo/config/ChatWebSocketConfig.java → backend/demo/src/main/java/com/example/demo/chat/ChatWebSocketHandler.java
- `ChatConversation` --references--> `Listing`  [EXTRACTED]
  backend/demo/src/main/java/com/example/demo/model/ChatConversation.java → backend/demo/src/main/java/com/example/demo/model/Listing.java

## Import Cycles
- None detected.

## Communities (102 total, 42 thin omitted)

### Community 0 - "instant"
Cohesion: 0.06
Nodes (15): CategoryInitializer, AdminReportResponse, CategoryResponse, ListingReportSubmittedResponse, Category, ChatSale, Favorite, ListingReport (+7 more)

### Community 1 - "AdminPage.tsx"
Cohesion: 0.08
Nodes (22): useAppDialog(), adminNavigation, AdminPage(), acceptUserReport(), applyUserReportStatus(), confirmViolation(), finishInvestigation(), rejectUserReport() (+14 more)

### Community 2 - "ChatServiceTest.java"
Cohesion: 0.13
Nodes (3): CategoryInitializerTest, AdminAccountInitializerTest, ListingModerationEmailListenerTest

### Community 4 - "InboxPage"
Cohesion: 0.07
Nodes (47): ActiveCallState, CallHistoryMessage(), CallSignalEvent, CallState, ChatProductContext, ConnectionState, createCoordinatesMapUrl(), formatCallDuration() (+39 more)

### Community 6 - "App.tsx"
Cohesion: 0.07
Nodes (42): api, AppNavigationEntry, authenticateWithGoogle(), authenticationRequiredViews, ChatToast, isAppView(), NavigationOptions, AppView (+34 more)

### Community 7 - "UserReport"
Cohesion: 0.11
Nodes (12): UserReportSubmittedResponse, UserReport, UserReportReason, HARASSMENT, OTHER, PROHIBITED_ITEM, SCAM, SPAM (+4 more)

### Community 9 - "package.json"
Cohesion: 0.08
Nodes (34): devDependencies, eslint@^10.10.0, @eslint/js@^10.0.1, eslint-plugin-react-hooks@^7.1.1, eslint-plugin-react-refresh@^0.5.6, globals@^17.12.0, @types/node@^24.13.3, @types/react@^19.2.18 (+26 more)

### Community 11 - "SellPage.tsx"
Cohesion: 0.08
Nodes (39): ListingCard(), ListingDetailPreview(), ListingDetailPreviewProps, PreviewPhoto, categories, categoryImages, CategoryOption, featuredCategoryImages (+31 more)

### Community 13 - "UserReportStatus"
Cohesion: 0.13
Nodes (9): AdminUserReportResponse, UserReportStatus, CLEARED, INVESTIGATING, PENDING, REJECTED, RESOLVED, REVIEWED (+1 more)

### Community 15 - "Listing"
Cohesion: 0.07
Nodes (16): ListingCardProps, seedListings, Listing, ListingCondition, ListingData, ListingStatus, FavoritesPageProps, ListingDetailPageProps (+8 more)

### Community 16 - "ChatController"
Cohesion: 0.18
Nodes (5): ChatController, ChatReviewResponse, ChatReviewStatusResponse, CallIceServerService, RequiredParameterFixtureController

### Community 17 - "AdminReportAction"
Cohesion: 0.40
Nodes (4): AdminReportAction, DISMISS, LOCK_USER, REMOVE_LISTING

### Community 19 - "AdminController.java"
Cohesion: 0.12
Nodes (9): AuthController, CategoryController, NotificationController, ReportController, CreateReportRequest, EmailRequest, GoogleLoginRequest, MessageResponse (+1 more)

### Community 20 - "org.springframework.web.bind.annotation.GetMapping"
Cohesion: 0.15
Nodes (4): FavoriteController, ListingController, ListingResponse, PhoneResponse

### Community 21 - "SecurityConfig.java"
Cohesion: 0.10
Nodes (3): MarketplaceUserDetailsService, SecurityConfig, SecurityConfigTest

### Community 23 - "UserNotification"
Cohesion: 0.12
Nodes (9): UserNotificationResponse, UserNotification, UserNotificationType, ACCOUNT_STATUS, LISTING_APPROVED, LISTING_REJECTED, NEW_MESSAGE, REPORT_STATUS (+1 more)

### Community 24 - "ChatConversation"
Cohesion: 0.15
Nodes (3): ChatConversationResponse, ChatConversation, ChatConversationRepository

### Community 27 - "compilerOptions"
Cohesion: 0.10
Nodes (19): compilerOptions, allowArbitraryExtensions, allowImportingTsExtensions, erasableSyntaxOnly, jsx, lib, module, moduleDetection (+11 more)

### Community 28 - "org.springframework.data.domain.Page"
Cohesion: 0.14
Nodes (9): ListingStatus, ACTIVE, DELETED, EXPIRED, HIDDEN, PENDING, REJECTED, SOLD (+1 more)

### Community 31 - "SecurityRouteMatrixTest"
Cohesion: 0.12
Nodes (13): JwtAuthenticationFilterTest, SecurityRouteMatrixTest, Access, ADMIN, AUTHENTICATED, PUBLIC, Actor, ADMIN (+5 more)

### Community 33 - "compilerOptions"
Cohesion: 0.12
Nodes (16): compilerOptions, allowImportingTsExtensions, erasableSyntaxOnly, lib, module, moduleDetection, noEmit, noFallthroughCasesInSwitch (+8 more)

### Community 34 - "sloplint.mjs"
Cohesion: 0.03
Nodes (72): ANSWERED, APP_SKIP, args, BUILD_DIRS, check25(), check62(), check76(), CHECKS (+64 more)

### Community 35 - "BrevoEmailService"
Cohesion: 0.14
Nodes (4): BrevoEmailService, ListingModerationEmailEvent, ListingModerationEmailListener, BrevoEmailServiceTest

### Community 36 - "refcheck.mjs"
Cohesion: 0.04
Nodes (47): args, AS_JSON, BY_BASE, CANON, catalogFaces, clean, exemplarDir, expectations (+39 more)

### Community 38 - "ListingDraftServiceTest"
Cohesion: 0.12
Nodes (9): ListingDraftRequest, DraftPhoto, ListingCondition, NEW, USED, ListingDraft, ListingDraftRepository, ListingDraftService (+1 more)

### Community 40 - "ReportButton.tsx"
Cohesion: 0.10
Nodes (20): reasons, ReportButton(), ReportButtonProps, ReportContext, ReportModal(), addEvidence(), ReportModalProps, addReviewImages() (+12 more)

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

### Community 50 - "CategoryRepository"
Cohesion: 0.24
Nodes (3): CategoryRepository, CategoryService, CategoryServiceTest

### Community 51 - "sloplint-render.mjs"
Cohesion: 0.18
Nodes (21): CHROMES, contrast(), focusRing(), frames(), hideStyles(), inventory(), isUrl(), lineBreaks() (+13 more)

### Community 52 - "capture.mjs"
Cohesion: 0.10
Nodes (15): argv, chrome, CHROMES, HERE, isUrl, made, out, roots (+7 more)

### Community 54 - "org.junit.jupiter.api.BeforeEach"
Cohesion: 0.07
Nodes (3): AdminControllerHttpTest, JwtHttpAuthenticationTest, JwtTestTokens

### Community 55 - "install.mjs"
Cohesion: 0.13
Nodes (14): args, copyDir(), DRY, explicit, FLAGS, has(), HERE, HOME (+6 more)

### Community 56 - "AdminPage.tsx"
Cohesion: 0.08
Nodes (16): ChoHoiWordmark(), ChoHoiWordmarkProps, GoogleAuthButton(), GoogleAuthButtonProps, MarketplaceLayout(), ScrollToTopButton(), AuthPage(), AuthPageProps (+8 more)

### Community 57 - "AuthService"
Cohesion: 0.15
Nodes (4): VerifyRegistrationRequest, PendingRegistration, AuthService, AuthServiceTest

### Community 58 - ".from"
Cohesion: 0.14
Nodes (9): ChatMessageResponse, ChatMessage, ChatMessageType, CALL, IMAGE, LOCATION, MISSED_CALL, TEXT (+1 more)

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

### Community 65 - "checkTailwind"
Cohesion: 0.23
Nodes (12): checkComponentText(), checkTailwind(), closeIndex(), compInner(), directChildren(), tw54(), tw67(), twDataText() (+4 more)

### Community 68 - "install-hook.mjs"
Cohesion: 0.22
Nodes (6): args, HERE, hookEntry, ourHook(), settings, withoutOurs()

### Community 70 - "interface"
Cohesion: 0.25
Nodes (7): dependencies, interface, default_prompts, display_name, short_description, policy, allow_implicit_invocation

### Community 72 - "tailwind-fail/Hero.tsx"
Cohesion: 0.33
Nodes (3): badge, Hero(), HeroProps

### Community 73 - "react"
Cohesion: 0.12
Nodes (13): HeroProps, dependencies, lucide-react@^1.48.0, react@^19.2.8, react-dom@^19.2.8, @react-oauth/google@^0.13.5, AppDialogContext, AppDialogContextValue (+5 more)

### Community 77 - "AuthService.java"
Cohesion: 0.18
Nodes (3): PendingRegistrationRepository, UserAccountRepository, AdminAccountInitializer

### Community 83 - "AbstractSecuredMvcTest"
Cohesion: 0.08
Nodes (7): ApiExceptionHandlerCoverageHttpTest, ListingPhoneVerticalSliceTest, OwnershipVerticalSliceTest, SecuredMvcInfrastructureTest, AuthServiceAdditionalTest, AbstractSecuredMvcTest, ApiExceptionHandlerTestApplication

### Community 84 - "AdminReportServiceTest.java"
Cohesion: 0.11
Nodes (8): CurrentUserService, ListingReportService, ListingService, UserNotificationService, AdminReportServiceTest, ListingAdminSearchTest, ListingReportServiceTest, UserNotificationServiceTest

### Community 85 - "ContactDataExposureHttpTest.java"
Cohesion: 0.09
Nodes (3): ListingPhoneSecurityTest, UserProfileIdorHttpTest, TestDataFactory

### Community 86 - "AdminController"
Cohesion: 0.15
Nodes (5): AdminController, CreateCategoryRequest, ProcessReportRequest, UpdateUserReportStatusRequest, UpdateUserStatusRequest

### Community 87 - "SurefireTestProfileSafetyTest.java"
Cohesion: 0.21
Nodes (3): SurefireTestProfileSafetyTest, RequireTestProfile, TestDatasourceSafetyTest

### Community 88 - "UserAccount"
Cohesion: 0.08
Nodes (10): AdminUserResponse, UserSummary, AccountStatus, ACTIVE, LOCKED, UserAccount, UserRole, ADMIN (+2 more)

### Community 91 - "UserProfileResponse"
Cohesion: 0.44
Nodes (3): UserProfileController, UpdateAvatarRequest, UserProfileResponse

### Community 95 - "GeminiDescriptionService"
Cohesion: 0.39
Nodes (4): GenerateDescriptionController, GenerateDescriptionResponse, GenerateDescriptionRequest, GeminiDescriptionService

## Knowledge Gaps
- **52 isolated node(s):** `com.example:demo`, `CLEARED`, `INVESTIGATING`, `PENDING`, `REJECTED` (+47 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 551 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **42 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `SellPage()` connect `SellPage.tsx` to `SellDropdown`, `ReportButton.tsx`, `App.tsx`, `App`?**
  _High betweenness centrality (0.066) - this node is a cross-community bridge._
- **What connects `com.example:demo`, `CLEARED`, `INVESTIGATING` to the rest of the system?**
  _52 weakly-connected nodes found - possible missing edges._
- **Should `instant` be split into smaller, more focused modules?**
  _Cohesion score 0.06154198123999085 - nodes in this community are weakly interconnected._
- **Why does `photos()` connect `theme.mjs` to `SellPage.tsx`?**
  _High betweenness centrality (0.065) - this node is a cross-community bridge._
- **Should `AdminPage.tsx` be split into smaller, more focused modules?**
  _Cohesion score 0.0784313725490196 - nodes in this community are weakly interconnected._
- **Why does `handleSaveDraft()` connect `SellPage.tsx` to `theme.mjs`?**
  _High betweenness centrality (0.065) - this node is a cross-community bridge._
- **Should `ChatServiceTest.java` be split into smaller, more focused modules?**
  _Cohesion score 0.12682641729982466 - nodes in this community are weakly interconnected._