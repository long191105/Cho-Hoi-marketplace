# Graph Report - student-parttime-marketplace  (2026-11-30)

## Corpus Check
- 227 files · ~276,027 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 43 file(s) not represented in the graph (top: .woff2 10, (none) 9, .drawio 8)

## Summary
- 2352 nodes · 7127 edges · 98 communities (65 shown, 33 thin omitted)
- Extraction: 84% EXTRACTED · 16% INFERRED · 0% AMBIGUOUS · INFERRED: 1133 edges (avg confidence: 0.85)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `8385fea2`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- PendingRegistration
- ChatServiceTest.java
- MarketplaceApi
- InboxPage
- UserProfileService
- App.tsx
- UserReport
- org.springframework.web.bind.annotation.PostMapping
- package.json
- ListingService
- SellPage.tsx
- UserReportService
- Listing
- org.springframework.web.bind.annotation.RequestMapping
- Listing
- org.junit.jupiter.api.Test
- AdminReportAction
- ChatWebSocketHandler.java
- org.springframework.data.domain.Page
- ListingResponse
- SecurityConfig.java
- ChatMessageType
- org.springframework.transaction.annotation.Transactional
- ChatWebSocketHandler
- Category
- compilerOptions
- ListingReportRepository
- org.junit.jupiter.api.BeforeEach
- GoogleIdentityTokenVerifier.java
- BrevoEmailService
- org.springframework.data.jpa.repository.JpaRepository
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
- .getEmail
- install.mjs
- MyListingsPage.tsx
- AuthService.java
- AuthServiceAdditionalTest.java
- clsLits
- twGroup
- picture.mjs
- org.springframework.http.ResponseEntity
- imagegen.mjs
- .loginWithGoogle
- checkTailwind
- CallIceServerService.java
- MarketplaceLayout.tsx
- install-hook.mjs
- interface
- tailwind-fail/Hero.tsx
- SurefireTestProfileSafetyTest.java
- Feature.vue
- ListingServiceTest
- UserNotification
- ChatReview
- SellDropdown
- .verify
- GoogleIdentityTokenVerifier.java
- AdminStatsResponse.java
- vercel.json
- AbstractSecuredMvcTest
- AuthServiceTest
- ListingReport
- AccountStatus
- UserAccount
- ChatWebSocketConfig.java
- UserReportReason
- AdminPage
- ListingStatus
- ChatConversation
- UserReportStatus
- AdministrativeLocationApi.ts
- BuyingGuidePage.tsx

## God Nodes (most connected - your core abstractions)
1. `UserAccount` - 153 edges
2. `report()` - 90 edges
3. `App()` - 72 edges
4. `MarketplaceApi` - 63 edges
5. `Listing` - 60 edges
6. `ChatConversation` - 49 edges
7. `ChatService` - 48 edges
8. `InboxPage()` - 47 edges
9. `UserReport` - 46 edges
10. `AbstractSecuredMvcTest` - 45 edges

## Surprising Connections (you probably didn't know these)
- `handleSaveDraft()` --indirect_call--> `photos()`  [INFERRED]
  frontend/src/pages/SellPage.tsx → .agents/skills/hallmark/scripts/theme.mjs
- `ReportButtonProps` --references--> `MarketplaceApi`  [EXTRACTED]
  frontend/src/components/ReportButton.tsx → frontend/src/services/MarketplaceApi.ts
- `changeAvatar()` --calls--> `uploadImageToCloudinary()`  [EXTRACTED]
  frontend/src/pages/ProfilePage.tsx → frontend/src/services/CloudinaryUpload.ts
- `AuthHttpContractTest` --inherits--> `AbstractSecuredMvcTest`  [EXTRACTED]
  backend/demo/src/test/java/com/example/demo/controller/AuthHttpContractTest.java → backend/demo/src/test/java/com/example/demo/support/AbstractSecuredMvcTest.java
- `AuthHttpContractTest` --references--> `JwtTestTokens`  [EXTRACTED]
  backend/demo/src/test/java/com/example/demo/controller/AuthHttpContractTest.java → backend/demo/src/test/java/com/example/demo/support/JwtTestTokens.java

## Import Cycles
- None detected.

## Communities (98 total, 33 thin omitted)

