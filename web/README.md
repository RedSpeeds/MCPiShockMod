# PiShock Authentication Web App

A single-page web application that implements PiShock authentication and forwards credentials to a local server.

## Features

- 🔐 PiShock OAuth authentication using the official login flow
- ⚡ Beautiful, modern UI with PiShock branding
- 🔄 Automatic credential forwarding to localhost:7638
- 📱 Responsive design that works on all devices
- 🚀 Ready for GitHub Pages deployment

## How It Works

1. **Authentication Flow**: Uses the official PiShock login window (`https://login.pishock.com?proto=web`)
2. **Credential Reception**: Receives UserID and Token via postMessage API
3. **Local Forwarding**: Sends credentials to `http://localhost:7638/auth` via POST request
4. **Status Feedback**: Provides real-time status updates to the user

## Local Development

1. Open `index.html` in a web browser
2. Click "Login with PiShock"
3. Complete authentication in the popup window
4. Credentials will be automatically forwarded to `localhost:7638`

## GitHub Pages Deployment

### Option 1: Manual Deployment

1. Create a new repository on GitHub
2. Upload the `index.html` file to the repository
3. Go to Settings → Pages
4. Select "Deploy from a branch"
5. Choose "main" branch and "/ (root)" folder
6. Click "Save"

### Option 2: Using GitHub Actions (Recommended)

1. Create a new repository on GitHub
2. Create a `.github/workflows/deploy.yml` file with the following content:

```yaml
name: Deploy to GitHub Pages

on:
  push:
    branches: [ main ]

jobs:
  deploy:
    runs-on: ubuntu-latest
    steps:
    - uses: actions/checkout@v3
    
    - name: Deploy to GitHub Pages
      uses: peaceiris/actions-gh-pages@v3
      with:
        github_token: ${{ secrets.GITHUB_TOKEN }}
        publish_dir: ./web
```

3. Push your code to the main branch
4. Go to Settings → Pages
5. Select "Deploy from a branch"
6. Choose "gh-pages" branch and "/ (root)" folder

## Expected Local Server Response

The web app expects your local server at `localhost:7638` to:

1. Accept POST requests at `/auth`
2. Handle JSON payload with the following structure:
```json
{
  "userId": "123",
  "token": "your-auth-token",
  "timestamp": "2024-01-01T12:00:00.000Z"
}
```

## Security Notes

- The web app only communicates with `https://login.pishock.com` and `http://localhost:7638`
- Credentials are only sent to your local server
- No credentials are stored or logged in the web app
- Uses secure postMessage API for cross-origin communication

## Troubleshooting

### Popup Blocked
- Allow popups for the website
- Try clicking the login button again

### Local Server Not Responding
- Ensure your server is running on `localhost:7638`
- Check that the `/auth` endpoint accepts POST requests
- Verify CORS settings if needed

### Authentication Fails
- Check your PiShock credentials
- Ensure you're using the correct PiShock account
- Try refreshing the page and logging in again

## API Reference

The web app implements the PiShock authentication scheme as described in the [official documentation](https://docs.pishock.com/pishock/api-documentation/pishock-api-documentation.html).

### Authentication Endpoints

- **Login URL**: `https://login.pishock.com?proto=web`
- **Local Forwarding**: `http://localhost:7638/auth`

### Message Format

The web app sends the following JSON to your local server:

```json
{
  "userId": "string",
  "token": "string", 
  "timestamp": "ISO 8601 timestamp"
}
```

## License

This project is part of the PiShockMod repository and follows the same license terms.
