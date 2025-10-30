'use client';

import { useEffect } from 'react';
import { useRouter } from 'next/navigation';
import Link from 'next/link';
import { useAuth } from '@/lib/auth-context';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Dumbbell, TrendingUp, Target } from 'lucide-react';

export default function Home() {
  const router = useRouter();
  const { isAuthenticated, isLoading } = useAuth();

  useEffect(() => {
    if (!isLoading && isAuthenticated) {
      router.push('/dashboard');
    }
  }, [isAuthenticated, isLoading, router]);

  if (isLoading) {
    return (
      <div className="min-h-screen flex items-center justify-center">
        <p>Loading...</p>
      </div>
    );
  }

  if (isAuthenticated) {
    return null;
  }

  return (
    <div className="min-h-screen bg-gradient-to-b from-[hsl(var(--background))] to-[hsl(var(--muted))]">
      {/* Hero Section */}
      <header className="container mx-auto px-4 py-16 text-center">
        <div className="flex justify-center mb-8">
          <div className="w-20 h-20 bg-[hsl(var(--primary))] rounded-full flex items-center justify-center shadow-lg">
            <Dumbbell className="w-10 h-10 text-white" />
          </div>
        </div>
        <h1 className="text-5xl md:text-6xl font-bold mb-6">
          Welcome to <span className="text-[hsl(var(--primary))]">PumpFiction</span>
        </h1>
        <p className="text-xl text-[hsl(var(--muted-foreground))] mb-8 max-w-2xl mx-auto">
          Your all-in-one fitness tracking platform. Log workouts, set goals, and track your progress with ease.
        </p>
        <div className="flex gap-4 justify-center">
          <Link href="/auth/register">
            <Button size="lg" className="text-lg px-8">
              Get Started
            </Button>
          </Link>
          <Link href="/auth/login">
            <Button size="lg" variant="outline" className="text-lg px-8">
              Sign In
            </Button>
          </Link>
        </div>
      </header>

      {/* Features Section */}
      <section className="container mx-auto px-4 py-16">
        <h2 className="text-3xl font-bold text-center mb-12">Everything you need to reach your goals</h2>
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-6">
          <Card>
            <CardHeader>
              <div className="w-12 h-12 bg-[hsl(var(--primary))]/10 rounded-lg flex items-center justify-center mb-4">
                <Dumbbell className="w-6 h-6 text-[hsl(var(--primary))]" />
              </div>
              <CardTitle>Track Workouts</CardTitle>
              <CardDescription>
                Log your exercises, sets, reps, and weight. Build a complete history of your training.
              </CardDescription>
            </CardHeader>
          </Card>

          <Card>
            <CardHeader>
              <div className="w-12 h-12 bg-[hsl(var(--accent))]/10 rounded-lg flex items-center justify-center mb-4">
                <Target className="w-6 h-6 text-[hsl(var(--accent))]" />
              </div>
              <CardTitle>Set Goals</CardTitle>
              <CardDescription>
                Define your fitness targets and track your progress towards achieving them.
              </CardDescription>
            </CardHeader>
          </Card>

          <Card>
            <CardHeader>
              <div className="w-12 h-12 bg-[hsl(var(--success))]/10 rounded-lg flex items-center justify-center mb-4">
                <TrendingUp className="w-6 h-6 text-[hsl(var(--success))]" />
              </div>
              <CardTitle>Visualize Progress</CardTitle>
              <CardDescription>
                See your improvements with beautiful charts and statistics over time.
              </CardDescription>
            </CardHeader>
          </Card>
        </div>
      </section>

      {/* CTA Section */}
      <section className="container mx-auto px-4 py-16">
        <Card className="bg-[hsl(var(--primary))] text-white border-0">
          <CardContent className="py-12 text-center">
            <h2 className="text-3xl font-bold mb-4">Ready to start your fitness journey?</h2>
            <p className="text-lg mb-6 opacity-90">
              Join PumpFiction today and take control of your fitness goals.
            </p>
            <Link href="/auth/register">
              <Button size="lg" variant="secondary" className="text-lg px-8">
                Create Free Account
              </Button>
            </Link>
          </CardContent>
        </Card>
      </section>

      {/* Footer */}
      <footer className="container mx-auto px-4 py-8 text-center text-[hsl(var(--muted-foreground))]">
        <p>&copy; 2025 PumpFiction. Built with Next.js and passion for fitness.</p>
      </footer>
    </div>
  );
}
