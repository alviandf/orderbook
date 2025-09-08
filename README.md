# Orderbook Project

This project consists of two main parts:
1. **orderbook-ws**: Backend WebSocket server built with Go
2. **mystockapp**: Android application built with Kotlin and Jetpack Compose

## Project Description

This project is a stock orderbook simulation that displays trading data in real-time. The Go backend generates random orderbook data, trades, and trading summaries and sends them via WebSocket. The Android application connects to the WebSocket server to display this data in an interactive interface.

### Main Features

- Real-time streaming of orderbook data (bids and asks)
- Real-time streaming of transaction data (trades)
- Real-time updated trading summary
- Responsive user interface with Jetpack Compose

## How to Run the Project

### Running the Go Backend (orderbook-ws)

1. Make sure Go is installed on your computer. You can download it from [golang.org](https://golang.org/dl/).

2. Open a terminal and navigate to the orderbook-ws directory:

   ```bash
   cd /path/to/Orderbook/orderbook-ws
   ```

3. Install the required dependencies:

   ```bash
   go mod tidy
   ```

4. Run the server:

   ```bash
   go run main.go
   ```

   The server will run at `http://localhost:8080` with the WebSocket endpoint at `/ws`.

### Running the Android Application (mystockapp)

1. Make sure Android Studio is installed on your computer. You can download it from [developer.android.com](https://developer.android.com/studio).

2. Open Android Studio and select "Open an Existing Project".

3. Navigate to the `mystockapp` directory and open the project.

4. Wait for the Gradle synchronization process to complete.

5. Connect your Android device or use an emulator.

6. Click the "Run" button (green triangle icon) in the toolbar or press `Shift+F10`.

7. Select the device you want to use to run the application.

### Connecting the Application to the Local Server

By default, the Android application will try to connect to the local WebSocket server. If you are running the server on a different device, you will need to change the WebSocket URL in the Android application.

## Technologies Used

### Backend (Go)

- Gin: Web framework for Go
- Gorilla WebSocket: Library for WebSocket implementation

### Frontend (Android)

- Kotlin: Main programming language
- Jetpack Compose: Modern UI framework for Android
- OkHttp: Library for HTTP and WebSocket communication
- Kotlinx Serialization: Library for JSON serialization/deserialization
- Koin: Dependency injection framework
- Coroutines: For asynchronous programming

## Project Structure

### orderbook-ws (Go Backend)

- `main.go`: Application entry point
- `handlers/ws.go`: WebSocket handler for sending data
- `models/orderbook.go`: Data models for orderbook, trade, and summary
- `utils/random.go`: Utility functions for generating random data

### mystockapp (Android Application)

- `app/src/main/java/com/alviandf/mystockapp/`: Application source code
  - `data/`: Repository implementations and data sources
  - `domain/`: Domain models and use cases
  - `presentation/`: ViewModels and presentation logic
  - `ui/`: Jetpack Compose UI components

## Development Notes

- The WebSocket server generates random data for orderbook and trade simulation.
- The Android application uses MVVM (Model-View-ViewModel) architecture with Clean Architecture.
- Communication between the Android application and Go server is done via WebSocket to get real-time data updates.