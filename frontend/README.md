# Book Illustrator - Web Application

Frontend for the Book Illustrator application, built with React.js.

## Prerequisites

* Node.js 18+ recommended
* npm 9+ recommended
* Backend application running locally

## Quick Start

### 1. Install dependencies

```bash
npm install
```

### 2. Configure the backend

The frontend communicates with the Book Illustrator backend API.

Make sure the backend is running before using the application.

### 3. Start the application

```bash
npm start
```

The application will start in development mode.

### Optional: Start with script

On Linux/macOS/Git Bash:

```bash
chmod +x start.sh
./start.sh
```

On Windows:

```cmd
start.bat
```

## Testing

Run the frontend tests with:

```bash
npm test -- --runInBand
```

The test suite covers important user-facing behavior including:

* Login validation
* Successful login
* Login API failure
* Project detail state
* Persisted pipeline state
* Current pipeline step rendering

## Notes

The frontend is intended to run together with the Book Illustrator backend.

External Gemini API configuration and image-generation mock configuration are handled by the backend.
