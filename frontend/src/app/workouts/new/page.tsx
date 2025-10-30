'use client';

import { useEffect, useState } from 'react';
import { useRouter } from 'next/navigation';
import Link from 'next/link';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import * as z from 'zod';
import { useAuth } from '@/lib/auth-context';
import { apiFetch, API_ENDPOINTS } from '@/lib/api-client';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Dumbbell, ArrowLeft, Check } from 'lucide-react';

const workoutSchema = z.object({
  date: z.string().min(1, 'Date is required'),
  exercise: z.string().min(1, 'Exercise name is required').max(100),
  sets: z.number().min(1, 'At least 1 set required').max(100),
  reps: z.number().min(1, 'At least 1 rep required').max(1000),
  weight: z.number().min(0, 'Weight must be positive').max(1000),
  notes: z.string().optional(),
});

type WorkoutFormData = z.infer<typeof workoutSchema>;

export default function NewWorkoutPage() {
  const router = useRouter();
  const { isLoading, isAuthenticated } = useAuth();
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState(false);
  const [isSubmitting, setIsSubmitting] = useState(false);

  useEffect(() => {
    if (!isLoading && !isAuthenticated) {
      router.push('/auth/login');
    }
  }, [isLoading, isAuthenticated, router]);

  const {
    register,
    handleSubmit,
    formState: { errors },
    reset,
  } = useForm<WorkoutFormData>({
    resolver: zodResolver(workoutSchema),
    defaultValues: {
      date: new Date().toISOString().split('T')[0],
      exercise: '',
      sets: 3,
      reps: 10,
      weight: 0,
      notes: '',
    },
  });

  const onSubmit = async (data: WorkoutFormData) => {
    setIsSubmitting(true);
    setError(null);
    setSuccess(false);

    try {
      await apiFetch(`${API_ENDPOINTS.workouts}`, {
        method: 'POST',
        body: JSON.stringify(data),
      });

      setSuccess(true);
      reset();

      setTimeout(() => {
        router.push('/workouts');
      }, 1500);
    } catch (err: any) {
      setError(err.data?.message || 'Failed to log workout');
    } finally {
      setIsSubmitting(false);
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
      <main className="container mx-auto px-4 py-8 max-w-2xl">
        <div className="mb-6">
          <Link href="/workouts">
            <Button variant="ghost" size="sm" className="mb-4">
              <ArrowLeft className="w-4 h-4 mr-2" />
              Back to Workouts
            </Button>
          </Link>
          <h2 className="text-3xl font-bold mb-2">Log Workout</h2>
          <p className="text-[hsl(var(--muted-foreground))]">
            Record your workout session
          </p>
        </div>

        <Card>
          <CardHeader>
            <CardTitle>Workout Details</CardTitle>
            <CardDescription>
              Enter the details of your exercise
            </CardDescription>
          </CardHeader>
          <form onSubmit={handleSubmit(onSubmit)}>
            <CardContent className="space-y-6">
              {error && (
                <div className="p-3 text-sm bg-[hsl(var(--error))]/10 border border-[hsl(var(--error))] text-[hsl(var(--error))] rounded-md">
                  {error}
                </div>
              )}

              {success && (
                <div className="p-3 text-sm bg-[hsl(var(--success))]/10 border border-[hsl(var(--success))] text-[hsl(var(--success))] rounded-md flex items-center gap-2">
                  <Check className="w-4 h-4" />
                  Workout logged successfully! Redirecting...
                </div>
              )}

              <div className="space-y-4">
                <div className="space-y-2">
                  <Label htmlFor="exercise">Exercise Name</Label>
                  <Input
                    id="exercise"
                    placeholder="e.g., Bench Press, Squats, Deadlift"
                    {...register('exercise')}
                    disabled={isSubmitting}
                  />
                  {errors.exercise && (
                    <p className="text-sm text-[hsl(var(--error))]">{errors.exercise.message}</p>
                  )}
                </div>

                <div className="space-y-2">
                  <Label htmlFor="date">Date</Label>
                  <Input
                    id="date"
                    type="date"
                    {...register('date')}
                    disabled={isSubmitting}
                  />
                  {errors.date && (
                    <p className="text-sm text-[hsl(var(--error))]">{errors.date.message}</p>
                  )}
                </div>

                <div className="grid grid-cols-3 gap-4">
                  <div className="space-y-2">
                    <Label htmlFor="sets">Sets</Label>
                    <Input
                      id="sets"
                      type="number"
                      {...register('sets', { valueAsNumber: true })}
                      disabled={isSubmitting}
                    />
                    {errors.sets && (
                      <p className="text-sm text-[hsl(var(--error))]">{errors.sets.message}</p>
                    )}
                  </div>

                  <div className="space-y-2">
                    <Label htmlFor="reps">Reps</Label>
                    <Input
                      id="reps"
                      type="number"
                      {...register('reps', { valueAsNumber: true })}
                      disabled={isSubmitting}
                    />
                    {errors.reps && (
                      <p className="text-sm text-[hsl(var(--error))]">{errors.reps.message}</p>
                    )}
                  </div>

                  <div className="space-y-2">
                    <Label htmlFor="weight">Weight (kg)</Label>
                    <Input
                      id="weight"
                      type="number"
                      step="0.5"
                      {...register('weight', { valueAsNumber: true })}
                      disabled={isSubmitting}
                    />
                    {errors.weight && (
                      <p className="text-sm text-[hsl(var(--error))]">{errors.weight.message}</p>
                    )}
                  </div>
                </div>

                <div className="space-y-2">
                  <Label htmlFor="notes">Notes (optional)</Label>
                  <textarea
                    id="notes"
                    placeholder="Add any additional notes about this workout..."
                    className="flex min-h-[80px] w-full rounded-md border border-[hsl(var(--input))] bg-white px-3 py-2 text-sm ring-offset-white placeholder:text-[hsl(var(--muted-foreground))] focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-[hsl(var(--ring))] focus-visible:ring-offset-2 disabled:cursor-not-allowed disabled:opacity-50"
                    {...register('notes')}
                    disabled={isSubmitting}
                  />
                  {errors.notes && (
                    <p className="text-sm text-[hsl(var(--error))]">{errors.notes.message}</p>
                  )}
                </div>
              </div>

              <div className="flex gap-3 pt-4">
                <Link href="/workouts" className="flex-1">
                  <Button type="button" variant="outline" className="w-full" disabled={isSubmitting}>
                    Cancel
                  </Button>
                </Link>
                <Button type="submit" className="flex-1" disabled={isSubmitting}>
                  {isSubmitting ? 'Logging...' : 'Log Workout'}
                </Button>
              </div>
            </CardContent>
          </form>
        </Card>
      </main>
    </div>
  );
}
