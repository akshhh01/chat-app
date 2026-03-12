# Google Login Implementation Guide

## Backend Setup (Completed ✓)

### 1. Dependencies Added
- `spring-boot-starter-oauth2-client`
- `google-api-client` version 2.2.0

### 2. Files Created/Updated

#### User Model Updated
- Added `authProvider` field (local/google)
- Added `googleId` field
- Made `password` nullable for Google users

#### New Files Created:
- `GoogleAuthService.java` - Verifies Google ID tokens
- `GoogleLoginRequest.java` - DTO for Google login requests
- `UserService.googleLogin()` - Handles Google authentication
- `UserController.googleLogin()` - API endpoint `/api/users/google-login`

### 3. Configuration
Update `application.properties` with your Google OAuth2 credentials:

```properties
spring.security.oauth2.client.registration.google.client-id=YOUR_GOOGLE_CLIENT_ID
spring.security.oauth2.client.registration.google.client-secret=YOUR_GOOGLE_CLIENT_SECRET
```

## Getting Google OAuth2 Credentials

### Step 1: Go to Google Cloud Console
1. Visit: https://console.cloud.google.com/
2. Create a new project or select existing one

### Step 2: Enable Google+ API
1. Go to "APIs & Services" > "Library"
2. Search for "Google+ API"
3. Click "Enable"

### Step 3: Create OAuth2 Credentials
1. Go to "APIs & Services" > "Credentials"
2. Click "Create Credentials" > "OAuth client ID"
3. Choose "Web application"
4. Add Authorized JavaScript origins:
   - `http://localhost:9001`
   - `http://localhost:4200`
5. Add Authorized redirect URIs:
   - `http://localhost:9001`
   - `http://localhost:8080/login/oauth2/code/google`
6. Click "Create"
7. Copy the Client ID and Client Secret

### Step 4: Update application.properties
Replace `YOUR_GOOGLE_CLIENT_ID` and `YOUR_GOOGLE_CLIENT_SECRET` with your actual credentials.

## Frontend Setup (Angular)

### Step 1: Install Google Sign-In Library
```bash
cd chat-angular-client
npm install @abacritt/angularx-social-login
```

### Step 2: Update Angular Module
Add to `app.config.ts` or `app.module.ts`:

```typescript
import { SocialAuthServiceConfig, GoogleLoginProvider } from '@abacritt/angularx-social-login';

providers: [
  {
    provide: 'SocialAuthServiceConfig',
    useValue: {
      autoLogin: false,
      providers: [
        {
          id: GoogleLoginProvider.PROVIDER_ID,
          provider: new GoogleLoginProvider('YOUR_GOOGLE_CLIENT_ID')
        }
      ]
    } as SocialAuthServiceConfig,
  }
]
```

### Step 3: Update Login Component

#### login.component.ts
```typescript
import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { HttpClient } from '@angular/common/http';
import { SocialAuthService, GoogleLoginProvider } from '@abacritt/angularx-social-login';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.scss']
})
export class LoginComponent {
  username: string = '';
  email: string = '';
  password: string = '';
  errorMessage: string = '';
  isSignup: boolean = false;

  private readonly API_URL = 'http://localhost:8080/api/users';

  constructor(
    private router: Router,
    private http: HttpClient,
    private socialAuthService: SocialAuthService
  ) {}

  onSubmit(): void {
    if (!this.username.trim() || !this.password.trim()) {
      this.errorMessage = 'Please fill in all fields';
      return;
    }

    if (this.isSignup && !this.email.trim()) {
      this.errorMessage = 'Please enter your email';
      return;
    }

    if (this.isSignup) {
      this.signup();
    } else {
      this.login();
    }
  }

  private signup(): void {
    this.http.post(`${this.API_URL}/signup`, {
      username: this.username.trim(),
      email: this.email.trim(),
      password: this.password
    }).subscribe({
      next: (user: any) => {
        localStorage.setItem('chatUsername', user.username);
        localStorage.setItem('chatUser', JSON.stringify(user));
        this.router.navigate(['/chat']);
      },
      error: (error) => {
        console.error('Signup error:', error);
        this.errorMessage = 'Signup failed. Username or email may already exist.';
      }
    });
  }

  private login(): void {
    this.http.post(`${this.API_URL}/login`, {
      username: this.username.trim(),
      password: this.password
    }).subscribe({
      next: (user: any) => {
        localStorage.setItem('chatUsername', user.username);
        localStorage.setItem('chatUser', JSON.stringify(user));
        this.router.navigate(['/chat']);
      },
      error: (error) => {
        this.errorMessage = 'Login failed. Invalid username or password.';
      }
    });
  }

  signInWithGoogle(): void {
    this.socialAuthService.signIn(GoogleLoginProvider.PROVIDER_ID).then(user => {
      // Send the ID token to backend
      this.http.post(`${this.API_URL}/google-login`, {
        idToken: user.idToken
      }).subscribe({
        next: (userData: any) => {
          localStorage.setItem('chatUsername', userData.username);
          localStorage.setItem('chatUser', JSON.stringify(userData));
          this.router.navigate(['/chat']);
        },
        error: (error) => {
          console.error('Google login error:', error);
          this.errorMessage = 'Google login failed. Please try again.';
        }
      });
    }).catch(error => {
      console.error('Google sign-in error:', error);
      this.errorMessage = 'Google sign-in failed. Please try again.';
    });
  }
}
```

