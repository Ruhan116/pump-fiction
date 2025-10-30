// User types
export interface UserProfile {
  userId: string;
  email: string;
  name: string;
  age: number;
  gender: 'MALE' | 'FEMALE' | 'OTHER';
  height: number;
  weight: number;
  createdAt: string;
  updatedAt: string;
}

export interface Goals {
  id: string;
  userId: string;
  targetWeight: number;
  targetCalories: number;
  targetProtein: number;
  targetCarbs: number;
  targetFat: number;
  createdAt: string;
  updatedAt: string;
}

// Workout types
export interface Workout {
  id: string;
  userId: string;
  date: string;
  exercise: string;
  sets: number;
  reps: number;
  weight: number;
  notes?: string;
  createdAt: string;
  updatedAt: string;
}

export interface WorkoutFormData {
  date: string;
  exercise: string;
  sets: number;
  reps: number;
  weight: number;
  notes?: string;
}

export interface WorkoutsResponse {
  content: Workout[];
  currentPage: number;
  totalPages: number;
  totalElements: number;
  pageSize: number;
}

export interface WeeklySummary {
  periodStart: string;
  periodEnd: string;
  weeks: WeekData[];
}

export interface WeekData {
  weekStart: string;
  weekEnd: string;
  workoutCount: number;
  totalVolume: number;
}

// Marketplace types
export interface Product {
  id: string;
  name: string;
  category: string;
  description: string;
  price: number;
  imageUrl: string;
  available: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface ProductsResponse {
  content: Product[];
  currentPage: number;
  totalPages: number;
  totalElements: number;
  pageSize: number;
}
