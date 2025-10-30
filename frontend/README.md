# PumpFiction Frontend

A modern fitness tracking application built with Next.js, TypeScript, and Tailwind CSS.

## Features

- **Authentication**: Secure JWT-based authentication
- **Dashboard**: Overview of workouts and goals
- **Workout Tracking**: Log exercises with sets, reps, and weight
- **Goals Management**: Set and track fitness goals
- **Progress Visualization**: Charts showing workout history and volume
- **Responsive Design**: Mobile-first design with responsive navigation

## Tech Stack

- **Framework**: Next.js 16 with App Router
- **Language**: TypeScript
- **Styling**: Tailwind CSS v4
- **UI Components**: Custom components based on shadcn/ui
- **Forms**: React Hook Form with Zod validation
- **Data Fetching**: SWR for caching and revalidation
- **Charts**: Recharts for data visualization
- **Icons**: Lucide React

## Getting Started

### Prerequisites

- Node.js 18+ installed
- Backend services running:
  - auth-service (port 8081)
  - user-service (port 8082)
  - workout-service (port 8083)

### Installation

1. Install dependencies:
```bash
npm install
```

2. Create `.env.local` file (already created):
```bash
NEXT_PUBLIC_API_URL=http://localhost
```

3. Run the development server:
```bash
npm run dev
```

4. Open [http://localhost:3000](http://localhost:3000) in your browser

## Available Scripts

- `npm run dev` - Start development server
- `npm run build` - Build for production
- `npm run start` - Start production server
- `npm run lint` - Run ESLint

## Project Structure

```
src/
├── app/                    # Next.js app router pages
│   ├── auth/              # Authentication pages (login, register)
│   ├── dashboard/         # Dashboard page
│   ├── workouts/          # Workout pages (list, new)
│   ├── progress/          # Progress charts page
│   ├── profile/           # Profile and goals pages
│   └── layout.tsx         # Root layout with AuthProvider
├── components/            # Reusable components
│   └── ui/               # UI components (button, card, input, etc.)
├── lib/                   # Utilities and contexts
│   ├── api-client.ts     # API client with JWT handling
│   ├── auth-context.tsx  # Authentication context
│   ├── types.ts          # TypeScript types
│   └── utils.ts          # Utility functions
└── globals.css           # Global styles and design tokens
```

## API Integration

The frontend connects to three backend services:

- **Auth Service** (port 8081): User authentication and JWT tokens
- **User Service** (port 8082): User profiles and goals
- **Workout Service** (port 8083): Workout logging and tracking

### API Endpoints Used

#### Auth Service
- POST `/auth/register` - Register new user
- POST `/auth/login` - Login and get tokens
- GET `/auth/me` - Get current user
- POST `/auth/token/refresh` - Refresh access token

#### User Service
- POST `/users` - Create user profile
- GET `/users/{userId}` - Get user profile
- GET `/users/{userId}/goals` - Get user goals
- PUT `/users/{userId}/goals` - Update user goals

#### Workout Service
- POST `/workouts` - Create workout
- GET `/workouts` - Get workouts (paginated)
- GET `/workouts/{id}` - Get workout by ID
- PATCH `/workouts/{id}` - Update workout
- DELETE `/workouts/{id}` - Delete workout
- GET `/workouts/summary/weekly` - Get weekly summary

## Design System

The app follows the design specifications from `docs/front-end-spec.md`:

### Colors
- Primary: `#FF6B35` - Main actions and CTAs
- Secondary: `#004E89` - Headers and secondary buttons
- Accent: `#00A8E8` - Highlights and interactive elements
- Success: `#38B000` - Positive feedback
- Warning: `#FFB302` - Warnings
- Error: `#E63946` - Errors and destructive actions

### Typography
- Font Family: Inter (from Google Fonts)
- Accessible font sizes and weights

### Accessibility
- WCAG 2.1 AA compliant
- Keyboard navigation support
- Screen reader friendly
- Reduced motion support

## User Flows

### Registration Flow
1. User visits homepage
2. Clicks "Get Started"
3. Fills registration form (email, password, name, age, gender, height, weight)
4. Account created in auth-service
5. Profile created in user-service
6. Redirected to dashboard

### Workout Logging Flow
1. Navigate to "Workouts" → "Log Workout"
2. Enter exercise details (name, date, sets, reps, weight, notes)
3. Submit form
4. Workout saved with JWT authentication
5. Redirected to workout history

### Progress Tracking Flow
1. Navigate to "Progress"
2. Select time range (4, 8, or 12 weeks)
3. View workout count and volume charts
4. See statistics and trends

## Contributing

When adding new features:
1. Follow the existing component structure
2. Use TypeScript for type safety
3. Implement proper error handling
4. Add loading states for async operations
5. Follow the design system colors and spacing
6. Ensure responsive design (mobile-first)

## Troubleshooting

### "API Error: 401 Unauthorized"
- Check if backend services are running
- Verify JWT tokens are valid
- Try logging out and back in

### "Failed to load workouts"
- Ensure workout-service is running on port 8083
- Check if you're logged in
- Verify JWT token is being sent in headers

### Build Errors
- Clear `.next` directory: `rm -rf .next`
- Delete `node_modules` and reinstall: `rm -rf node_modules && npm install`
- Check for TypeScript errors: `npm run build`

## License

This project is part of the PumpFiction fitness platform.
