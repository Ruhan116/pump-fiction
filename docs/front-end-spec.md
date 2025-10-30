# PumpFiction UI/UX Specification

**Version:** 1.0
**Date:** 2025-10-30
**Author:** MacroHard Team (UX Expert: Sally)

---

## Introduction

This document defines the user experience goals, information architecture, user flows, and visual design specifications for **PumpFiction's** user interface. It serves as the foundation for visual design and frontend development, ensuring a cohesive and user-centered experience.

### Overall UX Goals & Principles

#### Target User Personas

**1. Fitness Enthusiast (USER role)**
- Age: 18-45, active lifestyle
- Goals: Track workouts and nutrition, see progress over time, get AI guidance
- Pain points: Manual tracking is tedious, unclear progress, lack of personalized guidance
- Needs: Quick logging, visual progress indicators, easy-to-understand charts, accessible AI help

**2. Professional Trainer (TRAINER role)**
- Age: 25-55, certified fitness professional
- Goals: Manage clients, schedule sessions, communicate effectively, showcase expertise
- Pain points: Fragmented tools, difficult client communication, scheduling conflicts
- Needs: Centralized client management, clear booking system, efficient messaging, professional profile

**3. Administrator (ADMIN role)**
- Age: 25-45, business/operations role
- Goals: Manage product catalog, verify trainers, maintain system quality
- Pain points: Manual verification processes, product catalog management
- Needs: Efficient admin tools, bulk operations, clear verification workflow

#### Usability Goals

1. **Ease of learning**: New users can log their first workout and food entry within 3 minutes
2. **Efficiency of use**: Regular users can log daily activities in under 30 seconds
3. **Error prevention**: Clear validation for nutrition/workout data; confirmation for booking cancellations
4. **Memorability**: Infrequent users can return after weeks and complete tasks without relearning
5. **Satisfaction**: Users feel motivated by progress visualization and AI encouragement

#### Design Principles

1. **Clarity over cleverness** - Use clear labels and familiar patterns rather than innovative but confusing UI
2. **Progressive disclosure** - Show summary data on dashboard, detailed data on-demand
3. **Immediate feedback** - Every log entry, booking, or message shows instant confirmation
4. **Mobile-first efficiency** - Optimize for one-handed use and quick interactions (Flutter cross-platform)
5. **Accessible by default** - Design meets WCAG 2.1 AA standards from the start

#### Change Log

| Date | Version | Description | Author |
|------|---------|-------------|--------|
| 2025-10-30 | 1.0 | Initial UI/UX specification created | Sally (UX Expert) |

---

## Information Architecture (IA)

### Site Map / Screen Inventory

The application is organized into logical sections based on user roles and functional areas:

```mermaid
graph TD
    A[App Entry] --> B{Authentication}
    B -->|New User| C[Onboarding Flow]
    B -->|Returning User| D[Dashboard]

    C --> C1[Create Account]
    C1 --> C2[Set Goals]
    C2 --> C3[Profile Setup]
    C3 --> D

    D --> E[Workout Section]
    D --> F[Nutrition Section]
    D --> G[Progress Section]
    D --> H[AI Chatbot]
    D --> I[Trainers Section]
    D --> J[Marketplace Section]
    D --> K[Profile/Settings]

    E --> E1[Workout Log List]
    E --> E2[Add/Edit Workout]
    E --> E3[Exercise History]

    F --> F1[Daily Nutrition Summary]
    F --> F2[Food Search & Add]
    F --> F3[Nutrition History]

    G --> G1[Weight Progress Chart]
    G --> G2[Workout Volume Chart]
    G --> G3[Goals Overview]

    H --> H1[Chat Interface]
    H --> H2[Chat History]

    I --> I1[Trainer Browse/Search]
    I --> I2[Trainer Profile]
    I --> I3[Booking Flow]
    I --> I4[My Bookings]
    I --> I5[Messages with Trainer]

    J --> J1[Product Browse/Search]
    J --> J2[Product Details]
    J --> J3[Categories]

    K --> K1[User Profile]
    K --> K2[Goals Settings]
    K --> K3[Account Settings]

    style D fill:#e1f5ff
    style H fill:#fff4e1
    style I fill:#f0e1ff
    style J fill:#e1ffe1
```

### Navigation Structure

**Primary Navigation:** Bottom Tab Bar (Flutter standard pattern for mobile)
- **Home** (Dashboard icon) - Quick access to today's summary and chatbot
- **Workouts** (Dumbbell icon) - Workout logging and history
- **Nutrition** (Apple icon) - Food tracking and daily summary
- **Progress** (Chart icon) - Progress graphs and goals
- **More** (Menu icon) - Trainers, Marketplace, Profile, Settings

**Secondary Navigation:**
- **Top App Bar**: Contextual title, back button (when navigating deep), action buttons (e.g., "Add" for workout/food)
- **Floating Action Button (FAB)**: Context-specific quick actions:
  - Dashboard: Opens AI Chatbot
  - Workouts: Add new workout
  - Nutrition: Add food entry

**Breadcrumb Strategy:**
- Flutter uses native navigation stack (push/pop)
- App bar shows current screen title
- Back button returns to previous screen
- Deep links supported for trainer profiles, product details

**Role-Specific Navigation:**
- **TRAINER role**: Additional "My Clients" tab showing bookings and messages
- **ADMIN role**: Additional "Admin Panel" option in More menu for product catalog management

---

## User Flows

### Flow 1: Log Workout

**User Goal:** Quickly log a completed workout session with exercises, sets, reps, and weight

**Entry Points:**
- Dashboard FAB (Floating Action Button)
- Workouts tab → "Add Workout" button
- Widget/notification reminder

**Success Criteria:** Workout saved to local SQLite and synced to backend; visible in workout history and reflected in progress charts

#### Flow Diagram

