package zjc.websocket;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;

import java.io.IOException;
import java.util.concurrent.CopyOnWriteArraySet;

@Slf4j
@Component
public class AlertWebSocketHandler implements WebSocketHandler {

    private static final CopyOnWriteArraySet<WebSocketSession> sessions = new CopyOnWriteArraySet<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        sessions.add(session);
        log.info("WebSocket连接建立，sessionId={}，当前连接数={}", session.getId(), sessions.size());
    }

    @Override
    public void handleMessage(WebSocketSession session, WebSocketMessage<?> message) {
        log.debug("收到WebSocket消息：{}", message.getPayload());
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        log.error("WebSocket传输错误，sessionId={}，错误={}", session.getId(), exception.getMessage());
        sessions.remove(session);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        sessions.remove(session);
        log.info("WebSocket连接关闭，sessionId={}，状态={}，当前连接数={}", 
                session.getId(), status, sessions.size());
    }

    @Override
    public boolean supportsPartialMessages() {
        return false;
    }

    public void sendMessageToAll(String message) {
        log.info("向{}个连接推送消息", sessions.size());
        // 遍历所有连接，发送消息
        for (WebSocketSession session : sessions) {
            // 判断连接是否打开
            if (session.isOpen()) {
                try {
                    // 发送消息
                    session.sendMessage(new TextMessage(message));
                    log.debug("消息已发送到sessionId={}", session.getId());
                } catch (IOException e) {
                    log.error("发送WebSocket消息失败，sessionId={}，错误={}", session.getId(), e.getMessage());
                }
            }
        }
    }

    public int getConnectionCount() {
        return sessions.size();
    }
}