#### login.component.html
Add Google Sign-In button:

```html
<div class="login-container">
  <div class="login-card">
    <div class="logo">
      <div class="logo-icon">💬</div>
      <h1>WhatsApp Chat</h1>
      <p>End to end encrypted messaging</p>
    </div>

    <div class="tabs">
      <button 
        [class.active]="!isSignup" 
        (click)="isSignup = false; errorMessage = ''">
        Login
      </button>
      <button 
        [class.active]="isSignup" 
        (click)="isSignup = true; errorMessage = ''">
        Sign Up
      </button>
    </div>

    <form (ngSubmit)="onSubmit()">
      <div class="form-group">
        <label>Username</label>
        <input 
          type="text" 
          [(ngModel)]="username" 
          name="username"
          placeholder="Enter your username"
          required>
      </div>

      <div class="form-group" *ngIf="isSignup">
        <label>Email</label>
        <input 
          type="email" 
          [(ngModel)]="email" 
          name="email"
          placeholder="Enter your email"
          required>
      </div>

      <div class="form-group">
        <label>Password</label>
        <input 
          type="password" 
          [(ngModel)]="password" 
          name="password"
          placeholder="Enter your password"
          required>
      </div>

      <div class="error-message" *ngIf="errorMessage">
        {{ errorMessage }}
      </div>

      <button type="submit" class="btn-primary">
        {{ isSignup ? 'Create Account' : 'Login' }}
      </button>
    </form>

    <div class="divider">
      <span>OR</span>
    </div>

    <button type="button" class="btn-google" (click)="signInWithGoogle()">
      <svg width="18" height="18" xmlns="http://www.w3.org/2000/svg">
        <g fill="none" fill-rule="evenodd">
          <path d="M17.6 9.2l-.1-1.8H9v3.4h4.8C13.6 12 13 13 12 13.6v2.2h3a8.8 8.8 0 0 0 2.6-6.6z" fill="#4285F4"/>
          <path d="M9 18c2.4 0 4.5-.8 6-2.2l-3-2.2a5.4 5.4 0 0 1-8-2.9H1V13a9 9 0 0 0 8 5z" fill="#34A853"/>
          <path d="M4 10.7a5.4 5.4 0 0 1 0-3.4V5H1a9 9 0 0 0 0 8l3-2.3z" fill="#FBBC05"/>
          <path d="M9 3.6c1.3 0 2.5.4 3.4 1.3L15 2.3A9 9 0 0 0 1 5l3 2.4a5.4 5.4 0 0 1 5-3.7z" fill="#EA4335"/>
        </g>
      </svg>
      Continue with Google
    </button>
  </div>
</div>
```

#### login.component.scss
Add Google button styles:

```scss
.btn-google {
  width: 100%;
  padding: 12px;
  background: white;
  border: 1px solid #dadce0;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  color: #3c4043;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  transition: all 0.2s;

  &:hover {
    background: #f8f9fa;
    box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
  }

  svg {
    flex-shrink: 0;
  }
}

.divider {
  display: flex;
  align-items: center;
  margin: 20px 0;
  color: #8696a0;
  font-size: 13px;

  &::before,
  &::after {
    content: '';
    flex: 1;
    height: 1px;
    background: #2a3942;
  }

  span {
    padding: 0 16px;
  }
}
```

## Testing

### 1. Start Backend
```bash
./mvnw spring-boot:run
```

### 2. Start Frontend
```bash
cd chat-angular-client
npm start
```

### 3. Test Google Login
1. Go to `http://localhost:9001/login`
2. Click "Continue with Google"
3. Select your Google account
4. You should be redirected to the chat page

## API Endpoints

### POST /api/users/google-login
Request:
```json
{
  "idToken": "google_id_token_here"
}
```

Response:
```json
{
  "id": 1,
  "username": "user_1234567890",
  "email": "user@gmail.com",
  "profilePicture": "https://lh3.googleusercontent.com/...",
  "status": "ONLINE",
  "lastSeen": "2026-03-10T10:30:00"
}
```

## Security Notes

1. **Never commit credentials** - Add `application.properties` to `.gitignore`
2. **Use environment variables** in production:
   ```properties
   spring.security.oauth2.client.registration.google.client-id=${GOOGLE_CLIENT_ID}
   spring.security.oauth2.client.registration.google.client-secret=${GOOGLE_CLIENT_SECRET}
   ```
3. **Enable HTTPS** in production
4. **Restrict OAuth2 redirect URIs** to your production domain

## Troubleshooting

### Error: "Invalid Google token"
- Check that Client ID in frontend matches backend
- Verify token is being sent correctly
- Check Google Cloud Console credentials

### Error: "redirect_uri_mismatch"
- Add the redirect URI to Google Cloud Console
- Ensure URIs match exactly (including http/https)

### Error: "Access blocked: This app's request is invalid"
- Enable Google+ API in Google Cloud Console
- Verify OAuth consent screen is configured

## Next Steps

1. Get Google OAuth2 credentials from Google Cloud Console
2. Update `application.properties` with your credentials
3. Install Angular Google Sign-In library
4. Update Angular login component
5. Test the implementation

## Summary

✅ Backend implementation complete
✅ API endpoint created: `/api/users/google-login`
✅ User model updated to support Google auth
✅ Google token verification service created

📝 TODO:
- Get Google OAuth2 credentials
- Update application.properties
- Implement Angular frontend (if Angular client exists)
- Test end-to-end flow