```mermaid
graph TD
    Start([User wants to log workout]) --> Entry{Entry point}
    Entry -->|Dashboard FAB| A1[FAB opens action menu]
    Entry -->|Workouts tab| A2[Navigate to Workouts tab]
    Entry -->|Widget reminder| A3[Tap notification]

    A1 --> B[Select 'Log Workout']
    A2 --> C[Tap 'Add Workout' button]
    A3 --> B
    C --> B

    B --> D[Add Workout Form]
    D --> E[Select/Enter Exercise Name]
    E --> F{Exercise exists?}
    F -->|Yes| G[Autocomplete suggests]
    F -->|No| H[User types new exercise]

    G --> I[Select from suggestions]
    H --> I
    I --> J[Enter Sets]
    J --> K[Enter Reps]
    K --> L[Enter Weight]
    L --> M{Add another set?}

    M -->|Yes| N[Add Set with same exercise]
    N --> J
    M -->|No| O[Set Date - defaults to today]

    O --> P[Tap 'Save']
    P --> Q{Validation}
    Q -->|Invalid| R[Show inline errors]
    Q -->|Valid| S[Save to SQLite]

    R --> D
    S --> T[Send to backend API]
    T --> U{Network available?}
    U -->|Yes| V[POST /workouts - sync immediately]
    U -->|No| W[Queue for later sync]

    V --> X[Show success toast]
    W --> X
    X --> Y[Update workout list]
    Y --> End([Workout logged successfully])

    style Start fill:#e1f5ff
    style End fill:#c8e6c9
    style R fill:#ffcdd2
```

#### Edge Cases & Error Handling:
- **No network connection:** Save locally to SQLite, show "Saved offline" message, sync when network returns
- **Backend API error (500):** Retry with exponential backoff, keep in local DB
- **Invalid input (negative sets/reps):** Inline validation prevents submission, clear error messages
- **Date in future:** Allow but show warning ("Are you logging a future workout?")
- **Duplicate detection:** If same exercise logged within 2 hours, ask "Add to previous session?"

**Notes:**
- Pre-fill date with today for speed
- Remember last used exercises for quick autocomplete
- Allow bulk entry (multiple exercises in one session)
- Offline-first approach aligns with NFR8 (local caching)

---

### Flow 2: Track Nutrition (Food Logging)

**User Goal:** Search for food, select it, specify quantity, and log nutritional intake

**Entry Points:**
- Dashboard FAB → "Log Food"
- Nutrition tab → "Add Food" button
- Meal reminder notification

**Success Criteria:** Food entry saved with calculated macros; daily nutrition summary updated; visible in history

#### Flow Diagram

```mermaid
graph TD
    Start([User wants to log food]) --> A[Open Add Food screen]
    A --> B[Focus on search field]
    B --> C{Search method}

    C -->|Type query| D[User types food name]
    C -->|Scan barcode| E[Open camera for barcode]

    E --> F[Scan product barcode]
    F --> G{Barcode recognized?}
    G -->|Yes| H[Auto-fill food data]
    G -->|No| I[Show 'Not found' message]
    I --> D

    D --> J[Search debounced 300ms]
    J --> K[Call GET /nutrition/foods/search]
    K --> L{Results found?}

    L -->|Yes - External API| M[Show results from Open Food Facts]
    L -->|Yes - Local DB| N[Show cached/saved foods]
    L -->|No results| O[Offer manual entry]

    M --> P[User selects food]
    N --> P
    O --> Q[Manual entry form]
    Q --> P

    H --> P
    P --> R[Enter quantity - default 100g]
    R --> S[Show calculated macros preview]
    S --> T[Select meal type - Breakfast/Lunch/Dinner/Snack]
    T --> U[Set date - defaults to today]
    U --> V[Tap 'Save']

    V --> W{Validation}
    W -->|Invalid| X[Show errors - quantity required]
    W -->|Valid| Y[Save to SQLite]

    X --> R
    Y --> Z[POST /nutrition/logs]
    Z --> AA{Network?}
    AA -->|Yes| AB[Sync to backend]
    AA -->|No| AC[Queue for sync]

    AB --> AD[Update daily summary]
    AC --> AD
    AD --> AE[Show success with macro breakdown]
    AE --> End([Food logged successfully])

    style Start fill:#e1f5ff
    style End fill:#c8e6c9
    style X fill:#ffcdd2
```

#### Edge Cases & Error Handling:
- **External API unavailable:** Fall back to local foods database, inform user ("Limited results - offline mode")
- **Ambiguous search results:** Show top 10 matches with calorie counts for quick scanning
- **Zero quantity entered:** Block save, show "Quantity must be greater than 0"
- **Missing macro data:** Allow save but show warning, allow manual macro entry
- **Daily goal exceeded:** Show visual indicator (red) but don't block logging
- **Barcode scan fails:** Provide fallback to manual search

**Notes:**
- Search is debounced to prevent API spam
- Recent/favorite foods appear first for speed
- Quantity defaults to 100g (standard serving)
- Macros auto-calculate based on quantity
- Meal type helps with daily breakdown visualization

---

### Flow 3: Book a Trainer

**User Goal:** Browse trainers, view availability, and request a booking

**Entry Points:**
- More tab → "Trainers"
- Dashboard recommendation widget
- Search for specific specialization

**Success Criteria:** Booking request created with status REQUESTED; trainer notified; user can track in "My Bookings"

#### Flow Diagram

```mermaid
graph TD
    Start([User wants to book trainer]) --> A[Navigate to Trainers section]
    A --> B[GET /trainers - browse list]
    B --> C{Filter/Search?}

    C -->|Filter| D[Select specialization filter]
    C -->|Search| E[Enter trainer name/keyword]
    C -->|Browse all| F[View paginated list]

    D --> F
    E --> F
    F --> G[User selects trainer card]
    G --> H[GET /trainers/:id - view profile]

    H --> I[Show bio, specialization, rating]
    I --> J{User action}
    J -->|View availability| K[GET /trainers/:id/availability]
    J -->|Read reviews| L[Show ratings & reviews]
    J -->|Message trainer| M[Open message thread]

    K --> N[Show calendar with available slots]
    N --> O[User selects date & time slot]
    O --> P{Slot available?}

    P -->|No - already booked| Q[Show 'Unavailable' message]
    P -->|Yes| R[Confirm selection]

    Q --> N
    R --> S[Add optional notes for trainer]
    S --> T[Review booking summary]
    T --> U[Tap 'Request Booking']

    U --> V{Validation}
    V -->|Invalid - past date| W[Show error message]
    V -->|Valid| X[POST /bookings]

    W --> N
    X --> Y[Create booking with status REQUESTED]
    Y --> Z[Kafka event: booking.requested]
    Z --> AA[Show success confirmation]
    AA --> AB[Navigate to 'My Bookings']
    AB --> AC[Show pending booking]
    AC --> AD{Trainer response}

    AD -->|CONFIRMED| AE[User receives notification]
    AD -->|CANCELLED| AF[User receives cancellation with reason]

    AE --> End([Booking confirmed])
    AF --> AG([Booking cancelled - suggest alternatives])

    style Start fill:#e1f5ff
    style End fill:#c8e6c9
    style AG fill:#fff9c4
    style W fill:#ffcdd2
```

