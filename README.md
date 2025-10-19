# Air Up Down Bot

A Telegram bot for managing devices via an API. It allows sending "wake" and "shutdown" commands by ID through inline buttons after authenticating with a third-party API.

## Table of Contents

- [Description](#description)
- [Environment Variables](#environment-variables)
- [Build and Run](#build-and-run)
- [Docker](#docker)
- [License](#license) <!-- Add if applicable -->

## Description

This bot is written in Kotlin using the `kotlin-telegram-bot` library. For managing UPSNAP devices. 

## Environment Variables

The following environment variables must be set for the bot to function correctly:

| Variable          | Description                                                                 | Example Value                       |
| :---------------- | :-------------------------------------------------------------------------- | :---------------------------------- |
| `API_BASE_URL`    | The base URL of the API to which requests will be sent.                     | `https://api.example.com`           |
| `API_LOGIN`       | Login (username or email) for authenticating with the API.                  | `my_bot_user@example.com`           |
| `API_PASSWORD`    | Password for authenticating with the API.                                   | `my_secure_password`                |
| `BOT_TOKEN`       | The Telegram bot token obtained from [@BotFather](https://t.me/BotFather). | `123456789:ABCdefGHIjklMNOpqrsTUV`  |
| `ALLOWED_USERS`   | (Optional) A list of Telegram user IDs allowed to use the bot.              | `123456789,987654321`               |

## Build and Run

### Requirements

- JDK 17 or higher
- Maven 3.x

### Local Build

1.  Ensure the environment variables (listed above) are set in your system or passed to the JVM at startup.
2.  Build the JAR file:
    ```bash
    mvn clean package
    ```
    The resulting JAR file will be created in the `target/` directory.

## Docker

### Building the Image

1.  Ensure the environment variables (listed above) are set in your system or passed to the container at runtime.
2.  Build the JAR file (if not already done):
    ```bash
    mvn clean package
    ```
3.  Build the Docker image:
    ```bash
    docker build -t cowary/air-up-down-bot:latest .
    ```

### Running the Container

```bash
docker run --rm \
  --env API_BASE_URL="https://your-api-base-url.com" \
  --env API_LOGIN="your_login" \
  --env API_PASSWORD="your_password" \
  --env BOT_TOKEN="your_bot_token" \
  --env ALLOWED_USERS="123456789,987654321" \
  cowary/air-up-down-bot:latest