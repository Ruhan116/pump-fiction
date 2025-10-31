'use client';

import { useEffect, useState } from 'react';
import { useRouter } from 'next/navigation';
import Link from 'next/link';
import useSWR from 'swr';
import { useAuth } from '@/lib/auth-context';
import { apiFetch, API_ENDPOINTS } from '@/lib/api-client';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Dumbbell, Plus, ChevronLeft, ChevronRight, Trash2 } from 'lucide-react';
import type { WorkoutsResponse } from '@/lib/types';

const fetcher = <T,>(url: string): Promise<T> => apiFetch<T>(url);

export default function WorkoutsPage() {
  const router = useRouter();
  const { isLoading, isAuthenticated } = useAuth();
  const [currentPage, setCurrentPage] = useState(0);
  const pageSize = 20;

  useEffect(() => {
    if (!isLoading && !isAuthenticated) {
      router.push('/auth/login');
    }
  }, [isLoading, isAuthenticated, router]);

  const { data: workouts, error, mutate } = useSWR<WorkoutsResponse>(
    `${API_ENDPOINTS.workouts}?page=${currentPage}&size=${pageSize}`,
    fetcher
  );

  const handleDelete = async (workoutId: string) => {
    if (!confirm('Are you sure you want to delete this workout?')) return;

    try {
      await apiFetch(`${API_ENDPOINTS.workouts}/${workoutId}`, {
        method: 'DELETE',
      });
      mutate();
    } catch (err) {
      alert('Failed to delete workout');
    }
  };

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

  // Group workouts by date
  const workoutsByDate = workouts?.content.reduce((acc, workout) => {
    const date = workout.date;
    if (!acc[date]) {
      acc[date] = [];
    }
    acc[date].push(workout);
    return acc;
  }, {} as Record<string, typeof workouts.content>) || {};

  const sortedDates = Object.keys(workoutsByDate).sort((a, b) =>
    new Date(b).getTime() - new Date(a).getTime()
  );

  return (
    <div className="min-h-screen bg-[hsl(var(--background))]">
      {/* Header */}
      <header className="border-b border-[hsl(var(--border))] bg-gradient-to-r from-purple-600 to-blue-600 shadow-lg">
        <div className="container mx-auto px-4 py-4 flex items-center justify-between">
          <div className="flex items-center gap-3">
            <div className="w-10 h-10 bg-white/20 rounded-full flex items-center justify-center">
              <Dumbbell className="w-5 h-5 text-white" />
            </div>
            <h1 className="text-xl font-bold text-white">PumpFiction</h1>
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
        <div className="mb-6 flex items-center justify-between">
          <div>
            <h2 className="text-3xl font-bold mb-2">Workout History</h2>
            <p className="text-[hsl(var(--muted-foreground))]">
              Track all your logged exercises
            </p>
          </div>
          <Link href="/workouts/new">
            <Button>
              <Plus className="w-4 h-4 mr-2" />
              Log Workout
            </Button>
          </Link>
        </div>

        {error ? (
          <Card>
            <CardContent className="py-8 text-center">
              <p className="text-[hsl(var(--error))]">Failed to load workouts</p>
            </CardContent>
          </Card>
        ) : !workouts ? (
          <Card>
            <CardContent className="py-8 text-center">
              <p className="text-[hsl(var(--muted-foreground))]">Loading workouts...</p>
            </CardContent>
          </Card>
        ) : workouts.content.length === 0 ? (
          <Card>
            <CardContent className="py-12 text-center">
              <Dumbbell className="w-16 h-16 mx-auto text-[hsl(var(--muted-foreground))] mb-4" />
              <h3 className="text-xl font-semibold mb-2">No Workouts Yet</h3>
              <p className="text-[hsl(var(--muted-foreground))] mb-4">
                Start tracking your fitness journey
              </p>
              <Link href="/workouts/new">
                <Button>
                  <Plus className="w-4 h-4 mr-2" />
                  Log Your First Workout
                </Button>
              </Link>
            </CardContent>
          </Card>
        ) : (
          <>
            <div className="space-y-6">
              {sortedDates.map((date) => {
                const dateWorkouts = workoutsByDate[date];
                const totalVolume = dateWorkouts.reduce(
                  (sum, w) => sum + (w.sets * w.reps * w.weight),
                  0
                );

                return (
                  <Card key={date}>
                    <CardHeader>
                      <div className="flex items-center justify-between">
                        <div>
                          <CardTitle>
                            {new Date(date).toLocaleDateString('en-US', {
                              weekday: 'long',
                              month: 'long',
                              day: 'numeric',
                              year: 'numeric',
                            })}
                          </CardTitle>
                          <CardDescription>
                            {dateWorkouts.length} exercise{dateWorkouts.length !== 1 ? 's' : ''} • {totalVolume.toFixed(0)} kg total volume
                          </CardDescription>
                        </div>
                      </div>
                    </CardHeader>
                    <CardContent>
                      <div className="space-y-3">
                        {dateWorkouts.map((workout) => (
                          <div
                            key={workout.id}
                            className="flex items-center justify-between p-4 border border-[hsl(var(--border))] rounded-lg hover:bg-[hsl(var(--muted))] transition-colors"
                          >
                            <div className="flex-1">
                              <h4 className="font-semibold text-lg">{workout.exercise}</h4>
                              <div className="flex items-center gap-4 text-sm text-[hsl(var(--muted-foreground))] mt-1">
                                <span>{workout.sets} sets</span>
                                <span>•</span>
                                <span>{workout.reps} reps</span>
                                <span>•</span>
                                <span>{workout.weight} kg</span>
                              </div>
                              {workout.notes && (
                                <p className="text-sm text-[hsl(var(--muted-foreground))] mt-2">
                                  {workout.notes}
                                </p>
                              )}
                            </div>
                            <div className="flex items-center gap-4">
                              <div className="text-right">
                                <p className="text-lg font-bold text-[hsl(var(--primary))]">
                                  {(workout.sets * workout.reps * workout.weight).toFixed(0)} kg
                                </p>
                                <p className="text-xs text-[hsl(var(--muted-foreground))]">volume</p>
                              </div>
                              <Button
                                variant="ghost"
                                size="icon"
                                onClick={() => handleDelete(workout.id)}
                                className="text-[hsl(var(--error))] hover:text-[hsl(var(--error))] hover:bg-[hsl(var(--error))]/10"
                              >
                                <Trash2 className="w-4 h-4" />
                              </Button>
                            </div>
                          </div>
                        ))}
                      </div>
                    </CardContent>
                  </Card>
                );
              })}
            </div>

            {/* Pagination */}
            {workouts.totalPages > 1 && (
              <div className="mt-6 flex items-center justify-center gap-2">
                <Button
                  variant="outline"
                  size="sm"
                  onClick={() => setCurrentPage((p) => Math.max(0, p - 1))}
                  disabled={currentPage === 0}
                >
                  <ChevronLeft className="w-4 h-4" />
                  Previous
                </Button>
                <span className="text-sm text-[hsl(var(--muted-foreground))] px-4">
                  Page {currentPage + 1} of {workouts.totalPages}
                </span>
                <Button
                  variant="outline"
                  size="sm"
                  onClick={() => setCurrentPage((p) => Math.min(workouts.totalPages - 1, p + 1))}
                  disabled={currentPage >= workouts.totalPages - 1}
                >
                  Next
                  <ChevronRight className="w-4 h-4" />
                </Button>
              </div>
            )}
          </>
        )}
      </main>
    </div>
  );
}
