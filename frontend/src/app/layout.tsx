// src/app/layout.tsx
import type { Metadata } from "next";
import { Inter } from "next/font/google";
import { QueryProvider } from "@/shared/providers/QueryProvider"; 
import "./globals.css";
import { Toaster } from "sonner";

const inter = Inter({ subsets: ["latin"] });

export const metadata: Metadata = {
  title: "CAD Ribeirão — Sistema de Assistência Social",
  description:
    "Sistema de cadastro e gestão de famílias em vulnerabilidade social do município de Ribeirão.",
  icons: {
    icon: "/favicon.ico",
  },
};

export default function RootLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  return (
    <html lang="pt-BR">
      <body className={inter.className}>
        <QueryProvider>
          {children}
        </QueryProvider>
         <Toaster richColors position="top-right" />
      </body>
    </html>
  );
}
