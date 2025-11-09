# Google Drive Setup Instructions

## 1. Create a Google Cloud Project

1. Go to [Google Cloud Console](https://console.cloud.google.com/)
2. Create a new project or select an existing one
3. Enable the Google Drive API for your project

## 2. Configure OAuth 2.0 Credentials

1. Go to "APIs & Services" > "Credentials"
2. Click "Create Credentials" > "OAuth 2.0 Client IDs"
3. Choose "Desktop Application" as the application type
4. Download the credentials JSON file

## 3. Set Up Credentials File

1. Rename the downloaded file to `credentials.json`
2. Place it in `src/main/resources/` directory
3. The application will create a `tokens` directory for storing user credentials

## 4. First Run

When you first use Google Drive features, the application will:

- Open a browser window for authentication
- Request permission to access Google Drive
- Store the credentials locally for future use

## Security Notes

- Credentials are stored locally in the `tokens` directory
- The application only accesses files it creates
- You can revoke access at any time in your Google Account settings