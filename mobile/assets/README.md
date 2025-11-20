# Assets Directory

This directory contains app assets like icons and splash screens.

## Required Assets

You need to create the following assets:

### App Icon
- **icon.png** - 1024x1024px PNG
  - Main app icon
  - Should be a square image with no transparency
  - Will be automatically resized for different platforms

### Splash Screen
- **splash.png** - 1284x2778px PNG
  - Displayed while app is loading
  - Should have a solid background color matching app.json
  - Logo/branding should be centered

### Adaptive Icon (Android)
- **adaptive-icon.png** - 1024x1024px PNG
  - Android adaptive icon foreground
  - Should have transparent background
  - Safe zone: 432x432px centered

### Favicon (Web)
- **favicon.png** - 48x48px PNG
  - Used for web version

## Quick Setup

For development, you can use placeholder images:

1. Create a simple 1024x1024 blue square with "K" text for icon.png
2. Create a 1284x2778 white background with "Konnect" text for splash.png
3. Copy icon.png to adaptive-icon.png and favicon.png

## Design Guidelines

### Colors
- Primary: #007AFF (iOS Blue)
- Background: #FFFFFF (White)

### Logo
- Should include "Konnect" branding
- Use handshake emoji 🤝 or professional icon
- Keep it simple and recognizable

## Tools

You can use these tools to create assets:
- [Figma](https://figma.com) - Design tool
- [Canva](https://canva.com) - Easy design tool
- [App Icon Generator](https://appicon.co/) - Generate all sizes
- [Expo Asset Generator](https://docs.expo.dev/guides/app-icons/) - Official guide

## Auto-generation

Expo will automatically generate all required sizes from these base images.

