'use client';

import React from 'react';
import { Hero } from '@/components/Hero';
import { LogosBar } from '@/components/LogosBar';
import { ValueProposition } from '@/components/ValueProposition';
import { HomeCta } from '@/components/HomeCta';

export default function HomePage() {
  return (
    <main className="w-full">
      {/* 1. Hero with interactive 3-spaces simulator */}
      <Hero />

      {/* 2. Seamless continuity ribbon */}
      <LogosBar />

      {/* 3. Three interconnected spaces overview */}
      <ValueProposition />

      {/* 4. Action & Demo Lead */}
      <HomeCta />
    </main>
  );
}
