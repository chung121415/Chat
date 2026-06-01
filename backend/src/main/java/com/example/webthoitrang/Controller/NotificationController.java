package com.example.webthoitrang.Controller;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
public class NotificationController {

    private final SimpMessagingTemplate messagingTemplate;

    
    public NotificationController(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    
    @MessageMapping("/hello")
    public void handleIncomingMessage(String message) {
        
        messagingTemplate.convertAndSend("/topic/updates", "Server received: " + message);
    }

    
    public void notifyStockUpdate(String productDetailId) {
        String message = "Tồn kho đã cập nhật cho sản phẩm: " + productDetailId;
        
        messagingTemplate.convertAndSend("/topic/stock", message);
    }
}