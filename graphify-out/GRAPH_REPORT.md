# Graph Report - student-parttime-marketplace  (2026-11-30)

## Corpus Check
- 242 files · ~295,714 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 43 file(s) not represented in the graph (top: .woff2 10, (none) 9, .drawio 8)

## Summary
- 2608 nodes · 8655 edges · 100 communities (57 shown, 43 thin omitted)
- Extraction: 83% EXTRACTED · 17% INFERRED · 0% AMBIGUOUS · INFERRED: 1485 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `4a18214f`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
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
- ChatReview
- org.springframework.transaction.annotation.Transactional
- Listing
- ChatController
- AdminReportAction
- ChatWebSocketHandler.java
- AdminController.java
- ListingResponse
- SecurityConfig.java
- .process
- UserNotification
- ChatWebSocketHandler
- org.junit.jupiter.api.Test
- .loginWithGoogle
- compilerOptions
- org.springframework.data.domain.Page
- .verify
- org.springframework.data.jpa.repository.JpaRepository
- SurefireTestProfileSafetyTest.java
- org.springframework.security.crypto.password.PasswordEncoder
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
- GoogleIdentityTokenVerifier.java
- .getEmail
- install.mjs
- AdminPage.tsx
- AuthService
- ChatService.java
- clsLits
- twGroup
- picture.mjs
- SellDropdown
- imagegen.mjs
- .submitReview
- checkTailwind
- ListingReportRepository
- .isAllowedForLockedUser
- install-hook.mjs
- ListingServiceTest
- interface
- .follow
- tailwind-fail/Hero.tsx
- CheckInPage.tsx
- Feature.vue
- Listing
- GoogleIdentityTokenVerifier.java
- ChatWebSocketConfig.java
- org.springframework.http.ResponseEntity
- DemoApplication.java
- AdminStatsResponse.java
- vercel.json
- AbstractSecuredMvcTest
- list
- ContactDataExposureHttpTest.java
- BrevoEmailServiceTest.java
- AuthServiceTest
- UserAccount
- ContactDataExposureHttpTest
- AdminControllerHttpTest
- UserReportRepository
- org.junit.jupiter.api.Tag
- org.springframework.stereotype.Service
- UserProfileResponse
- MyListingsPage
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
- `ListingDetailPageProps` --references--> `MarketplaceApi`  [EXTRACTED]
  frontend/src/pages/ListingDetailPage.tsx → frontend/src/services/MarketplaceApi.ts
- `App()` --calls--> `ListingDetailPage()`  [EXTRACTED]
  frontend/src/App.tsx → frontend/src/pages/ListingDetailPage.tsx
- `ListingDetailPage()` --calls--> `ReportButton()`  [EXTRACTED]
  frontend/src/pages/ListingDetailPage.tsx → frontend/src/components/ReportButton.tsx

## Import Cycles
- None detected.

## Communities (100 total, 43 thin omitted)

### Community 2 - "ChatServiceTest.java"
Cohesion: 0.13
Nodes (3): CategoryInitializerTest, CategoryServiceTest, ListingModerationEmailListenerTest

### Community 4 - "InboxPage"
Cohesion: 0.08
Nodes (44): ActiveCallState, CallHistoryMessage(), CallSignalEvent, CallState, ChatProductContext, ConnectionState, createCoordinatesMapUrl(), formatCallDuration() (+36 more)

### Community 6 - "App.tsx"
Cohesion: 0.07
Nodes (44): api, AppNavigationEntry, authenticateWithGoogle(), authenticationRequiredViews, isAppView(), NavigationOptions, AppView, MarketplaceLayoutProps (+36 more)

### Community 7 - "UserReport"
Cohesion: 0.13
Nodes (8): UserReportSubmittedResponse, UserReport, UserReportReason, HARASSMENT, OTHER, PROHIBITED_ITEM, SCAM, SPAM

### Community 9 - "package.json"
Cohesion: 0.08
Nodes (34): devDependencies, eslint@^10.10.0, @eslint/js@^10.0.1, eslint-plugin-react-hooks@^7.1.1, eslint-plugin-react-refresh@^0.5.6, globals@^17.12.0, @types/node@^24.13.3, @types/react@^19.2.18 (+26 more)

### Community 11 - "SellPage.tsx"
Cohesion: 0.08
Nodes (36): ListingCard(), ListingDetailPreview(), ListingDetailPreviewProps, PreviewPhoto, categories, categoryImages, CategoryOption, featuredCategoryImages (+28 more)

### Community 12 - ".updateAdminStatus"
Cohesion: 0.16
Nodes (8): UserReportStatus, CLEARED, INVESTIGATING, PENDING, REJECTED, RESOLVED, REVIEWED, UserReportServiceTest

