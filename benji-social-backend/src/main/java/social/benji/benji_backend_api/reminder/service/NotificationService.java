package social.benji.benji_backend_api.reminder.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import social.benji.benji_backend_api.reminder.controller.dto.NotificationResponse;

import java.util.List;
import java.util.UUID;

public interface NotificationService {

    List<NotificationResponse> listUnread(UUID userId);

    Page<NotificationResponse> listAll(UUID userId, Pageable pageable);

    NotificationResponse markRead(UUID notificationId, UUID userId);
}