### Community 2 - "ChatServiceTest.java"
Cohesion: 0.16
Nodes (5): UserRole, ADMIN, MEMBER, AdminAccountInitializerTest, ListingDraftServiceTest

### Community 4 - "InboxPage"
Cohesion: 0.06
Nodes (57): ReportModal(), addEvidence(), ActiveCallState, CallHistoryMessage(), CallSignalEvent, CallState, ChatProductContext, ConnectionState (+49 more)

### Community 5 - "UserProfileService"
Cohesion: 0.13
Nodes (6): UserProfileController, UpdateAvatarRequest, UserProfileResponse, UserFollowRepository, UserProfileService, UserProfileServiceTest

### Community 6 - "App.tsx"
Cohesion: 0.07
Nodes (44): api, AppNavigationEntry, authenticateWithGoogle(), authenticationRequiredViews, isAppView(), NavigationOptions, AppView, seedListings (+36 more)

### Community 8 - "org.springframework.web.bind.annotation.PostMapping"
Cohesion: 0.24
Nodes (5): ChatController, ChatConversationResponse, ChatReviewRequest, ChatReviewStatusResponse, CallIceServerService

### Community 9 - "package.json"
Cohesion: 0.08
Nodes (34): devDependencies, eslint@^10.10.0, @eslint/js@^10.0.1, eslint-plugin-react-hooks@^7.1.1, eslint-plugin-react-refresh@^0.5.6, globals@^17.12.0, @types/node@^24.13.3, @types/react@^19.2.18 (+26 more)

### Community 10 - "ListingService"
Cohesion: 0.14
Nodes (10): ChatConversationRepository, UserAccountRepository, MarketplaceUserDetailsService, CurrentUserService, FavoriteService, ListingDraftService, ListingReportService, ListingService (+2 more)

### Community 11 - "SellPage.tsx"
Cohesion: 0.09
Nodes (30): HeroProps, ListingCard(), ListingDetailPreview(), ListingDetailPreviewProps, PreviewPhoto, SellDropdownOption, SellDropdownProps, categories (+22 more)

### Community 12 - "UserReportService"
Cohesion: 0.16
Nodes (5): ReportController, CreateReportRequest, UserReportRepository, UserReportService, UserReportServiceTest

### Community 14 - "org.springframework.web.bind.annotation.RequestMapping"
Cohesion: 0.14
Nodes (7): CategoryController, HealthController, HealthResponse, NotificationController, NotificationFeedResponse, UserNotificationResponse, UserReportSubmittedResponse

### Community 15 - "Listing"
Cohesion: 0.09
Nodes (6): ListingCardProps, Listing, FavoritesPageProps, ListingDetailPageProps, ProfilePageProps, MarketplaceService

### Community 16 - "org.junit.jupiter.api.Test"
Cohesion: 0.11
Nodes (3): CreateListingRequest, AuthControllerTest, ChatServiceTest

### Community 17 - "AdminReportAction"
Cohesion: 0.40
Nodes (4): AdminReportAction, DISMISS, LOCK_USER, REMOVE_LISTING

### Community 20 - "ListingResponse"
Cohesion: 0.16
Nodes (3): ListingController, ListingResponse, PhoneResponse

### Community 22 - "ChatMessageType"
Cohesion: 0.25
Nodes (7): ChatMessageType, CALL, IMAGE, LOCATION, MISSED_CALL, TEXT, VIDEO

### Community 23 - "org.springframework.transaction.annotation.Transactional"
Cohesion: 0.13
Nodes (3): ChatMessageResponse, ChatMessage, ChatService

### Community 25 - "Category"
Cohesion: 0.12
Nodes (5): CategoryInitializer, CategoryResponse, Category, CategoryRepository, CategoryService

### Community 27 - "compilerOptions"
Cohesion: 0.10
Nodes (19): compilerOptions, allowArbitraryExtensions, allowImportingTsExtensions, erasableSyntaxOnly, jsx, lib, module, moduleDetection (+11 more)

### Community 28 - "ListingReportRepository"
Cohesion: 0.15
Nodes (3): ProcessReportRequest, ListingReportRepository, ListingReportServiceTest

