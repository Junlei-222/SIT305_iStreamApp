
---

## Subtask 2: iStream App – README.md

```markdown
# iStream – Personal Video Playlist App

An Android app that allows users to sign up, log in, and create personal playlists of YouTube videos. Videos are played inside a WebView using the YouTube embedded player.

## Features

- **User Authentication** (Sign Up / Login) with Room database
- **YouTube video playback** via WebView (embed iframe)
- **Add to Playlist** – save any valid YouTube URL to the logged-in user's playlist
- **My Playlist** – view all saved videos, click to play, delete unwanted entries
- **Logout** – returns to login screen
- Each user's playlist is stored separately in the database

## Tech Stack

- Language: **Java**
- Minimum SDK: API 24 (Android 7.0)
- Database: Room (SQLite) for user credentials and playlists
- WebView: YouTube embedded player with `youtube-nocookie.com` domain for better compatibility
- UI: Material Design, RecyclerView

## How to Run

1. Clone the repository:
   ```bash
   git clone https://github.com/your-username/SIT305_iStreamApp.git
