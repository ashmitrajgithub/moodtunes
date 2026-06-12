import type { Metadata } from "next";
import "./globals.css";

export const metadata: Metadata = {
  title: "MoodTunes — Journal to Playlist",
  description:
    "Write a journal entry and get a Spotify playlist matched to your mood.",
};

export default function RootLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  return (
    <html lang="en">
      <body>{children}</body>
    </html>
  );
}