### Community 32 - "org.springframework.data.jpa.repository.JpaRepository"
Cohesion: 0.14
Nodes (4): ChatMessageRepository, FavoriteRepository, ListingDraftRepository, UserNotificationRepository

### Community 33 - "compilerOptions"
Cohesion: 0.12
Nodes (16): compilerOptions, allowImportingTsExtensions, erasableSyntaxOnly, lib, module, moduleDetection, noEmit, noFallthroughCasesInSwitch (+8 more)

### Community 34 - "sloplint.mjs"
Cohesion: 0.03
Nodes (72): ANSWERED, APP_SKIP, args, BUILD_DIRS, check25(), check62(), check76(), CHECKS (+64 more)

### Community 35 - "ReportController.java"
Cohesion: 0.14
Nodes (4): RejectListingRequest, ListingCondition, NEW, USED

### Community 36 - "refcheck.mjs"
Cohesion: 0.04
Nodes (47): args, AS_JSON, BY_BASE, CANON, catalogFaces, clean, exemplarDir, expectations (+39 more)

### Community 39 - "AdminController.java"
Cohesion: 0.12
Nodes (5): AdminController, CreateCategoryRequest, UpdateUserReportStatusRequest, UpdateUserStatusRequest, AdminUserResponse

### Community 40 - "ReportButton.tsx"
Cohesion: 0.08
Nodes (19): AppDialogContextValue, useAppDialog(), reasons, ReportButton(), ReportButtonProps, ReportContext, ReportModalProps, ListingsTab (+11 more)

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
Cohesion: 0.08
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

### Community 54 - ".getEmail"
Cohesion: 0.06
Nodes (16): JwtAuthenticationFilterTest, JwtHttpAuthenticationTest, SecurityRouteMatrixTest, Access, ADMIN, AUTHENTICATED, PUBLIC, Actor (+8 more)

### Community 55 - "install.mjs"
Cohesion: 0.13
Nodes (14): args, copyDir(), DRY, explicit, FLAGS, has(), HERE, HOME (+6 more)

### Community 56 - "MyListingsPage.tsx"
Cohesion: 0.15
Nodes (10): dependencies, lucide-react@^1.48.0, react@^19.2.8, react-dom@^19.2.8, @react-oauth/google@^0.13.5, AppDialogContext, AppDialogProvider(), DialogRequest (+2 more)

### Community 57 - "AuthService.java"
Cohesion: 0.13
Nodes (6): AuthController, EmailRequest, GoogleLoginRequest, UserSummary, PendingRegistrationRepository, AuthService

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
Cohesion: 0.27
Nodes (3): ApiExceptionHandler, ApiError, FavoriteController

### Community 63 - "imagegen.mjs"
Cohesion: 0.15
Nodes (7): args, hash, n, prompt, stem, steps, [w, h]

### Community 64 - ".loginWithGoogle"
Cohesion: 0.12
Nodes (3): AuthResponse, LoginRequest, GoogleIdentity

### Community 65 - "checkTailwind"
Cohesion: 0.23
Nodes (12): checkComponentText(), checkTailwind(), closeIndex(), compInner(), directChildren(), tw54(), tw67(), twDataText() (+4 more)

### Community 67 - "MarketplaceLayout.tsx"
Cohesion: 0.07
Nodes (23): ChoHoiWordmark(), ChoHoiWordmarkProps, GoogleAuthButton(), GoogleAuthButtonProps, MarketplaceLayout(), MarketplaceLayoutProps, ScrollToTopButton(), AuthPage() (+15 more)

### Community 68 - "install-hook.mjs"
Cohesion: 0.22
Nodes (6): args, HERE, hookEntry, ourHook(), settings, withoutOurs()

### Community 70 - "interface"
Cohesion: 0.25
Nodes (7): dependencies, interface, default_prompts, display_name, short_description, policy, allow_implicit_invocation

### Community 72 - "tailwind-fail/Hero.tsx"
Cohesion: 0.33
Nodes (3): badge, Hero(), HeroProps

### Community 73 - "SurefireTestProfileSafetyTest.java"
Cohesion: 0.17
Nodes (3): SurefireTestProfileSafetyTest, RequireTestProfile, TestDatasourceSafetyTest