### Community 13 - "ChatReview"
Cohesion: 0.16
Nodes (3): ChatReviewResponse, ChatReview, ChatReviewRepository

### Community 14 - "org.springframework.transaction.annotation.Transactional"
Cohesion: 0.11
Nodes (11): ChatMessageResponse, ChatConversation, ChatMessage, ChatMessageType, CALL, IMAGE, LOCATION, MISSED_CALL (+3 more)

### Community 15 - "Listing"
Cohesion: 0.07
Nodes (16): ListingCardProps, seedListings, Listing, ListingCondition, ListingData, ListingStatus, FavoritesPageProps, ListingDetailPageProps (+8 more)

### Community 16 - "ChatController"
Cohesion: 0.16
Nodes (3): ChatController, ChatConversationResponse, ChatReviewStatusResponse

### Community 17 - "AdminReportAction"
Cohesion: 0.40
Nodes (4): AdminReportAction, DISMISS, LOCK_USER, REMOVE_LISTING

### Community 19 - "AdminController.java"
Cohesion: 0.06
Nodes (22): AdminController, CreateCategoryRequest, ProcessReportRequest, UpdateUserReportStatusRequest, UpdateUserStatusRequest, AuthController, CategoryController, HealthController (+14 more)

### Community 20 - "ListingResponse"
Cohesion: 0.20
Nodes (4): ListingController, CreateListingRequest, ListingDraftRequest, DraftPhoto

### Community 21 - "SecurityConfig.java"
Cohesion: 0.11
Nodes (3): MarketplaceUserDetailsService, SecurityConfig, SecurityConfigTest

### Community 22 - ".process"
Cohesion: 0.12
Nodes (7): AdminReportResponse, ListingReportSubmittedResponse, ListingReport, ListingReportStatus, DISMISSED, OPEN, RESOLVED

### Community 23 - "UserNotification"
Cohesion: 0.10
Nodes (10): NotificationFeedResponse, UserNotificationResponse, UserNotification, UserNotificationType, ACCOUNT_STATUS, LISTING_APPROVED, LISTING_REJECTED, NEW_MESSAGE (+2 more)

### Community 27 - "compilerOptions"
Cohesion: 0.10
Nodes (19): compilerOptions, allowArbitraryExtensions, allowImportingTsExtensions, erasableSyntaxOnly, jsx, lib, module, moduleDetection (+11 more)

### Community 28 - "org.springframework.data.domain.Page"
Cohesion: 0.08
Nodes (10): AdminUserResponse, ListingStatus, ACTIVE, DELETED, EXPIRED, HIDDEN, PENDING, REJECTED (+2 more)

### Community 31 - "SurefireTestProfileSafetyTest.java"
Cohesion: 0.18
Nodes (3): SurefireTestProfileSafetyTest, RequireTestProfile, TestDatasourceSafetyTest

### Community 32 - "org.springframework.security.crypto.password.PasswordEncoder"
Cohesion: 0.24
Nodes (3): CategoryInitializer, CategoryRepository, AdminAccountInitializer

### Community 33 - "compilerOptions"
Cohesion: 0.12
Nodes (16): compilerOptions, allowImportingTsExtensions, erasableSyntaxOnly, lib, module, moduleDetection, noEmit, noFallthroughCasesInSwitch (+8 more)

### Community 34 - "sloplint.mjs"
Cohesion: 0.03
Nodes (72): ANSWERED, APP_SKIP, args, BUILD_DIRS, check25(), check62(), check76(), CHECKS (+64 more)

### Community 35 - "SecurityRouteMatrixTest"
Cohesion: 0.17
Nodes (12): SecurityRouteMatrixTest, Access, ADMIN, AUTHENTICATED, PUBLIC, Actor, ADMIN, ANONYMOUS (+4 more)

### Community 36 - "refcheck.mjs"
Cohesion: 0.04
Nodes (47): args, AS_JSON, BY_BASE, CANON, catalogFaces, clean, exemplarDir, expectations (+39 more)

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

### Community 55 - "install.mjs"
Cohesion: 0.13
Nodes (14): args, copyDir(), DRY, explicit, FLAGS, has(), HERE, HOME (+6 more)

### Community 56 - "AdminPage.tsx"
Cohesion: 0.04
Nodes (41): HeroProps, dependencies, lucide-react@^1.48.0, react@^19.2.8, react-dom@^19.2.8, @react-oauth/google@^0.13.5, AppDialogContext, AppDialogContextValue (+33 more)

