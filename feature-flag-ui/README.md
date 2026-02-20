# Feature Flag Management UI

A modern Angular-based web application for managing feature flags, checking feature availability, and verifying user/group access to features.

## Features

- **Feature Management**: Create and manage feature flags with descriptions and default states
- **Availability Configuration**: Set feature availability for specific users or groups
- **Access Checking**: Verify if a user or group has access to a specific feature
- **Real-time Loading States**: Visual feedback during API operations
- **Material Design UI**: Clean, responsive interface built with Angular Material

## Prerequisites

- Node.js (v18 or higher)
- npm (v11.6.2 or higher)
- Angular CLI (v21.1.2)
- Backend API running on `http://localhost:8080`

## Installation

```bash
# Install dependencies
npm install
```

## Running the Application

### Development Server

Start the development server:

```bash
npm start
# or
ng serve
```

Navigate to `http://localhost:4200/`. The application will automatically reload when you modify source files.

### Production Build

Build for production:

```bash
npm run build
# or
ng build
```

The build artifacts will be stored in the `dist/` directory.

### Server-Side Rendering (SSR)

Run the SSR server:

```bash
npm run serve:ssr:feature-flag-ui
```

## Testing

### Run Tests

Execute unit tests with Vitest:

```bash
npm test
# or
ng test
```

Tests run in watch mode by default. Press `q` to quit.

### Run Tests Once (No Watch Mode)

```bash
ng test --watch=false
```

### Run Tests with Coverage

Generate code coverage reports:

```bash
ng test --coverage
```

This will:

- Run all tests
- Generate coverage reports in the `coverage/` directory
- Open `coverage/index.html` in your browser to view detailed coverage

**Note**: Coverage requires `@vitest/coverage-v8` package (already included in devDependencies).

### View Coverage Report

After running coverage, open the HTML report:

```bash
open coverage/index.html
# or manually navigate to coverage/index.html
```

### Coverage Options

```bash
# Text summary only
ng test --coverage --coverage-reporters=text

# HTML + text summary
ng test --coverage --coverage-reporters=html --coverage-reporters=text-summary

# Custom exclude patterns
ng test --coverage --coverage-exclude="**/*.spec.ts" --coverage-exclude="**/main.ts"
```

## Project Structure

```
src/
├── app/
│   ├── modules/
│   │   ├── features/          # Feature list and creation
│   │   ├── feature-access/    # Access checking functionality
│   │   └── feature-availability/ # Availability configuration
│   ├── services/
│   │   ├── feature-service.ts      # API communication
│   │   ├── loading.ts              # Loading state management
│   │   └── notification-service.ts # User notifications
│   ├── models/                 # TypeScript interfaces
│   ├── shared/
│   │   ├── imports/            # Shared import modules
│   │   └── interceptor/         # HTTP interceptors
│   └── app.ts                  # Root component
├── main.ts                     # Application entry point
└── styles.scss                 # Global styles
```

## API Endpoints

The application expects a backend API at `http://localhost:8080/api/feature/`:

- `GET /getAll` - Get all features
- `POST /save` - Create/update a feature
- `POST /{featureKey}/availability` - Set feature availability
- `POST /check-access` - Check feature access
- `GET /users` - Get all users
- `GET /groups` - Get all groups

## Assumptions Made

1. **Backend API**: Assumes a backend API is running on `localhost:8080` with the expected endpoints
2. **User/Group Data**: Assumes users and groups are pre-populated in the backend system
3. **Feature Keys**: Assumes feature keys are unique identifiers (strings)
4. **Error Handling**: Basic error handling implemented; assumes backend returns appropriate HTTP status codes
5. **Browser Support**: Modern browsers with ES2022 support (Chrome, Firefox, Safari, Edge)
6. **Network**: Assumes stable network connection for API calls

## Tradeoffs Chosen (and Why)

### 1. **Angular Signals vs RxJS Observables**