#### Edge Cases & Error Handling:
- **No available trainers:** Show message "No trainers match your criteria" with "Browse all" option
- **Slot becomes unavailable during booking:** Show real-time update, suggest alternative times
- **Network error during booking:** Save draft locally, prompt retry
- **Trainer doesn't respond:** Auto-cancel after 48 hours with notification
- **Overlapping booking:** Prevent user from booking overlapping sessions with validation
- **Past date selected:** Block with clear error "Cannot book in the past"

**Notes:**
- Only REQUESTED bookings can be cancelled by users
- CONFIRMED bookings require cancellation confirmation dialog
- Trainer profiles show average response time
- Users can message trainer before booking to ask questions

---

## Wireframes & Mockups

### Primary Design Files

**Recommended Design Tool:** Figma (Free tier sufficient for prototype)
- **Project Link:** [To be created - Figma project for PumpFiction]
- **Organization:** Organize by user flow (Onboarding, Dashboard, Workouts, Nutrition, etc.)
- **Collaboration:** Share with development team for real-time access
- **Handoff:** Use Figma's Dev Mode for design-to-code handoff

**Alternative Tools (if Figma unavailable):**
- Adobe XD (Free for single active document)
- Sketch (macOS only, paid)
- Penpot (Open source alternative)

### Key Screen Layouts

#### 1. Dashboard (Home Screen)

**Purpose:** Central hub providing quick summary of today's activity and quick access to core features

**Key Elements:**
- **Top App Bar:** PumpFiction logo/title, notification bell icon, profile avatar
- **Summary Cards:**
  - Today's Workout Summary (exercises completed, total volume)
  - Daily Nutrition Summary (calories consumed vs. goal, macro breakdown with circular progress indicators)
  - Weight Progress Widget (mini-chart showing last 7 days)
- **Quick Actions Section:**
  - "Log Workout" button
  - "Log Food" button
  - "Chat with AI" button
- **Motivational Widget:** Daily streak, encouraging message from AI
- **Floating Action Button (FAB):** AI chatbot icon - always accessible
- **Bottom Navigation Bar:** Navigation (Home, Workouts, Nutrition, Progress, More)

**Interaction Notes:**
- Summary cards are tappable - navigate to detailed views
- Swipe down to refresh data
- Cards animate in on load (stagger effect)
- Empty states show onboarding hints ("Log your first workout!")

**Design File Reference:** `figma.com/file/[project-id]/Dashboard`

---

#### 2. Add Workout Screen

**Purpose:** Quick workout entry form optimized for speed and ease of use

**Key Elements:**
- **Top App Bar:** "Add Workout" title, close/back button, "Save" action button (disabled until valid)
- **Exercise Input:**
  - Autocomplete text field with recent exercises
  - Shows exercise category icons (strength, cardio, flexibility)
- **Sets Entry:** Dynamic list of set inputs
  - Each set row: Set # | Reps field | Weight field | Delete button
  - "+ Add Set" button below
- **Date Picker:** Defaults to today, calendar icon to change
- **Metadata (optional):** Notes field (collapsed by default - progressive disclosure)
- **Bottom Action Bar:** "Save Workout" primary button (full width)

**Interaction Notes:**
- Focus on exercise field on screen load
- Tab/Enter key moves between reps/weight fields for efficiency
- Success animation on save (checkmark confirmation)
- Inline validation: error states for invalid fields

**Design File Reference:** `figma.com/file/[project-id]/Add-Workout`

---

#### 3. Nutrition Search & Add Screen

**Purpose:** Find and log food with automatic macro calculation

**Key Elements:**
- **Search Bar (prominent):** Placeholder "Search foods...", barcode scan icon on right
- **Recent/Favorites Section:** Horizontal scroll of food chips (if available)
- **Search Results List:**
  - Food item cards with: Name, serving size, calories preview
  - Source indicator (cached/API)
- **Selected Food Panel (bottom sheet):**
  - Food name and image
  - Quantity input with unit selector (g, oz, serving)
  - Live macro preview (Protein/Carbs/Fat with progress bars)
  - Meal type selector (chips: Breakfast, Lunch, Dinner, Snack)
  - "Add to Log" button

**Interaction Notes:**
- Search has 300ms debounce with loading indicator
- Barcode scan opens camera overlay with guide frame
- Macro bars fill as quantity increases (visual feedback)
- Swipe down to dismiss bottom sheet
- Empty search shows popular foods

**Design File Reference:** `figma.com/file/[project-id]/Nutrition-Search`

---

#### 4. Progress Charts Screen

**Purpose:** Visualize fitness progress over time with interactive charts

**Key Elements:**
- **Top App Bar:** "Progress" title, filter icon (date range selector)
- **Tab Selector:** "Weight" | "Workouts" | "Nutrition"
- **Chart Area (large):**
  - Weight tab: Line chart with weight over time, goal line overlay
  - Workouts tab: Bar chart of weekly volume, grouped by exercise type
  - Nutrition tab: Stacked area chart of daily macros
- **Summary Stats Row:** Below chart showing key metrics (avg, min, max, trend)
- **Time Range Selector:** Chips (7D, 1M, 3M, 6M, 1Y, All)
- **Insights Card:** AI-generated observation ("You've increased squat weight by 15% this month!")

**Interaction Notes:**
- Tap data point to see exact value
- Charts animate on load and filter change
- Empty state shows "Start logging to see progress"
- Export button (top right) for sharing progress image

