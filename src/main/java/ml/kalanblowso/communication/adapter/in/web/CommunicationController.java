package ml.kalanblowso.communication.adapter.in.web;

import ml.kalanblowso.communication.application.port.in.SendNotificationUseCase;
import ml.kalanblowso.communication.api.CommunicationFacade;
import ml.kalanblowso.communication.api.NotificationView;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class CommunicationController {

    private final SendNotificationUseCase sendNotificationUseCase;
    private final CommunicationFacade communicationFacade;

    public CommunicationController(SendNotificationUseCase sendNotificationUseCase,
                                   CommunicationFacade communicationFacade) {
        this.sendNotificationUseCase = sendNotificationUseCase;
        this.communicationFacade = communicationFacade;
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<Void> sendNotification(
            @RequestParam String recipientId,
            @RequestParam String channel,
            @RequestParam String content) {
        sendNotificationUseCase.send(new ml.kalanblowso.communication.application.command.SendNotificationCmd(
                java.util.UUID.randomUUID(),
                recipientId, channel, content
        ));
        return ResponseEntity.ok().build();
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<List<NotificationView>> listNotifications(
            @RequestParam String recipientId,
            @RequestParam(required = false) String channel,
            @RequestParam(required = false) String period) {
        return ResponseEntity.ok(communicationFacade.findNotifications(recipientId).orElse(List.of()));
    }
}