- **Choice**: Mixed approach - signals for component state, observables for async operations
- **Why**: Signals provide better performance for UI state updates, while observables are ideal for HTTP requests and complex async flows

### 2. **Component-Based Architecture**

- **Choice**: Standalone components with lazy-loaded routes
- **Why**: Better code splitting, smaller bundle sizes, and easier maintenance

### 3. **Material Design Components**

- **Choice**: Angular Material over custom components
- **Why**: Faster development, consistent UI, accessibility built-in, but less customization flexibility

### 4. **HTTP Interceptor for Loading State**

- **Choice**: Global loading interceptor instead of per-component loading
- **Why**: Centralized loading state management, but may show loading for all requests (could be optimized with request filtering)

### 5. **Caching Strategy**

- **Choice**: `shareReplay(1)` for users and groups, but not for features
- **Why**: Users/groups change infrequently, features may change more often. Tradeoff: potential stale data vs. reduced API calls

### 6. **Test Coverage Approach**

- **Choice**: Comprehensive unit tests with Vitest, but no E2E tests
- **Why**: Faster feedback loop, easier to maintain, but misses integration scenarios

### 7. **Error Handling**

- **Choice**: Basic error notifications, no retry logic or error boundaries
- **Why**: Simplicity and speed, but could be enhanced for production use

## What I'd Do Next (Given More Time)

### With Another Hour:

1. **Error Handling Enhancement**

   - Add retry logic for failed API calls
   - Implement error boundaries for better UX
   - Add more specific error messages

2. **Loading State Refinement**

   - Filter loading indicator for specific request types
   - Add debouncing for rapid API calls
   - Show loading per component instead of globally

3. **Form Validation**
   - Add client-side validation for feature creation
   - Validate feature key format (e.g., no spaces, alphanumeric)
   - Add required field indicators

### With Another Day:

1. **E2E Testing**

   - Add Playwright or Cypress tests
   - Test complete user workflows
   - Test error scenarios

2. **Performance Optimization**

   - Implement virtual scrolling for large feature lists
   - Add pagination for features
   - Optimize bundle size with lazy loading

3. **Accessibility**

   - Add ARIA labels and roles
   - Keyboard navigation improvements
   - Screen reader testing

4. **State Management**

   - Consider NgRx or Akita for complex state
   - Implement proper caching strategy
   - Add offline support

5. **UI/UX Enhancements**

   - Add search/filter functionality
   - Implement bulk operations
   - Add feature flag history/audit log
   - Dark mode support

6. **Backend Integration**
   - Add WebSocket support for real-time updates
   - Implement polling for feature changes
   - Add request/response interceptors for auth

## Known Limitations / Rough Edges

1. **No Authentication**: Application assumes backend handles authentication
2. **Hardcoded API URL**: Base URL is hardcoded in `FeatureService` - should use environment variables
3. **Limited Error Handling**: Errors are shown but not logged or tracked
4. **No Request Cancellation**: Long-running requests can't be cancelled
5. **No Offline Support**: Application requires constant network connection
6. **Basic Validation**: Minimal client-side validation for forms
7. **No Pagination**: All features/users/groups loaded at once (could be slow with large datasets)
8. **No Search/Filter**: Can't search or filter features, users, or groups
9. **No Undo/Redo**: No way to undo feature availability changes
10. **Test Coverage**: Some edge cases in error scenarios not fully covered
11. **Loading Interceptor**: Shows loading for all HTTP requests (including background requests)
12. **Memory Leaks**: Potential memory leaks if components aren't properly cleaned up (should unsubscribe from observables)

## Development Notes

- Uses Angular 21 with standalone components
- Testing framework: Vitest with Angular Testing Utilities
- Styling: SCSS with Angular Material theming
- Code style: Prettier configured (100 char width, single quotes)

## Additional Resources

- [Angular Documentation](https://angular.dev)
- [Angular Material](https://material.angular.io)
- [Vitest Documentation](https://vitest.dev)
- [RxJS Documentation](https://rxjs.dev)