**Design File Reference:** `figma.com/file/[project-id]/Progress-Charts`

---

#### 5. Trainer Profile Screen

**Purpose:** Present trainer information to help users make booking decisions

**Key Elements:**
- **Hero Section:**
  - Trainer photo (circular, large)
  - Name and specialization
  - Star rating with review count
  - "Verified" badge if applicable
- **Action Buttons Row:**
  - "View Availability" (primary)
  - "Message" (secondary)
- **About Section:** Bio text (expandable if long)
- **Specializations Tags:** Chip group (Strength, HIIT, Yoga, etc.)
- **Stats Row:** Years experience, total clients, response time
- **Reviews Section:**
  - Review cards with user name, rating, comment, date
  - "See All Reviews" button
- **Availability Preview:** Next 3 available slots

**Interaction Notes:**
- Scroll to reveal sticky action bar (View Availability + Message)
- Tap rating to filter/view reviews
- Swipe review cards horizontally
- Share button to recommend trainer

**Design File Reference:** `figma.com/file/[project-id]/Trainer-Profile`

---

#### 6. AI Chatbot Interface

**Purpose:** Conversational AI assistant for fitness guidance

**Key Elements:**
- **Top App Bar:** "AI Assistant" title, info icon (explains capabilities), clear history button
- **Chat Messages Area:**
  - User messages (right-aligned, blue bubbles)
  - AI messages (left-aligned, gray bubbles)
  - Suggested prompts (chips below AI response)
  - Loading indicator (typing animation with three dots)
- **Disclaimer Banner (top):** "AI provides general guidance, not medical advice"
- **Input Area (bottom):**
  - Text input field with "Ask me anything..." placeholder
  - Send button (only enabled when text entered)
  - Microphone icon (voice input - future)

**Interaction Notes:**
- Auto-scroll to latest message
- Tap suggested prompt to send automatically
- Long press message to copy text
- Markdown formatting in AI responses (bold, lists)
- Context awareness: "I see you logged squats today..."

**Design File Reference:** `figma.com/file/[project-id]/AI-Chatbot`

---

## Component Library / Design System

### Design System Approach

**Strategy:** Build a custom component library using Next.js with React components, leveraging existing design systems as a foundation while customizing for PumpFiction's brand and needs.

**Recommended Foundation:** **shadcn/ui** + **Tailwind CSS**
- **Why shadcn/ui:** Copy-paste component library (not a dependency), fully customizable, TypeScript-first, accessible by default (Radix UI primitives)
- **Why Tailwind CSS:** Utility-first CSS, excellent for rapid prototyping, great Next.js integration, responsive design made easy
- **Accessibility:** Built on Radix UI primitives (WCAG 2.1 AA compliant out of the box)

**Alternative Options:**
- **Material UI (MUI):** More opinionated, heavier bundle size, but comprehensive
- **Chakra UI:** Good middle ground, excellent DX, built-in dark mode
- **Headless UI + Custom Styling:** Maximum flexibility, more setup required

**Tech Stack:**
- **Framework:** Next.js 14+ (App Router)
- **Styling:** Tailwind CSS v3+
- **Component Base:** shadcn/ui components
- **Icons:** Lucide React (tree-shakeable, consistent with shadcn/ui)
- **Charts:** Recharts (for progress visualization)
- **Forms:** React Hook Form + Zod (validation)
- **State Management:** Zustand or React Context (lightweight)

### Core Components

#### 1. Button

**Purpose:** Primary interaction element for actions throughout the app

**Variants:** `default`, `secondary`, `ghost`, `destructive`, `link`

**States:** Default, Hover, Active, Disabled, Loading

**Usage Guidelines:**
- Use `default` for primary CTAs (Save, Submit, Confirm)
- Use `secondary` for alternative actions (Cancel, Back)
- Use `destructive` for irreversible actions (Delete Workout, Cancel Booking)
- Maximum one `default` button per screen section
- Button text should be action-oriented verbs

---

#### 2. Card

**Purpose:** Container for grouped content (workout logs, nutrition summaries, trainer profiles)

**Variants:** `default`, `elevated`, `outlined`, `interactive`

**States:** Default, Hover, Loading (skeleton), Error

**Usage Guidelines:**
- Use for dashboard summary widgets and list items
- Maintain consistent padding (16px mobile, 24px desktop)
- Cards should be tappable if they lead to detail views
- Loading skeleton should match content structure

---

#### 3. Input / TextField

**Purpose:** User text entry for search, forms, and data input

**Variants:** `text`, `number`, `search`, `textarea`

**States:** Default, Focus, Filled, Error, Disabled, Success

**Usage Guidelines:**
- Always include labels (visible or aria-label for accessibility)
- Show inline validation errors below field
- Use placeholder for examples, not instructions
- Number inputs should have min/max validation
- Autocomplete attributes for better UX

---

#### 4. Progress Indicator

**Purpose:** Visual representation of goals, macros, and completion status

**Variants:** `circular`, `linear`, `ring`

**States:** In progress (0-99%), Complete (100%), Exceeded (>100%), Loading

**Usage Guidelines:**
- Show percentage label for clarity
- Use color coding (green for on-track, yellow for close, red for exceeded)
- Animate progress changes (smooth transitions)
- Circular for dashboard widgets, linear for in-line progress

---

#### 5. Dialog / Modal

**Purpose:** Focused interaction for confirmations, forms, and detailed information

**Variants:** `default`, `bottom-sheet`, `full-screen`

**States:** Open, Closed, Loading

**Usage Guidelines:**
- Use sparingly - prefer inline interactions when possible
- Always include close button (X icon) and backdrop click to close
- Confirm destructive actions ("Delete this workout?")
- Bottom sheets for quick selections on mobile
- Trap focus within dialog for accessibility

---

#### 6. Chart Components

**Purpose:** Data visualization for progress tracking

**Variants:** `line-chart`, `bar-chart`, `area-chart`

**States:** Loading (skeleton), Empty (placeholder), Populated, Interactive

