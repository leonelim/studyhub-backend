package ru.sdevo09.studyhub_backend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.stereotype.Controller;
import ru.sdevo09.studyhub_backend.model.ChatMessage;
import ru.sdevo09.studyhub_backend.model.ChatNotification;

@Controller
public class ChatController {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    /*
    @Autowired private ChatMessageService chatMessageService;
    @Autowired private ChatRoomService chatRoomService;

     */

    @MessageMapping("/chat")
    @SendToUser("/queue/messages")
    public ChatNotification processMessage(@Payload ChatMessage chatMessage) {
        return new ChatNotification("1", "1", "tajik");
        /*
        messagingTemplate.convertAndSendToUser(
                chatMessage.getRecipientId(),"/queue/messages",
                new ChatNotification("1", "1", "tajik"));

         */
    }
}
