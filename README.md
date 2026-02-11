# ⚡ DiviPix
### High-Performance Asynchronous Image Processing API

![Java](https://img.shields.io/badge/Java-21%2B-orange) ![License](https://img.shields.io/badge/License-MIT-blue) ![Build Status](https://img.shields.io/badge/build-passing-brightgreen) ![Architecture](https://img.shields.io/badge/Architecture-Fork%2FJoin-red)

**DiviPix** (formerly [Asynchronous Image Processor](https://github.com/M-AdanAli/Asynchronous-Image-Processor)) is a robust, headless REST API built entirely in **pure Java (JDK 21)** without any external frameworks like Spring or Apache Commons.

It is designed to handle high-resolution image processing tasks asynchronously using the **Divide-and-Conquer** paradigm. By leveraging Java's `ForkJoinPool` and `RecursiveAction`, DiviPix splits massive images into smaller tiles, processes them in parallel across available CPU cores, and seamlessly recombines them and that too maintaining a non-blocking, stateless HTTP architecture.

---

## 📖 Table of Contents
- [✨ Key Features](#-key-features)
- [🏗️ Architecture & Design](#-architecture--design)
- [🚀 Getting Started](#-getting-started)
- [📡 API Documentation](#-api-documentation)
- [⚙️ Configuration & Defaults](#-configuration--defaults)
- [🛠️ Under the Hood](#-under-the-hood)
- [⚠️ Important Notes](#-important-notes)

---

## ✨ Key Features

*   **Zero Dependencies:** Built using only standard Java libraries (`java.net.http`, `java.awt`, `java.util.concurrent`). Lightweight and fast.
*   **True Asynchronous Model:** Implements a "Ticket-based" system (Submit → Receive ID → Poll Status). The client is never blocked by heavy computation.
*   **Parallel Processing Engine:** Uses the `ForkJoin` framework to shatter images into chunks and process them concurrently.
*   **Custom Multipart Parser:** Features a hand-written, streaming `multipart/form-data` parser using `PushbackInputStream` for memory-efficient uploads.
*   **Smart Memory Management:**
    *   **In-Place Modification:** Zero-copy pixel manipulation to reduce RAM overhead.
    *   **The "Janitor":** Automated background service that cleans up stale files and memory entries after a specific TTL.
*   **Robust I/O:**
    *   **Format Preservation:** Automatically handles JPEG alpha-channel conflicts.
    *   **Sanitization:** Prevents path traversal attacks and validates file magic bytes.

---

## 🏗️ Architecture & Design

DiviPix moves away from the traditional Producer-Consumer model to a **Recursive Divide-and-Conquer** model suitable for stateless web APIs.

### The Workflow
1.  **Ingest (I/O Layer):** The server accepts a raw stream via a custom Multipart Parser, validates the magic bytes (Magic Numbers), and saves it to a temporary disk location.
2.  **Ticket Generation:** The user receives a `202 Accepted` response with a unique **Request ID** immediately.
3.  **Processing (Logic Layer):**
    *   A background `ExecutorService` picks up the job.
    *   The image is loaded into a `BufferedImage`.
    *   The **Fork/Join Engine** recursively splits the image array until chunks reach the `THRESHOLD` (50k pixels).
    *   **Strategy Pattern:** A specific filter (e.g., `GrayscaleFilter`) is applied to the raw integer arrays in parallel.
4.  **Completion:** The processed file is written to disk, and the state is updated to `COMPLETED`.
5.  **Streaming:** When the user queries the ID, the binary file is streamed directly to the response socket.

---

## 🚀 Getting Started

### Prerequisites
*   **JDK 21** or higher.
*   Maven or Gradle (optional, for building).

### Installation
1.  **Clone the repository:**
    ```bash
    git clone https://github.com/M-AdanAli/DiviPix.git
    cd DiviPix
    ```
2.  **Compile the project:**
    ```bash
    javac -d out -sourcepath src/main/java src/main/java/com/adanali/divipix/Main.java
    ```
3.  **Run the Server:**
    ```bash
    java -cp out com.adanali.divipix.Main
    ```
    *The server will start on port **8080** by default.*

---

## 📡 API Documentation

### 1. Upload Image
Submit an image for processing.

*   **Endpoint:** `POST /image`
*   **Body:** `multipart/form-data`
    *   Key: `file` (The image file)
*   **Response (202 Accepted):**
    ```json
    {
      "id": "550e8400-e29b-41d4-a716-446655440000"
    }
    ```

**Example (cURL):**
```bash
curl -X POST -F "file=@photo.jpg" http://localhost:8080/image
```

### 2. Check Status / Download
Check the progress of a job. If completed, this endpoint streams the file.

*   **Endpoint:** `GET /image?code={requestId}`
*   **Response (Processing):** `200 OK` (JSON)
    ```json
    {
      "id": "550e8400...",
      "status": "PROCESSING"
    }
    ```
*   **Response (Completed):** `200 OK` (Binary File Stream)
    *   Headers: `Content-Type: image/png` (or jpeg)

**Example (cURL):**
```bash
curl -O -J "http://localhost:8080/image?code=550e8400..."
```

---

## ⚙️ Configuration & Defaults

DiviPix is designed with specific defaults for stability. You can modify these in `ImageProcessingService` or `FilesUtil`.

| Setting                 | Default Value    | Description                                                    |
|:------------------------|:-----------------|:---------------------------------------------------------------|
| **Port**                | `8080`           | The HTTP server listening port.                                |
| **I/O Threads**         | `4`              | Max concurrent images loading from disk (prevents RAM spikes). |
| **CPU Threads**         | `CommonPool`     | Uses `Runtime.availableProcessors()` for math.                 |
| **Pixel Threshold**     | `50,000`         | Minimum chunk size before splitting stops.                     |
| **Cleanup TTL**         | `5 Minutes`      | Files are deleted 5 minutes after processing completes.        |
| **Root Temp Directory** | `java.io.tmpdir` | System default temp folder (e.g., `/tmp`).                     |

---

## 🛠️ Under the Hood

### The Parsing Logic
Instead of loading the entire upload into RAM (which crashes servers with large files), DiviPix uses a **PushbackInputStream**. It reads a small buffer (4KB), checks for the Multipart Boundary, and streams data directly to the disk. This allows uploading 500MB+ images with minimal heap usage.

### The Math Engine
The core processing uses direct `int[]` array manipulation.
```java
// Simplified Logic
if (length < THRESHOLD) {
    filter.apply(pixels, start, length); // Direct Math
} else {
    invokeAll(leftTask, rightTask); // Fork into threads
}
```
This avoids the overhead of JavaFX `WritableImage` or creating thousands of object instances.

---

## ⚠️ Important Notes

1.  **Transparency & JPEGs:** The standard JPEG format does not support transparency. If you upload a transparent PNG but the system saves it as a JPEG (based on extension), the transparency will be replaced with a white background to prevent `ImageIO` errors.
2.  **Server Lifecycle:** The application registers a **JVM Shutdown Hook**. Type `stop` to stop the server gracefully. This ensures temporary files are cleaned up and threads are terminated safely.
3.  **Environment:** The temp directory location depends on the OS. On startup, the server logs the exact path where images are being stored.

---

## 📜 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

---

**Author:** [M-AdanAli](https://github.com/M-AdanAli)  
*Built with ❤️ and pure Java.*