**Usage Guidelines:**
- Use Recharts library for consistent charting
- Always show axis labels and units
- Tooltips on hover/tap with exact values
- Responsive - adapt to screen size
- Color code consistently (protein=blue, carbs=green, fat=orange)

---

#### 7. Toast / Notification

**Purpose:** Feedback for user actions and system events

**Variants:** `default`, `success`, `error`, `warning`

**States:** Visible, Dismissed

**Usage Guidelines:**
- Auto-dismiss after 3-5 seconds (except errors)
- Position at bottom on mobile, top on desktop
- Include action button if relevant ("Undo", "Retry")
- Don't interrupt critical user flows
- Use sparingly - prefer inline feedback

---

## Branding & Style Guide

### Visual Identity

**Brand Guidelines:** To be created (link to brand guide when available)

**Brand Personality:**
- **Energetic** - Bold colors, dynamic elements
- **Motivational** - Positive, encouraging tone
- **Professional** - Clean, trustworthy design
- **Modern** - Contemporary, tech-forward aesthetic

**Brand Values:**
- Progress over perfection
- Community and support
- Science-backed guidance
- Accessible to all fitness levels

### Color Palette

Designed for Tailwind CSS integration with Next.js. Colors are optimized for both light and dark modes (future).

| Color Type | Hex Code | Tailwind CSS Variable | Usage |
|------------|----------|----------------------|--------|
| **Primary** | `#FF6B35` | `hsl(14, 100%, 60%)` | Primary CTAs, active states, brand accent, progress indicators |
| **Secondary** | `#004E89` | `hsl(204, 100%, 27%)` | Secondary buttons, headers, links, trainer badges |
| **Accent** | `#00A8E8` | `hsl(197, 100%, 45%)` | Highlights, notifications, AI chatbot, interactive elements |
| **Success** | `#38B000` | `hsl(100, 100%, 35%)` | Positive feedback, goal completion, confirmations |
| **Warning** | `#FFB302` | `hsl(42, 100%, 51%)` | Cautions, important notices, calorie warnings |
| **Error** | `#E63946` | `hsl(356, 78%, 58%)` | Errors, destructive actions, validation failures |
| **Neutral - 50** | `#F8F9FA` | - | Background (light mode) |
| **Neutral - 100** | `#E9ECEF` | - | Card backgrounds, borders |
| **Neutral - 500** | `#6C757D` | - | Secondary text, placeholders |
| **Neutral - 900** | `#212529` | - | Primary text, headers |

