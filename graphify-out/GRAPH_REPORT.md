# Graph Report - student-parttime-marketplace  (2026-11-29)

## Corpus Check
- 221 files · ~271,658 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 43 file(s) not represented in the graph (top: .woff2 10, (none) 9, .drawio 8)

## Summary
- 2237 nodes · 6681 edges · 84 communities (54 shown, 30 thin omitted)
- Extraction: 85% EXTRACTED · 15% INFERRED · 0% AMBIGUOUS · INFERRED: 1033 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `946ebc62`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- instant
- PendingRegistration
- ChatServiceTest.java
- MarketplaceApi
- InboxPage
- UserAccount
- App.tsx
- UserReport
- org.springframework.web.bind.annotation.PostMapping
- package.json
- org.springframework.stereotype.Service
- SellPage.tsx
- Listing
- org.springframework.web.bind.annotation.RequestMapping
- Listing
- .requireUser
- AdminReportAction
- ChatWebSocketHandler.java
- ListingService
- ListingController
- SecurityConfig.java
- ChatMessage
- ChatService
- ChatWebSocketHandler
- Category
- UserProfileController.java
- compilerOptions
- UserAccountRepository
- list
- GoogleIdentityTokenVerifier.java
- ListingPhoneApiTest.java
- compilerOptions
- sloplint.mjs
- ReportController.java
- refcheck.mjs
- ListingDraft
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
- AbstractSecuredMvcTest
- install.mjs
- MyListingsPage.tsx
- AuthService.java
- AdminAccountInitializer.java
- clsLits
- twGroup
- picture.mjs
- org.springframework.http.ResponseEntity
- imagegen.mjs
- .loginWithGoogle
- checkTailwind
- CallIceServerService.java
- lucide-react
- install-hook.mjs
- ChatConversation
- interface
- tailwind-fail/Hero.tsx
- ListingPhoneApiTest.java
- Feature.vue
- ListingServiceTest
- AuthService
- ChatReview
- SellDropdown
- .isAllowedForLockedUser
- BrevoEmailService.java
- AdminStatsResponse.java
- vercel.json
- ChatWebSocketConfig.java

## God Nodes (most connected - your core abstractions)
1. `UserAccount` - 158 edges
2. `report()` - 90 edges
3. `App()` - 72 edges
4. `MarketplaceApi` - 63 edges
5. `Listing` - 60 edges
6. `ChatConversation` - 49 edges
7. `ChatService` - 48 edges
8. `InboxPage()` - 47 edges
9. `UserReport` - 46 edges
10. `UserAccountRepository` - 45 edges

## Surprising Connections (you probably didn't know these)
- `handleSaveDraft()` --indirect_call--> `photos()`  [INFERRED]
  frontend/src/pages/SellPage.tsx → .agents/skills/hallmark/scripts/theme.mjs
- `ReportButtonProps` --references--> `MarketplaceApi`  [EXTRACTED]
  frontend/src/components/ReportButton.tsx → frontend/src/services/MarketplaceApi.ts
- `ChatWebSocketHandler` --references--> `ChatService`  [EXTRACTED]
  backend/demo/src/main/java/com/example/demo/chat/ChatWebSocketHandler.java → backend/demo/src/main/java/com/example/demo/service/ChatService.java
- `ChatWebSocketConfig` --references--> `ChatWebSocketHandler`  [EXTRACTED]
  backend/demo/src/main/java/com/example/demo/config/ChatWebSocketConfig.java → backend/demo/src/main/java/com/example/demo/chat/ChatWebSocketHandler.java
- `AdminController` --references--> `UserAccountRepository`  [EXTRACTED]
  backend/demo/src/main/java/com/example/demo/controller/AdminController.java → backend/demo/src/main/java/com/example/demo/repository/UserAccountRepository.java

## Import Cycles
- None detected.

## Communities (84 total, 30 thin omitted)

### Community 0 - "instant"
Cohesion: 0.08
Nodes (10): AdminReportResponse, ListingReportSubmittedResponse, UserNotificationResponse, ChatSale, ListingReport, ListingReportStatus, DISMISSED, OPEN (+2 more)

### Community 1 - "PendingRegistration"
Cohesion: 0.19
Nodes (4): RegisterRequest, VerifyRegistrationRequest, PendingRegistration, AuthServiceTest

### Community 2 - "ChatServiceTest.java"
Cohesion: 0.13
Nodes (6): UserRole, ADMIN, MEMBER, ListingDraftServiceTest, ListingModerationEmailListenerTest, UserNotificationServiceTest

### Community 4 - "InboxPage"
Cohesion: 0.08
Nodes (43): ActiveCallState, CallHistoryMessage(), CallSignalEvent, CallState, ChatProductContext, ConnectionState, createCoordinatesMapUrl(), formatCallDuration() (+35 more)

### Community 5 - "UserAccount"
Cohesion: 0.10
Nodes (6): UserSummary, AccountStatus, ACTIVE, LOCKED, UserAccount, AuthControllerTest