### Community 57 - "AuthService"
Cohesion: 0.17
Nodes (4): RegisterRequest, PendingRegistration, PendingRegistrationRepository, AuthService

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

### Community 73 - "CheckInPage.tsx"
Cohesion: 0.28
Nodes (7): CheckInPage(), CheckInPageProps, CheckInProgress, DAILY_REWARDS, EMPTY_PROGRESS, getDateKey(), readProgress()

### Community 75 - "Listing"
Cohesion: 0.10
Nodes (4): Listing, ListingCondition, NEW, USED

### Community 83 - "AbstractSecuredMvcTest"
Cohesion: 0.10
Nodes (5): ApiExceptionHandlerCoverageHttpTest, ListingPhoneVerticalSliceTest, OwnershipVerticalSliceTest, AbstractSecuredMvcTest, ApiExceptionHandlerTestApplication

### Community 84 - "list"
Cohesion: 0.09
Nodes (14): ChatConversationRepository, ListingDraftRepository, UserAccountRepository, CurrentUserService, ListingDraftService, ListingReportService, ListingService, UserNotificationService (+6 more)

### Community 85 - "ContactDataExposureHttpTest.java"
Cohesion: 0.07
Nodes (6): ListingPhoneSecurityTest, UserProfileIdorHttpTest, SecuredMvcInfrastructureTest, FavoriteServiceTest, SearchCall, UserProfileServiceTest

### Community 86 - "BrevoEmailServiceTest.java"
Cohesion: 0.10
Nodes (4): BrevoEmailService, ListingModerationEmailEvent, ListingModerationEmailListener, BrevoEmailServiceTest

### Community 87 - "AuthServiceTest"
Cohesion: 0.19
Nodes (3): VerifyRegistrationRequest, AuthServiceAdditionalTest, AuthServiceTest

### Community 88 - "UserAccount"
Cohesion: 0.10
Nodes (9): UserSummary, AccountStatus, ACTIVE, LOCKED, UserAccount, UserRole, ADMIN, MEMBER (+1 more)

### Community 94 - "org.springframework.stereotype.Service"
Cohesion: 0.14
Nodes (5): FavoriteController, ListingResponse, Favorite, FavoriteRepository, FavoriteService

### Community 95 - "UserProfileResponse"
Cohesion: 0.33
Nodes (3): UserProfileController, UpdateAvatarRequest, UserProfileResponse

## Knowledge Gaps
- **52 isolated node(s):** `CALL`, `IMAGE`, `LOCATION`, `MISSED_CALL`, `TEXT` (+47 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 541 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **43 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `UserAccount` connect `UserAccount` to `instant`, `.getId`, `ChatServiceTest.java`, `.requireUser`, `UserReport`, `org.junit.jupiter.params.ParameterizedTest`, `JwtService`, `.updateAdminStatus`, `ChatReview`, `org.springframework.transaction.annotation.Transactional`, `ChatController`, `ChatWebSocketHandler.java`, `AdminController.java`, `.process`, `UserNotification`, `ChatWebSocketHandler`, `.loginWithGoogle`, `org.springframework.data.domain.Page`, `.verify`, `org.springframework.data.jpa.repository.JpaRepository`, `org.springframework.security.crypto.password.PasswordEncoder`, `ListingDraftServiceTest`, `.getEmail`, `ChatService.java`, `.submitReview`, `.follow`, `Listing`, `GoogleIdentityTokenVerifier.java`, `AuthService.java`, `list`, `ContactDataExposureHttpTest.java`, `AuthServiceTest`, `UserReportService`, `org.springframework.stereotype.Service`, `UserProfileResponse`, `AuthResponse`?**
  _High betweenness centrality (0.071) - this node is a cross-community bridge._
- **What connects `CALL`, `IMAGE`, `LOCATION` to the rest of the system?**
  _52 weakly-connected nodes found - possible missing edges._
- **Should `ChatServiceTest.java` be split into smaller, more focused modules?**
  _Cohesion score 0.13076923076923078 - nodes in this community are weakly interconnected._
- **Why does `SellPage()` connect `SellPage.tsx` to `SellDropdown`, `ReportButton.tsx`, `App.tsx`, `App`?**
  _High betweenness centrality (0.070) - this node is a cross-community bridge._
- **Should `MarketplaceApi` be split into smaller, more focused modules?**
  _Cohesion score 0.06763285024154589 - nodes in this community are weakly interconnected._
- **Why does `photos()` connect `theme.mjs` to `SellPage.tsx`?**
  _High betweenness centrality (0.068) - this node is a cross-community bridge._
- **Should `InboxPage` be split into smaller, more focused modules?**
  _Cohesion score 0.07918552036199095 - nodes in this community are weakly interconnected._