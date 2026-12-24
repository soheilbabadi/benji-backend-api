package social.benji.benji_backend_api.reminder.service;

import social.benji.benji_backend_api.reminder.controller.dto.CreateReminderRequest;
import social.benji.benji_backend_api.reminder.controller.dto.ReminderResponse;
import social.benji.benji_backend_api.reminder.controller.dto.UpdateReminderRequest;
import social.benji.benji_backend_api.reminder.domain.valueobject.ReminderStatus;

import java.util.List;
import java.util.UUID;

public interface ReminderService {

    ReminderResponse create(UUID petId, CreateReminderRequest request, UUID callerId);

    ReminderResponse getById(UUID reminderId, UUID callerId);

    List<ReminderResponse> listByPet(UUID petId, UUID callerId, ReminderStatus statusFilter);

    List<ReminderResponse> listByOwner(UUID callerId, ReminderStatus statusFilter);

    ReminderResponse update(UUID reminderId, UpdateReminderRequest request, UUID callerId);

    ReminderResponse complete(UUID reminderId, UUID callerId);

    ReminderResponse pause(UUID reminderId, UUID callerId);

    ReminderResponse resume(UUID reminderId, UUID callerId);

    void cancel(UUID reminderId, UUID callerId);
}