### Community 6 - "App.tsx"
Cohesion: 0.07
Nodes (41): api, AppNavigationEntry, authenticateWithGoogle(), authenticationRequiredViews, isAppView(), NavigationOptions, AppView, MarketplaceLayoutProps (+33 more)

### Community 7 - "UserReport"
Cohesion: 0.05
Nodes (22): UpdateUserReportStatusRequest, AdminUserReportResponse, UserReportSubmittedResponse, UserReport, UserReportReason, HARASSMENT, OTHER, PROHIBITED_ITEM (+14 more)

### Community 8 - "org.springframework.web.bind.annotation.PostMapping"
Cohesion: 0.23
Nodes (4): ChatController, ChatConversationResponse, ChatReviewResponse, ChatReviewStatusResponse

### Community 9 - "package.json"
Cohesion: 0.08
Nodes (34): devDependencies, eslint@^10.10.0, @eslint/js@^10.0.1, eslint-plugin-react-hooks@^7.1.1, eslint-plugin-react-refresh@^0.5.6, globals@^17.12.0, @types/node@^24.13.3, @types/react@^19.2.18 (+26 more)

### Community 10 - "org.springframework.stereotype.Service"
Cohesion: 0.14
Nodes (8): UserFollow, ListingDraftRepository, UserFollowRepository, CurrentUserService, ListingDraftService, UserNotificationService, UserProfileService, UserProfileServiceTest

### Community 11 - "SellPage.tsx"
Cohesion: 0.09
Nodes (36): ListingCard(), ListingDetailPreview(), ListingDetailPreviewProps, PreviewPhoto, categories, categoryImages, CategoryOption, featuredCategoryImages (+28 more)

### Community 14 - "org.springframework.web.bind.annotation.RequestMapping"
Cohesion: 0.13
Nodes (9): AuthController, HealthController, HealthResponse, NotificationController, ReportController, CreateReportRequest, EmailRequest, GoogleLoginRequest (+1 more)

### Community 15 - "Listing"
Cohesion: 0.09
Nodes (10): ListingCardProps, seedListings, Listing, ListingCondition, ListingData, ListingStatus, FavoritesPageProps, ListingDetailPageProps (+2 more)

### Community 17 - "AdminReportAction"
Cohesion: 0.40
Nodes (4): AdminReportAction, DISMISS, LOCK_USER, REMOVE_LISTING

### Community 19 - "ListingService"
Cohesion: 0.09
Nodes (11): ListingResponse, ListingStatus, ACTIVE, DELETED, EXPIRED, HIDDEN, PENDING, REJECTED (+3 more)

### Community 21 - "SecurityConfig.java"
Cohesion: 0.08
Nodes (3): MarketplaceUserDetailsService, SecurityConfig, SecurityConfigTest

### Community 22 - "ChatMessage"
Cohesion: 0.12
Nodes (9): ChatMessageResponse, ChatMessage, ChatMessageType, CALL, IMAGE, LOCATION, MISSED_CALL, TEXT (+1 more)

### Community 23 - "ChatService"
Cohesion: 0.10
Nodes (4): ChatReviewRequest, ChatReviewRepository, ChatSaleRepository, ChatService

### Community 25 - "Category"
Cohesion: 0.17
Nodes (4): CategoryController, CategoryResponse, Category, CategoryService

### Community 26 - "UserProfileController.java"
Cohesion: 0.33
Nodes (3): UserProfileController, UpdateAvatarRequest, UserProfileResponse

### Community 27 - "compilerOptions"
Cohesion: 0.10
Nodes (19): compilerOptions, allowArbitraryExtensions, allowImportingTsExtensions, erasableSyntaxOnly, jsx, lib, module, moduleDetection (+11 more)

### Community 28 - "UserAccountRepository"
Cohesion: 0.12
Nodes (8): ChatConversationRepository, ChatMessageRepository, ListingReportRepository, UserAccountRepository, UserReportRepository, ListingReportService, UserReportService, ListingReportServiceTest

### Community 29 - "list"
Cohesion: 0.14
Nodes (5): Favorite, CategoryRepository, FavoriteRepository, PendingRegistrationRepository, FavoriteService

### Community 32 - "ListingPhoneApiTest.java"
Cohesion: 0.08
Nodes (11): PhoneResponse, ListingCondition, NEW, USED, UserNotificationType, ACCOUNT_STATUS, LISTING_APPROVED, LISTING_REJECTED (+3 more)

### Community 33 - "compilerOptions"
Cohesion: 0.12
Nodes (16): compilerOptions, allowImportingTsExtensions, erasableSyntaxOnly, lib, module, moduleDetection, noEmit, noFallthroughCasesInSwitch (+8 more)

### Community 34 - "sloplint.mjs"
Cohesion: 0.03
Nodes (72): ANSWERED, APP_SKIP, args, BUILD_DIRS, check25(), check62(), check76(), CHECKS (+64 more)

