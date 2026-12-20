import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

const proxy = {
  '/intersection': process.env.INTERSECTION_API_TARGET || 'http://127.0.0.1:8080',
};

export default defineConfig({
  plugins: [react()],
  server: { proxy },
  preview: { proxy },
});