### Community 76 - "UserNotification"
Cohesion: 0.14
Nodes (7): UserNotification, UserNotificationType, ACCOUNT_STATUS, LISTING_APPROVED, LISTING_REJECTED, NEW_MESSAGE, REPORT_STATUS

### Community 77 - "ChatReview"
Cohesion: 0.15
Nodes (3): ChatReviewResponse, ChatReview, ChatReviewRepository

### Community 78 - "SellDropdown"
Cohesion: 0.29
Nodes (3): SellDropdown(), handleTriggerKeyDown(), openAt()

### Community 86 - "AuthServiceTest"
Cohesion: 0.35
Nodes (3): MessageResponse, RegisterRequest, AuthServiceTest

### Community 87 - "ListingReport"
Cohesion: 0.17
Nodes (7): AdminReportResponse, ListingReportSubmittedResponse, ListingReport, ListingReportStatus, DISMISSED, OPEN, RESOLVED

### Community 88 - "AccountStatus"
Cohesion: 0.67
Nodes (3): AccountStatus, ACTIVE, LOCKED

### Community 89 - "UserAccount"
Cohesion: 0.13
Nodes (4): Favorite, ListingDraft, UserAccount, UserFollow

### Community 91 - "UserReportReason"
Cohesion: 0.18
Nodes (10): UserReportReason, HARASSMENT, OTHER, PROHIBITED_ITEM, SCAM, SPAM, UserReportSourceType, CHAT (+2 more)

### Community 92 - "AdminPage"
Cohesion: 0.13
Nodes (11): AdminPage(), acceptUserReport(), applyUserReportStatus(), confirmViolation(), finishInvestigation(), rejectUserReport(), formatDateInput(), formatTime() (+3 more)

### Community 93 - "ListingStatus"
Cohesion: 0.14
Nodes (9): StatusRequest, ListingStatus, ACTIVE, DELETED, EXPIRED, HIDDEN, PENDING, REJECTED (+1 more)

### Community 94 - "ChatConversation"
Cohesion: 0.22
Nodes (3): ChatConversation, ChatSale, ChatSaleRepository

### Community 95 - "UserReportStatus"
Cohesion: 0.17
Nodes (7): UserReportStatus, CLEARED, INVESTIGATING, PENDING, REJECTED, RESOLVED, REVIEWED

### Community 96 - "AdministrativeLocationApi.ts"
Cohesion: 0.44
Nodes (9): ApiProvince, getProvinceCodeIndex(), getProvinceWards(), isApiProvince(), isLocationOption(), isRecord(), LocationOption, normalizeProvinceName() (+1 more)

### Community 97 - "BuyingGuidePage.tsx"
Cohesion: 0.40
Nodes (4): buyerSteps, BuyingGuidePage(), BuyingGuidePageProps, sellerSteps

## Knowledge Gaps
- **52 isolated node(s):** `PUBLIC`, `AUTHENTICATED`, `ADMIN`, `ANONYMOUS`, `MEMBER` (+47 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 529 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **33 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `SellPage()` connect `SellPage.tsx` to `AdministrativeLocationApi.ts`, `InboxPage`, `App.tsx`, `theme.mjs`, `SellDropdown`, `App`?**
  _High betweenness centrality (0.096) - this node is a cross-community bridge._
- **Are the 18 inferred relationships involving `App()` (e.g. with `restoreNavigation()` and `.withStatus()`) actually correct?**
  _`App()` has 18 INFERRED edges - model-reasoned connections that need verification._
- **What connects `PUBLIC`, `AUTHENTICATED`, `ADMIN` to the rest of the system?**
  _52 weakly-connected nodes found - possible missing edges._
- **Should `MarketplaceApi` be split into smaller, more focused modules?**
  _Cohesion score 0.08502024291497975 - nodes in this community are weakly interconnected._
- **Why does `handleSaveDraft()` connect `theme.mjs` to `SellPage.tsx`?**
  _High betweenness centrality (0.092) - this node is a cross-community bridge._
- **Should `InboxPage` be split into smaller, more focused modules?**
  _Cohesion score 0.05711849957374254 - nodes in this community are weakly interconnected._
- **Should `UserProfileService` be split into smaller, more focused modules?**
  _Cohesion score 0.12660028449502134 - nodes in this community are weakly interconnected._