### Community 36 - "refcheck.mjs"
Cohesion: 0.04
Nodes (47): args, AS_JSON, BY_BASE, CANON, catalogFaces, clean, exemplarDir, expectations (+39 more)

### Community 38 - "ListingDraft"
Cohesion: 0.26
Nodes (3): ListingDraftRequest, DraftPhoto, ListingDraft

### Community 39 - "AdminController.java"
Cohesion: 0.11
Nodes (5): AdminController, CreateCategoryRequest, ProcessReportRequest, UpdateUserStatusRequest, AdminUserResponse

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

### Community 54 - "AbstractSecuredMvcTest"
Cohesion: 0.07
Nodes (5): SecuredMvcInfrastructureTest, TestDatasourceSafetyTest, AbstractSecuredMvcTest, JwtTestTokens, TestDataFactory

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

### Community 62 - "org.springframework.http.ResponseEntity"
Cohesion: 0.25
Nodes (3): ApiExceptionHandler, ApiError, FavoriteController

### Community 63 - "imagegen.mjs"
Cohesion: 0.15
Nodes (7): args, hash, n, prompt, stem, steps, [w, h]

### Community 65 - "checkTailwind"
Cohesion: 0.23
Nodes (12): checkComponentText(), checkTailwind(), closeIndex(), compInner(), directChildren(), tw54(), tw67(), twDataText() (+4 more)

### Community 67 - "lucide-react"
Cohesion: 0.04
Nodes (40): HeroProps, ChoHoiWordmark(), ChoHoiWordmarkProps, GoogleAuthButton(), GoogleAuthButtonProps, MarketplaceLayout(), ScrollToTopButton(), adminNavigation (+32 more)

### Community 68 - "install-hook.mjs"
Cohesion: 0.22
Nodes (6): args, HERE, hookEntry, ourHook(), settings, withoutOurs()

### Community 70 - "interface"
Cohesion: 0.25
Nodes (7): dependencies, interface, default_prompts, display_name, short_description, policy, allow_implicit_invocation

### Community 72 - "tailwind-fail/Hero.tsx"
Cohesion: 0.33
Nodes (3): badge, Hero(), HeroProps

### Community 78 - "SellDropdown"
Cohesion: 0.20
Nodes (5): SellDropdown(), handleTriggerKeyDown(), openAt(), SellDropdownOption, SellDropdownProps

### Community 80 - "BrevoEmailService.java"
Cohesion: 0.10
Nodes (4): BrevoEmailService, ListingModerationEmailEvent, ListingModerationEmailListener, BrevoEmailServiceTest

## Knowledge Gaps
- **45 isolated node(s):** `com.example:demo`, `TEXT`, `LOCATION`, `IMAGE`, `VIDEO` (+40 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 517 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **30 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `UserAccount` connect `UserAccount` to `instant`, `PendingRegistration`, `ChatServiceTest.java`, `UserReport`, `org.springframework.web.bind.annotation.PostMapping`, `org.springframework.stereotype.Service`, `org.springframework.transaction.annotation.Transactional`, `Listing`, `org.springframework.web.bind.annotation.RequestMapping`, `.requireUser`, `ChatWebSocketHandler.java`, `ListingService`, `SecurityConfig.java`, `ChatMessage`, `ChatService`, `ChatWebSocketHandler`, `UserProfileController.java`, `UserAccountRepository`, `list`, `ListingPhoneApiTest.java`, `ListingDraft`, `AdminController.java`, `JwtService`, `AbstractSecuredMvcTest`, `AuthService.java`, `AdminAccountInitializer.java`, `.loginWithGoogle`, `CallIceServerService.java`, `ChatConversation`, `CallIceServerService.java`, `ListingPhoneApiTest.java`, `ListingServiceTest`, `ChatReview`?**
  _High betweenness centrality (0.091) - this node is a cross-community bridge._
- **Are the 18 inferred relationships involving `App()` (e.g. with `restoreNavigation()` and `.withStatus()`) actually correct?**
  _`App()` has 18 INFERRED edges - model-reasoned connections that need verification._
- **What connects `com.example:demo`, `TEXT`, `LOCATION` to the rest of the system?**
  _45 weakly-connected nodes found - possible missing edges._
- **Should `instant` be split into smaller, more focused modules?**
  _Cohesion score 0.07919506653683869 - nodes in this community are weakly interconnected._
- **Why does `SellPage()` connect `SellPage.tsx` to `ReportButton.tsx`, `SellDropdown`, `App.tsx`, `App`?**
  _High betweenness centrality (0.081) - this node is a cross-community bridge._
- **Should `ChatServiceTest.java` be split into smaller, more focused modules?**
  _Cohesion score 0.1262699564586357 - nodes in this community are weakly interconnected._
- **Why does `handleSaveDraft()` connect `SellPage.tsx` to `theme.mjs`?**
  _High betweenness centrality (0.080) - this node is a cross-community bridge._