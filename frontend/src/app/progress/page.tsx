'use client';

import { useEffect, useState } from 'react';
import { useRouter } from 'next/navigation';
import Link from 'next/link';
import useSWR from 'swr';
import { useAuth } from '@/lib/auth-context';
import { apiFetch, API_ENDPOINTS } from '@/lib/api-client';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Dumbbell, TrendingUp, Calendar } from 'lucide-react';
import { BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer, LineChart, Line } from 'recharts';
import type { WeeklySummary } from '@/lib/types';

const fetcher = <T,>(url: string): Promise<T> => apiFetch<T>(url);

export default function ProgressPage() {
  const router = useRouter();
  const { isLoading, isAuthenticated } = useAuth();
  const [weeks, setWeeks] = useState(8);

  useEffect(() => {
    if (!isLoading && !isAuthenticated) {
      router.push('/auth/login');
    }
  }, [isLoading, isAuthenticated, router]);

  const { data: summary, error } = useSWR<WeeklySummary>(
    `${API_ENDPOINTS.workouts}/summary/weekly?weeks=${weeks}`,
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

  // Prepare chart data
  const chartData = summary?.weeks.map((week) => ({
    week: new Date(week.weekStart).toLocaleDateString('en-US', { month: 'short', day: 'numeric' }),
    workouts: week.workoutCount,
    volume: Math.round(week.totalVolume),
  })).reverse() || [];

  // Calculate statistics
  const totalWorkouts = summary?.weeks.reduce((sum, w) => sum + w.workoutCount, 0) || 0;
  const totalVolume = summary?.weeks.reduce((sum, w) => sum + w.totalVolume, 0) || 0;
  const avgWorkoutsPerWeek = totalWorkouts / (summary?.weeks.length || 1);
  const avgVolumePerWeek = totalVolume / (summary?.weeks.length || 1);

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
            <h2 className="text-3xl font-bold mb-2">Progress</h2>
            <p className="text-[hsl(var(--muted-foreground))]">
              Track your fitness journey over time
            </p>
          </div>
          <div className="flex gap-2">
            <Button
              variant={weeks === 4 ? 'default' : 'outline'}
              size="sm"
              onClick={() => setWeeks(4)}
            >
              4 Weeks
            </Button>
            <Button
              variant={weeks === 8 ? 'default' : 'outline'}
              size="sm"
              onClick={() => setWeeks(8)}
            >
              8 Weeks
            </Button>
            <Button
              variant={weeks === 12 ? 'default' : 'outline'}
              size="sm"
              onClick={() => setWeeks(12)}
            >
              12 Weeks
            </Button>
          </div>
        </div>

        {/* Summary Stats */}
        <div className="grid grid-cols-1 md:grid-cols-4 gap-4 mb-8">
          <Card>
            <CardHeader className="pb-2">
              <CardDescription>Total Workouts</CardDescription>
            </CardHeader>
            <CardContent>
              <p className="text-3xl font-bold">{totalWorkouts}</p>
              <p className="text-xs text-[hsl(var(--muted-foreground))] mt-1">
                Last {weeks} weeks
              </p>
            </CardContent>
          </Card>
          <Card>
            <CardHeader className="pb-2">
              <CardDescription>Total Volume</CardDescription>
            </CardHeader>
            <CardContent>
              <p className="text-3xl font-bold">{Math.round(totalVolume).toLocaleString()}</p>
              <p className="text-xs text-[hsl(var(--muted-foreground))] mt-1">kg lifted</p>
            </CardContent>
          </Card>
          <Card>
            <CardHeader className="pb-2">
              <CardDescription>Avg Workouts/Week</CardDescription>
            </CardHeader>
            <CardContent>
              <p className="text-3xl font-bold">{avgWorkoutsPerWeek.toFixed(1)}</p>
              <p className="text-xs text-[hsl(var(--muted-foreground))] mt-1">sessions</p>
            </CardContent>
          </Card>
          <Card>
            <CardHeader className="pb-2">
              <CardDescription>Avg Volume/Week</CardDescription>
            </CardHeader>
            <CardContent>
              <p className="text-3xl font-bold">{Math.round(avgVolumePerWeek).toLocaleString()}</p>
              <p className="text-xs text-[hsl(var(--muted-foreground))] mt-1">kg per week</p>
            </CardContent>
          </Card>
        </div>

        {error ? (
          <Card>
            <CardContent className="py-8 text-center">
              <p className="text-[hsl(var(--error))]">Failed to load progress data</p>
            </CardContent>
          </Card>
        ) : !summary ? (
          <Card>
            <CardContent className="py-8 text-center">
              <p className="text-[hsl(var(--muted-foreground))]">Loading progress data...</p>
            </CardContent>
          </Card>
        ) : chartData.length === 0 ? (
          <Card>
            <CardContent className="py-12 text-center">
              <TrendingUp className="w-16 h-16 mx-auto text-[hsl(var(--muted-foreground))] mb-4" />
              <h3 className="text-xl font-semibold mb-2">No Data Yet</h3>
              <p className="text-[hsl(var(--muted-foreground))] mb-4">
                Start logging workouts to see your progress
              </p>
              <Link href="/workouts/new">
                <Button>Log Your First Workout</Button>
              </Link>
            </CardContent>
          </Card>
        ) : (
          <div className="space-y-6">
            {/* Workout Count Chart */}
            <Card>
              <CardHeader>
                <CardTitle className="flex items-center gap-2">
                  <Calendar className="w-5 h-5" />
                  Workouts Per Week
                </CardTitle>
                <CardDescription>Number of workout sessions each week</CardDescription>
              </CardHeader>
              <CardContent>
                <ResponsiveContainer width="100%" height={300}>
                  <BarChart data={chartData}>
                    <CartesianGrid strokeDasharray="3 3" stroke="hsl(var(--border))" />
                    <XAxis
                      dataKey="week"
                      stroke="hsl(var(--muted-foreground))"
                      fontSize={12}
                    />
                    <YAxis stroke="hsl(var(--muted-foreground))" fontSize={12} />
                    <Tooltip
                      contentStyle={{
                        backgroundColor: 'hsl(var(--card))',
                        border: '1px solid hsl(var(--border))',
                        borderRadius: '8px',
                      }}
                    />
                    <Bar dataKey="workouts" fill="hsl(var(--primary))" radius={[8, 8, 0, 0]} />
                  </BarChart>
                </ResponsiveContainer>
              </CardContent>
            </Card>

            {/* Volume Chart */}
            <Card>
              <CardHeader>
                <CardTitle className="flex items-center gap-2">
                  <TrendingUp className="w-5 h-5" />
                  Weekly Volume
                </CardTitle>
                <CardDescription>Total weight lifted per week (kg)</CardDescription>
              </CardHeader>
              <CardContent>
                <ResponsiveContainer width="100%" height={300}>
                  <LineChart data={chartData}>
                    <CartesianGrid strokeDasharray="3 3" stroke="hsl(var(--border))" />
                    <XAxis
                      dataKey="week"
                      stroke="hsl(var(--muted-foreground))"
                      fontSize={12}
                    />
                    <YAxis stroke="hsl(var(--muted-foreground))" fontSize={12} />
                    <Tooltip
                      contentStyle={{
                        backgroundColor: 'hsl(var(--card))',
                        border: '1px solid hsl(var(--border))',
                        borderRadius: '8px',
                      }}
                    />
                    <Line
                      type="monotone"
                      dataKey="volume"
                      stroke="hsl(var(--accent))"
                      strokeWidth={2}
                      dot={{ fill: 'hsl(var(--accent))', r: 4 }}
                    />
                  </LineChart>
                </ResponsiveContainer>
              </CardContent>
            </Card>
          </div>
        )}
      </main>
    </div>
  );
}
