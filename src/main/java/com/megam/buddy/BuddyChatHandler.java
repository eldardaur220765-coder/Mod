package com.megam.buddy;

import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

import net.minecraft.network.chat.Component;
import net.minecraftforge.event.ServerChatEvent;

public class BuddyChatHandler {
    public void onChat(ServerChatEvent event) {
        String raw = event.getMessage().getString().trim();
        if (!raw.toLowerCase(Locale.ROOT).startsWith("@buddy")) {
            return;
        }

        String message = raw.length() > 6 ? raw.substring(6).trim().toLowerCase(Locale.ROOT) : "";
        String reply;
        if (message.isEmpty() || message.contains("привет") || message.contains("hello") || message.contains("hi")) {
            reply = "Привет! Рад тебя видеть. Куда сегодня отправимся?";
        } else if (message.contains("как дела") || message.contains("how are you")) {
            reply = "Всё отлично! Изучаю окрестности и готов идти дальше.";
        } else if (message.contains("спасибо") || message.contains("thanks")) {
            reply = "Всегда пожалуйста!";
        } else if (message.contains("кто ты") || message.contains("who are you")) {
            reply = "Я Buddy — твой игровой спутник. Могу следовать за тобой и общаться.";
        } else if (message.contains("пока") || message.contains("bye")) {
            reply = "Увидимся! Я буду здесь.";
        } else {
            String[] replies = {
                    "Интересно! Расскажешь подробнее?",
                    "Понял тебя. Давай посмотрим, что будет дальше.",
                    "Хорошая мысль. Я рядом.",
                    "Хм, звучит интересно!",
                    "Я тебя услышал. Куда теперь?"
            };
            reply = replies[ThreadLocalRandom.current().nextInt(replies.length)];
        }

        event.getPlayer().getServer().getPlayerList().broadcastSystemMessage(
                Component.literal("[Buddy] " + reply), false);
    }
}
