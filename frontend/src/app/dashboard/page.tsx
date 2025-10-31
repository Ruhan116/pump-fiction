'use client';

import { useEffect } from 'react';
import { useRouter } from 'next/navigation';
import Link from 'next/link';
import useSWR from 'swr';
import { useAuth } from '@/lib/auth-context';
import { apiFetch, API_ENDPOINTS, TokenStorage } from '@/lib/api-client';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Apple, TrendingUp, Target, Plus, MessageSquare, Dumbbell } from 'lucide-react';
import type { Goals, WorkoutsResponse } from '@/lib/types';
import TopBar from '@/components/TopBar';

const fetcher = <T,>(url: string): Promise<T> => apiFetch<T>(url);

export default function DashboardPage() {
  const router = useRouter();
  const { user, isLoading, isAuthenticated } = useAuth();
  const userId = TokenStorage.getUserId();

  useEffect(() => {
    if (!isLoading && !isAuthenticated) {
      router.push('/auth/login');
    }
  }, [isLoading, isAuthenticated, router]);

  // Fetch user goals
  const { data: goals, error: goalsError } = useSWR<Goals>(
    userId ? `${API_ENDPOINTS.users}/${userId}/goals` : null,
    fetcher
  );

  // Fetch recent workouts
  const { data: workouts, error: workoutsError } = useSWR<WorkoutsResponse>(
    userId ? `${API_ENDPOINTS.workouts}?userId=${userId}&page=0&size=5` : null,
    fetcher
  );

  if (isLoading) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <p>Loading...</p>
      </div>
    );
  }

  if (!isAuthenticated) {
    return null;
  }

  const todayWorkouts = workouts?.content.filter(
    w => w.date === new Date().toISOString().split('T')[0]
  ) || [];

  const totalVolumeToday = todayWorkouts.reduce(
    (sum, w) => sum + (w.sets * w.reps * w.weight),
    0
  );

  return (
    <div className="min-h-screen bg-background">
      {/* Header */}
      <header className="border-b border-border bg-gradient-to-r from-purple-600 to-blue-600 shadow-lg">
        <div className="container mx-auto px-4 py-4 flex items-center justify-between">
          <div className="flex items-center gap-3">
            <div className="w-10 h-10 bg-white/20 rounded-full flex items-center justify-center">
              <Dumbbell className="w-5 h-5 text-white" />
            </div>
            <div>
              <h1 className="text-xl font-bold text-white">PumpFiction</h1>
              <p className="text-sm text-white/80">Welcome, {user?.name}!</p>
            </div>
          </div>
          <nav className="flex gap-2">
            <Link href="/dashboard">
              <Button variant="ghost" size="sm" className="text-white hover:bg-white/20">Dashboard</Button>
            </Link>
            <Link href="/workouts">
              <Button variant="ghost" size="sm" className="text-white hover:bg-white/20">Workouts</Button>
            </Link>
            <Link href="/marketplace">
              <Button variant="ghost" size="sm" className="text-white hover:bg-white/20">Marketplace</Button>
            </Link>
            <Link href="/progress">
              <Button variant="ghost" size="sm" className="text-white hover:bg-white/20">Progress</Button>
            </Link>
            <Link href="/profile">
              <Button variant="ghost" size="sm" className="text-white hover:bg-white/20">Profile</Button>
            </Link>
          </nav>
        </div>
      </header>

      {/* Main Content */}
      <main className="container mx-auto px-4 py-8">
        <div className="mb-6">
          <h2 className="text-3xl font-bold mb-2">Dashboard</h2>
          <p className="text-[hsl(var(--muted-foreground))]">
            {new Date().toLocaleDateString('en-US', { weekday: 'long', year: 'numeric', month: 'long', day: 'numeric' })}
          </p>
        </div>

        {/* Summary Cards */}
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6 mb-8">
          {/* Today's Workouts */}
          <Card>
            <CardHeader>
              <div className="flex items-center justify-between">
                <CardTitle className="text-lg">Today&apos;s Workouts</CardTitle>
                <Dumbbell className="w-5 h-5 text-[hsl(var(--primary))]" />
              </div>
            </CardHeader>
            <CardContent>
              <div className="space-y-2">
                <div className="text-3xl font-bold">{todayWorkouts.length}</div>
                <p className="text-sm text-[hsl(var(--muted-foreground))]">
                  {totalVolumeToday > 0 ? `${totalVolumeToday.toFixed(0)} kg total volume` : 'No workouts yet'}
                </p>
                <Link href="/workouts/new">
                  <Button variant="outline" size="sm" className="w-full mt-2">
                    <Plus className="w-4 h-4 mr-2" />
                    Log Workout
                  </Button>
                </Link>
              </div>
            </CardContent>
          </Card>

          {/* Goals Summary */}
          <Card>
            <CardHeader>
              <div className="flex items-center justify-between">
                <CardTitle className="text-lg">Your Goals</CardTitle>
                <Target className="w-5 h-5 text-[hsl(var(--accent))]" />
              </div>
            </CardHeader>
            <CardContent>
              {goalsError ? (
                <div className="space-y-2">
                  <p className="text-sm text-[hsl(var(--muted-foreground))]">No goals set yet</p>
                  <Link href="/profile/goals">
                    <Button variant="outline" size="sm" className="w-full">
                      Set Goals
                    </Button>
                  </Link>
                </div>
              ) : goals ? (
                <div className="space-y-3">
                  <div className="flex justify-between items-center">
                    <span className="text-sm text-[hsl(var(--muted-foreground))]">Target Weight</span>
                    <span className="font-semibold">{goals.targetWeight} kg</span>
                  </div>
                  <div className="flex justify-between items-center">
                    <span className="text-sm text-[hsl(var(--muted-foreground))]">Target Calories</span>
                    <span className="font-semibold">{goals.targetCalories}</span>
                  </div>
                  <Link href="/profile/goals">
                    <Button variant="ghost" size="sm" className="w-full mt-2">
                      Update Goals
                    </Button>
                  </Link>
                </div>
              ) : (
                <p className="text-sm text-[hsl(var(--muted-foreground))]">Loading...</p>
              )}
            </CardContent>
          </Card>

          {/* Quick Actions */}
          <Card>
            <CardHeader>
              <CardTitle className="text-lg">Quick Actions</CardTitle>
            </CardHeader>
            <CardContent className="space-y-2">
              <Link href="/workouts/new">
                <Button variant="outline" className="w-full justify-start">
                  <Dumbbell className="w-4 h-4 mr-2" />
                  Log Workout
                </Button>
              </Link>
              <Link href="/progress">
                <Button variant="outline" className="w-full justify-start">
                  <TrendingUp className="w-4 h-4 mr-2" />
                  View Progress
                </Button>
              </Link>
            </CardContent>
          </Card>
        </div>

        {/* Recent Workouts */}
        <Card>
          <CardHeader>
            <div className="flex items-center justify-between">
              <div>
                <CardTitle>Recent Workouts</CardTitle>
                <CardDescription>Your last 5 logged exercises</CardDescription>
              </div>
              <Link href="/workouts">
                <Button variant="ghost" size="sm">View All</Button>
              </Link>
            </div>
          </CardHeader>
          <CardContent>
            {workoutsError ? (
              <p className="text-sm text-[hsl(var(--muted-foreground))]">Failed to load workouts</p>
            ) : !workouts ? (
              <p className="text-sm text-[hsl(var(--muted-foreground))]">Loading workouts...</p>
            ) : workouts.content.length === 0 ? (
              <div className="text-center py-8">
                <Dumbbell className="w-12 h-12 mx-auto text-[hsl(var(--muted-foreground))] mb-4" />
                <p className="text-[hsl(var(--muted-foreground))] mb-4">No workouts logged yet</p>
                <Link href="/workouts/new">
                  <Button>
                    <Plus className="w-4 h-4 mr-2" />
                    Log Your First Workout
                  </Button>
                </Link>
              </div>
            ) : (
              <div className="space-y-4">
                {workouts.content.map((workout) => (
                  <div
                    key={workout.id}
                    className="flex items-center justify-between p-4 border border-[hsl(var(--border))] rounded-lg hover:bg-[hsl(var(--muted))] transition-colors"
                  >
                    <div>
                      <h4 className="font-semibold">{workout.exercise}</h4>
                      <p className="text-sm text-[hsl(var(--muted-foreground))]">
                        {workout.sets} × {workout.reps} @ {workout.weight} kg
                      </p>
                      <p className="text-xs text-[hsl(var(--muted-foreground))] mt-1">
                        {new Date(workout.date).toLocaleDateString()}
                      </p>
                    </div>
                    <div className="text-right">
                      <p className="text-sm font-medium text-[hsl(var(--primary))]">
                        {(workout.sets * workout.reps * workout.weight).toFixed(0)} kg
                      </p>
                      <p className="text-xs text-[hsl(var(--muted-foreground))]">total volume</p>
                    </div>
                  </div>
                ))}
              </div>
            )}
          </CardContent>
        </Card>
      </main>

      {/* Floating Action Button - AI Chatbot */}
      <Link href="/chatbot">
        <button
          className="fixed bottom-8 right-8 w-16 h-16 bg-gradient-to-r from-purple-600 to-blue-600 text-white rounded-full shadow-lg hover:shadow-xl hover:scale-110 transition-all duration-200 flex items-center justify-center z-50"
          aria-label="Open AI Chat"
        >
          <MessageSquare className="w-7 h-7" />
        </button>
      </Link>
    </div>
  );
}
