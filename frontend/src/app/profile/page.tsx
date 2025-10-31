'use client';

import { useEffect } from 'react';
import { useRouter } from 'next/navigation';
import Link from 'next/link';
import useSWR from 'swr';
import { useAuth } from '@/lib/auth-context';
import { apiFetch, API_ENDPOINTS, TokenStorage } from '@/lib/api-client';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Dumbbell, User, Target, LogOut } from 'lucide-react';
import type { UserProfile, Goals } from '@/lib/types';

const fetcher = <T,>(url: string): Promise<T> => apiFetch<T>(url);

export default function ProfilePage() {
  const router = useRouter();
  const { user, isLoading, isAuthenticated, logout } = useAuth();
  const userId = TokenStorage.getUserId();

  useEffect(() => {
    if (!isLoading && !isAuthenticated) {
      router.push('/auth/login');
    }
  }, [isLoading, isAuthenticated, router]);

  const { data: profile, error: profileError } = useSWR<UserProfile>(
    userId ? `${API_ENDPOINTS.users}/${userId}` : null,
    fetcher
  );

  const { data: goals, error: goalsError } = useSWR<Goals>(
    userId ? `${API_ENDPOINTS.users}/${userId}/goals` : null,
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

  const handleLogout = () => {
    logout();
    router.push('/auth/login');
  };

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
      <main className="container mx-auto px-4 py-8 max-w-4xl">
        <div className="mb-6">
          <h2 className="text-3xl font-bold mb-2">Profile</h2>
          <p className="text-[hsl(var(--muted-foreground))]">Manage your profile and fitness goals</p>
        </div>

        <div className="space-y-6">
          {/* User Info Card */}
          <Card>
            <CardHeader>
              <div className="flex items-center justify-between">
                <div className="flex items-center gap-3">
                  <div className="w-16 h-16 bg-[hsl(var(--primary))] rounded-full flex items-center justify-center">
                    <User className="w-8 h-8 text-white" />
                  </div>
                  <div>
                    <CardTitle>{user?.name || 'User'}</CardTitle>
                    <CardDescription>{user?.email}</CardDescription>
                  </div>
                </div>
              </div>
            </CardHeader>
            <CardContent>
              {profileError ? (
                <p className="text-sm text-[hsl(var(--error))]">Profile not found. Please contact support.</p>
              ) : !profile ? (
                <p className="text-sm text-[hsl(var(--muted-foreground))]">Loading profile...</p>
              ) : (
                <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
                  <div>
                    <p className="text-sm text-[hsl(var(--muted-foreground))]">Age</p>
                    <p className="font-semibold">{profile.age} years</p>
                  </div>
                  <div>
                    <p className="text-sm text-[hsl(var(--muted-foreground))]">Gender</p>
                    <p className="font-semibold">{profile.gender}</p>
                  </div>
                  <div>
                    <p className="text-sm text-[hsl(var(--muted-foreground))]">Height</p>
                    <p className="font-semibold">{profile.height} cm</p>
                  </div>
                  <div>
                    <p className="text-sm text-[hsl(var(--muted-foreground))]">Weight</p>
                    <p className="font-semibold">{profile.weight} kg</p>
                  </div>
                </div>
              )}
            </CardContent>
          </Card>

          {/* Goals Card */}
          <Card>
            <CardHeader>
              <div className="flex items-center justify-between">
                <div className="flex items-center gap-2">
                  <Target className="w-5 h-5 text-[hsl(var(--accent))]" />
                  <CardTitle>Fitness Goals</CardTitle>
                </div>
                <Link href="/profile/goals">
                  <Button variant="outline" size="sm">
                    {goalsError ? 'Set Goals' : 'Update Goals'}
                  </Button>
                </Link>
              </div>
            </CardHeader>
            <CardContent>
              {goalsError ? (
                <div className="text-center py-8">
                  <Target className="w-12 h-12 mx-auto text-[hsl(var(--muted-foreground))] mb-4" />
                  <p className="text-[hsl(var(--muted-foreground))] mb-4">No goals set yet</p>
                  <Link href="/profile/goals">
                    <Button>Set Your Goals</Button>
                  </Link>
                </div>
              ) : !goals ? (
                <p className="text-sm text-[hsl(var(--muted-foreground))]">Loading goals...</p>
              ) : (
                <div className="space-y-4">
                  <div className="grid grid-cols-2 md:grid-cols-3 gap-4">
                    <div>
                      <p className="text-sm text-[hsl(var(--muted-foreground))]">Target Weight</p>
                      <p className="text-xl font-semibold">{goals.targetWeight} kg</p>
                    </div>
                    <div>
                      <p className="text-sm text-[hsl(var(--muted-foreground))]">Target Calories</p>
                      <p className="text-xl font-semibold">{goals.targetCalories}</p>
                    </div>
                  </div>
                  <div>
                    <p className="text-sm text-[hsl(var(--muted-foreground))] mb-2">Macro Targets</p>
                    <div className="grid grid-cols-3 gap-4">
                      <div className="p-3 bg-blue-50 rounded-lg">
                        <p className="text-xs text-blue-600">Protein</p>
                        <p className="text-lg font-semibold text-blue-700">{goals.targetProtein}g</p>
                      </div>
                      <div className="p-3 bg-green-50 rounded-lg">
                        <p className="text-xs text-green-600">Carbs</p>
                        <p className="text-lg font-semibold text-green-700">{goals.targetCarbs}g</p>
                      </div>
                      <div className="p-3 bg-orange-50 rounded-lg">
                        <p className="text-xs text-orange-600">Fat</p>
                        <p className="text-lg font-semibold text-orange-700">{goals.targetFat}g</p>
                      </div>
                    </div>
                  </div>
                </div>
              )}
            </CardContent>
          </Card>

          {/* Account Actions */}
          <Card>
            <CardHeader>
              <CardTitle>Account Actions</CardTitle>
            </CardHeader>
            <CardContent className="space-y-2">
              <Button
                variant="destructive"
                className="w-full justify-start"
                onClick={handleLogout}
              >
                <LogOut className="w-4 h-4 mr-2" />
                Sign Out
              </Button>
            </CardContent>
          </Card>
        </div>
      </main>
    </div>
  );
}
