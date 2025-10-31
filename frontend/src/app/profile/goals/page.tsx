'use client';

import { useEffect, useState } from 'react';
import { useRouter } from 'next/navigation';
import Link from 'next/link';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import * as z from 'zod';
import useSWR, { mutate } from 'swr';
import { useAuth } from '@/lib/auth-context';
import { apiFetch, API_ENDPOINTS, TokenStorage } from '@/lib/api-client';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Dumbbell, ArrowLeft, Check } from 'lucide-react';
import type { Goals } from '@/lib/types';

const goalsSchema = z.object({
  targetWeight: z.number().min(20, 'Please enter a valid weight').max(500),
  targetCalories: z.number().min(500, 'Minimum 500 calories').max(10000),
  targetProtein: z.number().min(10).max(1000),
  targetCarbs: z.number().min(10).max(2000),
  targetFat: z.number().min(10).max(1000),
});

type GoalsFormData = z.infer<typeof goalsSchema>;

const fetcher = <T,>(url: string): Promise<T> => apiFetch<T>(url);

export default function GoalsPage() {
  const router = useRouter();
  const { isLoading, isAuthenticated } = useAuth();
  const userId = TokenStorage.getUserId();
  const [error, setError] = useState<string | null>(null);
  const [success, setSuccess] = useState(false);
  const [isSubmitting, setIsSubmitting] = useState(false);

  useEffect(() => {
    if (!isLoading && !isAuthenticated) {
      router.push('/auth/login');
    }
  }, [isLoading, isAuthenticated, router]);

  const { data: goals } = useSWR<Goals>(
    userId ? `${API_ENDPOINTS.users}/${userId}/goals` : null,
    fetcher
  );

  const {
    register,
    handleSubmit,
    formState: { errors },
    reset,
  } = useForm<GoalsFormData>({
    resolver: zodResolver(goalsSchema),
    defaultValues: {
      targetWeight: 70,
      targetCalories: 2500,
      targetProtein: 150,
      targetCarbs: 300,
      targetFat: 80,
    },
  });

  // Update form when goals are loaded
  useEffect(() => {
    if (goals) {
      reset({
        targetWeight: goals.targetWeight,
        targetCalories: goals.targetCalories,
        targetProtein: goals.targetProtein,
        targetCarbs: goals.targetCarbs,
        targetFat: goals.targetFat,
      });
    }
  }, [goals, reset]);

  const onSubmit = async (data: GoalsFormData) => {
    if (!userId) return;

    setIsSubmitting(true);
    setError(null);
    setSuccess(false);

    try {
      await apiFetch(`${API_ENDPOINTS.users}/${userId}/goals`, {
        method: 'PUT',
        body: JSON.stringify(data),
      });

      setSuccess(true);
      mutate(`${API_ENDPOINTS.users}/${userId}/goals`);

      setTimeout(() => {
        router.push('/profile');
      }, 1500);
    } catch (err: any) {
      setError(err.data?.message || 'Failed to update goals');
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
          <Link href="/profile">
            <Button variant="ghost" size="sm" className="mb-4">
              <ArrowLeft className="w-4 h-4 mr-2" />
              Back to Profile
            </Button>
          </Link>
          <h2 className="text-3xl font-bold mb-2">Set Your Goals</h2>
          <p className="text-[hsl(var(--muted-foreground))]">
            Define your fitness targets to track your progress
          </p>
        </div>

        <Card>
          <CardHeader>
            <CardTitle>Fitness Goals</CardTitle>
            <CardDescription>
              Set realistic goals based on your fitness journey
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
                  Goals updated successfully! Redirecting...
                </div>
              )}

              <div className="space-y-4">
                <div className="space-y-2">
                  <Label htmlFor="targetWeight">Target Weight (kg)</Label>
                  <Input
                    id="targetWeight"
                    type="number"
                    step="0.1"
                    {...register('targetWeight', { valueAsNumber: true })}
                    disabled={isSubmitting}
                  />
                  {errors.targetWeight && (
                    <p className="text-sm text-[hsl(var(--error))]">{errors.targetWeight.message}</p>
                  )}
                </div>

                <div className="space-y-2">
                  <Label htmlFor="targetCalories">Target Daily Calories</Label>
                  <Input
                    id="targetCalories"
                    type="number"
                    {...register('targetCalories', { valueAsNumber: true })}
                    disabled={isSubmitting}
                  />
                  {errors.targetCalories && (
                    <p className="text-sm text-[hsl(var(--error))]">{errors.targetCalories.message}</p>
                  )}
                </div>

                <div className="border-t pt-4">
                  <h3 className="font-semibold mb-4">Macro Targets (grams per day)</h3>
                  <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                    <div className="space-y-2">
                      <Label htmlFor="targetProtein">Protein</Label>
                      <Input
                        id="targetProtein"
                        type="number"
                        {...register('targetProtein', { valueAsNumber: true })}
                        disabled={isSubmitting}
                      />
                      {errors.targetProtein && (
                        <p className="text-sm text-[hsl(var(--error))]">{errors.targetProtein.message}</p>
                      )}
                    </div>

                    <div className="space-y-2">
                      <Label htmlFor="targetCarbs">Carbs</Label>
                      <Input
                        id="targetCarbs"
                        type="number"
                        {...register('targetCarbs', { valueAsNumber: true })}
                        disabled={isSubmitting}
                      />
                      {errors.targetCarbs && (
                        <p className="text-sm text-[hsl(var(--error))]">{errors.targetCarbs.message}</p>
                      )}
                    </div>

                    <div className="space-y-2">
                      <Label htmlFor="targetFat">Fat</Label>
                      <Input
                        id="targetFat"
                        type="number"
                        {...register('targetFat', { valueAsNumber: true })}
                        disabled={isSubmitting}
                      />
                      {errors.targetFat && (
                        <p className="text-sm text-[hsl(var(--error))]">{errors.targetFat.message}</p>
                      )}
                    </div>
                  </div>
                </div>
              </div>

              <div className="flex gap-3 pt-4">
                <Link href="/profile" className="flex-1">
                  <Button type="button" variant="outline" className="w-full" disabled={isSubmitting}>
                    Cancel
                  </Button>
                </Link>
                <Button type="submit" className="flex-1" disabled={isSubmitting}>
                  {isSubmitting ? 'Saving...' : 'Save Goals'}
                </Button>
              </div>
            </CardContent>
          </form>
        </Card>
      </main>
    </div>
  );
}