**Color Usage Rules:**
- **Primary (#FF6B35):** Maximum impact - use sparingly for key actions only
- **Secondary (#004E89):** Professional trust - use for authority elements
- **Success/Warning/Error:** Semantic only - never decorative
- **Neutral tones:** 60-30-10 rule (60% neutral backgrounds, 30% secondary color, 10% primary)
- **Accessibility:** All color combinations meet WCAG 2.1 AA contrast ratios (4.5:1 for text)

### Typography

#### Font Families

- **Primary:** Inter (sans-serif) - Modern, highly legible, excellent for UI
- **Secondary:** Inter (same as primary for simplicity)
- **Monospace:** JetBrains Mono - For data display (weights, reps, macros)

**Rationale:** Inter is a variable font optimized for screens, includes extensive weights, supports 200+ languages, free and open source.

#### Type Scale

| Element | Size | Weight | Line Height | Tailwind Class | Usage |
|---------|------|--------|-------------|----------------|--------|
| **H1** | 32px (2rem) | 700 (Bold) | 40px (1.25) | `text-3xl font-bold` | Page titles, main headers |
| **H2** | 24px (1.5rem) | 600 (Semibold) | 32px (1.33) | `text-2xl font-semibold` | Section headers |
| **H3** | 20px (1.25rem) | 600 (Semibold) | 28px (1.4) | `text-xl font-semibold` | Card titles, subsections |
| **Body** | 16px (1rem) | 400 (Regular) | 24px (1.5) | `text-base` | Body text, descriptions |
| **Small** | 14px (0.875rem) | 400 (Regular) | 20px (1.43) | `text-sm` | Captions, metadata, timestamps |
| **Tiny** | 12px (0.75rem) | 500 (Medium) | 16px (1.33) | `text-xs font-medium` | Labels, badges, tags |

### Iconography

**Icon Library:** Lucide React (v0.294+)
- **Style:** Outline/stroke icons
- **Size:** 24px default, 20px small, 32px large
- **Stroke width:** 2px
- **Color:** Inherits from parent text color

**Usage Guidelines:**
- Icons should always have accessible labels (aria-label or sr-only text)
- Use semantic icons (Dumbbell for workouts, Apple for nutrition, TrendingUp for progress)
- Pair icons with text labels except for common actions
- Consistent icon size within same context

**Key Icons:**
- **Navigation:** Home, Dumbbell, Apple, TrendingUp, Menu
- **Actions:** Plus, Edit, Trash2, Check, X, Send
- **Status:** CheckCircle, AlertCircle, AlertTriangle, Info
- **Features:** MessageSquare, Calendar, User, Search, Camera

### Spacing & Layout

**Grid System:** 12-column responsive grid (Tailwind default)
- **Container max-width:** 1280px (xl breakpoint)
- **Gutter:** 16px mobile, 24px tablet, 32px desktop

**Spacing Scale** (4px base unit):

| Token | Value | Tailwind | Usage |
|-------|-------|----------|--------|
| `xs` | 4px | `space-1` | Tight spacing (icon-to-text) |
| `sm` | 8px | `space-2` | Component internal spacing |
| `md` | 16px | `space-4` | Card padding (mobile) |
| `lg` | 24px | `space-6` | Card padding (desktop), section spacing |
| `xl` | 32px | `space-8` | Page margins, major sections |
| `2xl` | 48px | `space-12` | Screen-level spacing |

**Responsive Breakpoints:**
- `sm`: 640px (small tablets)
- `md`: 768px (tablets)
- `lg`: 1024px (laptops)
- `xl`: 1280px (desktops)
- `2xl`: 1536px (large desktops)

---

## Accessibility Requirements

### Compliance Target

**Standard:** WCAG 2.1 Level AA

**Rationale:** Legal compliance (ADA, Section 508), broad disability coverage, achievable for prototype timeline, industry standard.

**Scope:** All user-facing features (USER, TRAINER, ADMIN roles)

### Key Requirements

#### Visual

**Color Contrast Ratios:**
- Normal text (< 18px): Minimum 4.5:1 contrast ratio
- Large text (≥ 18px): Minimum 3:1 contrast ratio
- UI components: Minimum 3:1 contrast ratio
- Focus indicators: Minimum 3:1 contrast against adjacent colors

**Color Independence:**
- Never use color alone to convey information
- Charts must have patterns/labels in addition to colors
- Success/error states must have icons + text + color
- Links must be underlined or have sufficient non-color distinction

**Text Sizing:**
- Minimum base font size: 16px
- Users can zoom to 200% without horizontal scrolling
- Respect user's system font size preferences

#### Interaction

**Keyboard Navigation:**
- Tab order: Logical left-to-right, top-to-bottom flow
- Enter/Space: Activates buttons and interactive elements
- Escape: Closes dialogs, modals, and dropdowns
- Arrow keys: Navigate within dropdowns, date pickers
- Visible focus indicator (2px outline, primary color)
- Focus trapped within modals/dialogs
- Skip links for bypassing navigation

**Touch Targets:**
- Minimum touch target size: 44x44px (iOS/Android guideline)
- Buttons: Minimum 44px height
- Interactive icons: 44px clickable area (even if icon is 24px)
- Spacing between targets: Minimum 8px

#### Content

**Alternative Text:**
- All images must have descriptive alt text
- Decorative images: alt="" (empty, not missing)
- Charts: Text alternative in figcaption or aria-describedby
- Icons with semantic meaning: aria-label required

**Heading Structure:**
- One h1 per page (page title)
- Logical heading hierarchy (no skipping levels)
- Headings describe content sections

**Form Labels:**
- Every input has a visible label or aria-label
- Required fields marked with aria-required
- Error messages clearly associated with fields (aria-describedby)
- Instructions provided before form

### Testing Strategy

**Automated Testing:**
- Tool: axe DevTools + @axe-core/react in Next.js tests
- CI Integration: Run on every PR
- Coverage: All pages and interactive components

**Manual Testing:**
- Keyboard navigation: Tab through entire app
- Screen reader: Test with NVDA (Windows) or VoiceOver (macOS/iOS)
- Color blindness: Chrome DevTools color vision simulation
- Zoom: Test at 200% zoom

**User Testing:**
- Include users with disabilities in prototype testing
- Collect feedback on pain points and blockers

**Testing Checklist:**
- [ ] All images have alt text
- [ ] Color contrast meets 4.5:1 for text
- [ ] All interactive elements keyboard accessible
- [ ] Focus indicators visible
- [ ] Forms have proper labels and error messages
- [ ] Headings in logical order
- [ ] No keyboard traps
- [ ] Dynamic content announces to screen readers
- [ ] Touch targets minimum 44x44px
- [ ] App works at 200% zoom

---

## Responsiveness Strategy

### Breakpoints

Our Next.js application uses Tailwind CSS's default breakpoint system, optimized for mobile-first responsive design:

| Breakpoint | Min Width | Max Width | Target Devices | Design Focus |
|------------|-----------|-----------|----------------|--------------|
| **Mobile (default)** | 0px | 639px | Smartphones (portrait) | Primary design target, one-column layout |
| **sm (Small)** | 640px | 767px | Large phones (landscape), small tablets | Two-column cards, expanded navigation |
| **md (Medium)** | 768px | 1023px | Tablets (portrait), small laptops | Multi-column layout, sidebar navigation |
| **lg (Large)** | 1024px | 1279px | Tablets (landscape), laptops | Full features visible, side-by-side panels |
| **xl (Extra Large)** | 1280px | 1535px | Desktops, large laptops | Optimized spacing, max content width |
| **2xl (2X Large)** | 1536px+ | - | Large desktops, 4K displays | Constrained max-width, centered content |

### Adaptation Patterns

#### Layout Changes

**Mobile (< 640px):**
- Single-column layout for all content
- Full-width cards with 16px side padding
- Stacked forms (one field per row)
- Bottom navigation bar (sticky)
- Full-width modals (slide up from bottom)

**Tablet (640px - 1023px):**
- Two-column grid for cards
- Sidebar navigation (collapsible drawer)
- Multi-column forms (2 columns for related fields)
- Centered modals (max-width 600px)

**Desktop (1024px+):**
- Three-column grid for cards
- Persistent sidebar navigation
- Multi-column forms (up to 3 columns)
- Larger modals (max-width 800px)
- Max content width (1280px, centered)
- Side-by-side panels

#### Navigation Changes

**Mobile (< 640px):**
- Bottom Tab Bar (5 primary tabs)
- Top App Bar (title, back button, overflow menu)
- Hamburger menu for secondary items
- FAB for AI chatbot

**Tablet (640px - 1023px):**
- Side Rail Navigation (collapsible)
- Top App Bar with breadcrumbs
- Persistent FAB or sidebar chatbot

**Desktop (1024px+):**
- Expanded Sidebar (always visible)
- Horizontal Top Bar (all actions visible)
- Optional chatbot panel in sidebar

#### Content Priority

**Always Visible (All Breakpoints):**
- Current user data (today's summary)
- Primary actions (log workout, log food)
- Critical errors and warnings
- AI chatbot access

**Progressive Enhancement (Tablet+):**
- Recent history (last 7 days)
- Secondary stats (weekly trends)
- Trainer recommendations
- Quick filters and search

**Desktop Additions (1024px+):**
- Extended history (30 days visible)
- Side-by-side comparisons
- Advanced filtering options
- Expanded AI chat panel

#### Interaction Changes

**Mobile-Specific:**
- Touch gestures (swipe to delete, pull to refresh)
- Bottom sheets for selections
- Large touch targets (minimum 44x44px)
- Sticky headers while scrolling

**Desktop-Specific:**
- Hover states (preview on hover)
- Keyboard shortcuts for power users
- Multi-selection and bulk operations
- Right-click context menus

**Tablet (Hybrid):**
- Support both touch and mouse/keyboard
- Hybrid navigation (drawer + gestures)
- Adaptive touch targets

---

## Animation & Micro-interactions

### Motion Principles

**Purpose-Driven Animation:**
- **Provide feedback:** Confirm user actions (button press, save success)
- **Direct attention:** Guide focus to important changes
- **Communicate relationships:** Show how elements connect
- **Express brand personality:** Energetic but not distracting

**Core Guidelines:**
1. **Subtle over showy** - Animations enhance, not distract
2. **Fast and responsive** - Keep durations under 300ms for interactions
3. **Respect user preferences** - Honor `prefers-reduced-motion`
4. **Consistent timing** - Use standard easing functions
5. **Purposeful motion** - Every animation serves a function

### Key Animations

**1. Button Press**
- Duration: 100ms | Easing: `ease-out`
- Scale down to 0.95, then return
- Purpose: Tactile feedback

**2. Card Entry (Stagger)**
- Duration: 200ms per card, stagger 50ms | Easing: `ease-out`
- Fade in and slide up
- Purpose: Reduces perceived loading time

**3. Toast Notification**
- Duration: 250ms in, 200ms out | Easing: `cubic-bezier(0.16, 1, 0.3, 1)`
- Slide in from bottom (mobile) or top (desktop)
- Purpose: Non-intrusive feedback

**4. Modal/Dialog Entry**
- Duration: 250ms | Easing: `ease-out`
- Backdrop fade + modal scale up from 0.95 to 1
- Purpose: Smooth transition, maintains context

**5. Progress Bar Fill**
- Duration: 500ms | Easing: `ease-in-out`
- Bar fills smoothly to new value
- Purpose: Shows progress dynamically

**6. Loading Spinner**
- Duration: 1000ms loop (infinite) | Easing: `linear`
- Circular spinner rotation
- Purpose: Indicates processing

**7. Swipe Gesture (Mobile)**
- Duration: 200ms | Easing: `ease-out`
- Item slides left, reveal delete button
- Purpose: Mobile-native interaction pattern

**8. Chart Animation**
- Duration: 800ms | Easing: `ease-out`
- Bars/lines draw in from left to right
- Purpose: Data storytelling

**9. Success Celebration**
- Duration: 500ms | Easing: `spring`
- Confetti burst or checkmark scale-up
- Purpose: Positive reinforcement, motivation

**10. Pull to Refresh**
- Duration: Variable | Easing: `ease-out`
- Spinner appears during fetch
- Purpose: Native mobile refresh pattern

### Reduced Motion Support

**Accessibility Requirement:**
- Respect `prefers-reduced-motion` media query
- Disable non-essential animations for motion-sensitive users
- Keep critical feedback animations (but simplify)

**Implementation:**
```css
@media (prefers-reduced-motion: reduce) {
  *,
  *::before,
  *::after {
    animation-duration: 0.01ms !important;
    animation-iteration-count: 1 !important;
    transition-duration: 0.01ms !important;
  }
}
```

**Recommended Library:** Framer Motion (built for Next.js, respects reduced motion by default)

---

## Performance Considerations

### Performance Goals

- **Page Load:** Initial page load under 2 seconds on 3G (Time to Interactive)
- **Interaction Response:** UI responds within 100ms to user input
- **Animation FPS:** Maintain 60fps for all animations
- **API Response:** Backend responses under 500ms (per NFR4)
- **Bundle Size:** Initial JS bundle under 200KB (gzipped)

**Target Metrics:**
- **Lighthouse Score:** 90+ across all categories
- **Core Web Vitals:**
  - LCP (Largest Contentful Paint): < 2.5s
  - FID (First Input Delay): < 100ms
  - CLS (Cumulative Layout Shift): < 0.1

### Design Strategies

#### Next.js Optimization

**Server Components:**
- Use React Server Components for static content
- Reduce client-side JavaScript bundle
- Pre-render dashboard summary cards on server

**Code Splitting:**
- Dynamic imports for heavy components (charts, chatbot)
- Route-based splitting (automatic with Next.js)
- Lazy load below-the-fold content

**Image Optimization:**
- Use Next.js Image component for automatic optimization
- Responsive images (srcSet) for different screen sizes
- WebP format with fallbacks
- Lazy loading for off-screen images

#### Data Fetching Strategy

**Optimistic UI Updates:**
- Update UI immediately on user action
- Sync with backend in background
- Rollback on failure

**Request Deduplication:**
- Use SWR or TanStack Query for caching
- Deduplicate simultaneous requests
- Revalidate stale data in background

**Pagination & Infinite Scroll:**
- Load workout/nutrition history in chunks (20 items per page)
- Infinite scroll for mobile, pagination for desktop
- Virtual scrolling for very long lists

#### Caching Strategy

**Browser Caching:**
- Static assets: 1 year cache (Next.js handles automatically)
- API responses: Cache with SWR (stale-while-revalidate)
- Images: Cached via CDN

**Local Storage:**
- Cache user preferences (theme, units)
- Store draft workout/food entries
- Remember recent searches

#### Rendering Optimization

**Skeleton Screens:**
- Show layout immediately while data loads
- Reduce perceived loading time

**Memoization:**
- Use React.memo for expensive components
- useMemo for heavy calculations
- useCallback for stable function references

**Virtual Lists:**
- For long lists (100+ items), use react-window
- Only render visible items

#### Asset Optimization

**JavaScript Bundle:**
- Tree-shaking (remove unused code)
- Minimize dependencies
- Use dynamic imports for large libraries

**CSS Optimization:**
- Tailwind CSS purges unused styles
- Critical CSS inlined in HTML

**Font Loading:**
- Use next/font for optimal font loading
- Subset fonts (Latin only)
- Font display: swap

#### API Performance

**Request Batching:**
- Combine multiple API calls when possible

**Compression:**
- Enable gzip/brotli compression on backend

**Parallel Requests:**
- Fetch independent data in parallel
- Use Promise.all for concurrent requests

### Performance Checklist

- [ ] Enable Next.js Image optimization
- [ ] Use Server Components where possible
- [ ] Implement skeleton screens for loading states
- [ ] Add SWR or TanStack Query for data fetching
- [ ] Optimize font loading with next/font
- [ ] Enable code splitting for heavy components
- [ ] Implement optimistic UI updates
- [ ] Add proper caching headers
- [ ] Minimize third-party scripts
- [ ] Set up performance monitoring
- [ ] Run Lighthouse audits regularly
- [ ] Test on 3G network (Chrome DevTools throttling)

---

## Next Steps

### Immediate Actions

1. **Review and Approve Specification**
   - Stakeholder review of UI/UX goals and design principles
   - Technical review by development team
   - Address feedback and finalize document

2. **Create Visual Designs in Figma**
   - Set up Figma project with component library
   - Design high-fidelity mockups for 6 key screens
   - Create interactive prototypes for user flows
   - Share with development team via Figma Dev Mode

3. **Set Up Next.js Project**
   - Initialize Next.js 14+ project with App Router
   - Install and configure Tailwind CSS
   - Set up shadcn/ui component library
   - Configure TypeScript, ESLint, Prettier

4. **Prepare Frontend Architecture Document**
   - Define folder structure and naming conventions
   - Document state management approach (Zustand/Context)
   - Define API client setup (fetch/axios)
   - Plan authentication flow (JWT integration)

5. **Establish Design Tokens**
   - Configure Tailwind config with brand colors
   - Set up custom spacing, typography scales
   - Create reusable CSS utilities
   - Document token usage guidelines

6. **Conduct User Testing (Optional)**
   - Test Figma prototypes with target users
   - Gather feedback on user flows and navigation
   - Iterate on designs based on insights

### Design Handoff Checklist

Before handing off to development team, ensure:

- [x] All user flows documented with diagrams
- [x] Component inventory complete (7 core components defined)
- [x] Accessibility requirements defined (WCAG 2.1 AA)
- [x] Responsive strategy clear (5 breakpoints, mobile-first)
- [x] Brand guidelines incorporated (colors, typography, icons)
- [x] Performance goals established (Lighthouse 90+, Core Web Vitals)
- [ ] Figma designs completed for all key screens
- [ ] Interactive prototypes available for testing
- [ ] Design tokens exported and ready for implementation
- [ ] Component specifications documented with variants/states
- [ ] Edge cases and error states designed
- [ ] Loading states and skeleton screens designed

### Development Handoff

**What Developers Need:**

1. **This UI/UX Specification Document** (✓ Complete)
2. **Figma Design Files** with:
   - All screen designs (high-fidelity)
   - Component library with variants
   - Design tokens (colors, spacing, typography)
   - Interactive prototypes for user flows
   - Annotations for interactions and states

3. **Assets Package:**
   - Logo files (SVG, PNG)
   - Icon set (Lucide React - no export needed)
   - Placeholder images for testing
   - Sample trainer/product photos (if available)

4. **Frontend Architecture Document** (to be created by dev team)
5. **API Documentation** (from backend architecture doc)

### Timeline Estimate

Based on PRD milestones and frontend complexity:

**Sprint 1-2: Foundation (2 weeks)**
- Next.js setup, design system implementation
- Core components (Button, Card, Input, Dialog)
- Authentication UI

**Sprint 3-4: Core Features (3 weeks)**
- Dashboard, Workout logging, Nutrition tracking
- Progress visualization (charts)
- Responsive layouts

**Sprint 5-6: Advanced Features (2.5 weeks)**
- AI Chatbot interface
- Trainer marketplace and booking flow
- Product marketplace (view-only)
- Polish, animations, accessibility testing

**Total Frontend Development: 7-8 weeks** (aligns with PRD total of 8-9 weeks)

### Success Criteria

The frontend is considered complete when:

- [ ] All screens from UI summary (PRD Section 5) are implemented
- [ ] All user flows (workout logging, nutrition tracking, trainer booking) work end-to-end
- [ ] Accessibility score: Lighthouse Accessibility 90+, WCAG 2.1 AA compliant
- [ ] Performance score: Lighthouse Performance 90+, Core Web Vitals passing
- [ ] Responsive design works across all breakpoints (mobile, tablet, desktop)
- [ ] All animations and micro-interactions implemented
- [ ] Integration with backend APIs successful (auth, workouts, nutrition, trainers)
- [ ] Cross-browser testing passed (Chrome, Safari, Firefox, Edge)
- [ ] User acceptance testing completed with positive feedback

### Open Questions

Questions to resolve before/during development:

1. **Dark Mode:** Should we implement dark mode in prototype, or defer to post-MVP?
2. **Offline Support:** Full offline mode with service workers, or just optimistic UI?
3. **Notifications:** Push notifications for booking confirmations, or in-app only?
4. **Barcode Scanner:** Implement camera-based barcode scan for nutrition, or text search only?
5. **Voice Input:** Add voice input for AI chatbot, or text-only for prototype?
6. **Trainer Messaging:** Real-time chat (WebSocket) or polling-based messages?

### Resources & References

**Design Tools:**
- Figma: [figma.com](https://figma.com)
- Lucide Icons: [lucide.dev](https://lucide.dev)
- Color Contrast Checker: [webaim.org/resources/contrastchecker](https://webaim.org/resources/contrastchecker/)

**Development:**
- Next.js Docs: [nextjs.org/docs](https://nextjs.org/docs)
- shadcn/ui: [ui.shadcn.com](https://ui.shadcn.com)
- Tailwind CSS: [tailwindcss.com](https://tailwindcss.com)
- Framer Motion: [framer.com/motion](https://www.framer.com/motion/)

**Testing:**
- Lighthouse CI: [github.com/GoogleChrome/lighthouse-ci](https://github.com/GoogleChrome/lighthouse-ci)
- axe DevTools: [deque.com/axe/devtools](https://www.deque.com/axe/devtools/)
- WAVE Accessibility: [wave.webaim.org](https://wave.webaim.org/)

---

## Document Version History

| Date | Version | Changes | Author |
|------|---------|---------|--------|
| 2025-10-30 | 1.0 | Initial UI/UX specification created | Sally (UX Expert) |

---

**End of UI/UX Specification**

_For questions or clarifications, contact the UX team._
