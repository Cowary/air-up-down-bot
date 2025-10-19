package org.cowary

import com.github.kotlintelegrambot.bot
import com.github.kotlintelegrambot.dispatch
import com.github.kotlintelegrambot.dispatcher.callbackQuery
import com.github.kotlintelegrambot.entities.ChatId
import com.github.kotlintelegrambot.dispatcher.command
import com.github.kotlintelegrambot.entities.InlineKeyboardMarkup
import com.github.kotlintelegrambot.entities.keyboard.InlineKeyboardButton
import kotlin.text.split

fun main() {
    val API_BASE_URL = System.getenv("API_BASE_URL") ?: error("API_BASE_URL not set")
    val API_IDENTITY = System.getenv("API_LOGIN") ?: error("LOGIN not set")
    val API_PASSWORD = System.getenv("API_PASSWORD") ?: error("API_PASSWORD not set")
    val BOT_TOKEN: String = System.getenv("BOT_TOKEN") ?: error("BOT_TOKEN not set")
    val ALLOWED_USERS = System.getenv("ALLOWED_USERS")
        ?.split(',')
        ?.mapNotNull { it.trim().toLongOrNull() }
        ?.toSet() ?: emptySet()

    val apiClient = ApiClient(API_BASE_URL, API_IDENTITY, API_PASSWORD)
    var devises: List<ItemDto> = emptyList()

    val bot = bot {
        this.token = BOT_TOKEN


        dispatch {
            command("start") {
                if (isUserAllowed(ALLOWED_USERS, message.chat.id)) {
                    if (!apiClient.authenticate()) {
                        bot.sendMessage(
                            chatId = ChatId.fromId(message.chat.id),
                            text = "Ошибка авторизации на API. Бот не может работать."
                        )
                        return@command
                    }
                    val response = apiClient.getDevicesIdList()
                    println("devives: $response")
                    val keyboardRows = mutableListOf<List<InlineKeyboardButton>>()
                    for (device in response?.items!!) {
                        val wakeButton = InlineKeyboardButton.CallbackData(
                            text = "Wk-${device.name})",
                            callbackData = "btn_wake_${device.id}"
                        )
                        val shutdownButton = InlineKeyboardButton.CallbackData(
                            text = "Sh-${device.name})",
                            callbackData = "btn_shutdown_${device.id}"
                        )
                        keyboardRows.add(listOf(wakeButton, shutdownButton))
                    }
                    val statusButton = InlineKeyboardButton.CallbackData(
                        text = "Status",
                        callbackData = "btn_status"
                    )
                    keyboardRows.add(listOf(statusButton))

                    val keyboard = InlineKeyboardMarkup.create(
                        keyboardRows
                    )
                    bot.sendMessage(
                        chatId = ChatId.fromId(message.chat.id),
                        text = "Выберите действие:",
                        replyMarkup = keyboard
                    )
                } else {
                    error("Not allowed!")
                }
            }

            callbackQuery("btn_status") {
                val response = apiClient.getDevicesIdList()
                val textStatus: List<String>? = response?.items?.map { it.name + " : " + it.status }
                bot.sendMessage(chatId = ChatId.fromId(callbackQuery.from.id), text = textStatus.toString())
            }

            callbackQuery("btn_wake_") {
                println("Wake up...")
                val deviceId = callbackQuery.data.substringAfterLast("_")
                val response = apiClient.get("/api/upsnap/wake/${deviceId}")
                if (response != null) {
                    println("Ответ от /api/upsnap/wake/${deviceId}: $response")
                    bot.answerCallbackQuery(callbackQueryId = callbackQuery.id, text = "Запрос на включение отправлен!")
                } else {
                    bot.answerCallbackQuery(
                        callbackQueryId = callbackQuery.id,
                        text = "Ошибка при отправке запроса на включение."
                    )
                }
            }

            callbackQuery("btn_shutdown_") {
                println("Shutting down...")
                println("data: ${callbackQuery.data}")
                val deviceId = callbackQuery.data.substringAfterLast("_")
                println("Device ID: $deviceId")
                val response = apiClient.get("/api/upsnap/shutdown/${deviceId}")
                if (response != null) {
                    println("Ответ от /api/upsnap/shutdown/${deviceId}: $response")
                    bot.answerCallbackQuery(
                        callbackQueryId = callbackQuery.id,
                        text = "Запрос на выключение отправлен!"
                    )
                } else {
                    bot.answerCallbackQuery(
                        callbackQueryId = callbackQuery.id,
                        text = "Ошибка при отправке запроса на выключение."
                    )
                }
            }
        }
    }

    bot.startPolling()
    println("Telegram-бот запущен и начинает polling...")


}

private fun isUserAllowed(allowedUsers: Set<Long>, userId: Long): Boolean {
    println("checking user $userId")
    if (allowedUsers.isEmpty()) return true
    return allowedUsers.contains(userId)
}

