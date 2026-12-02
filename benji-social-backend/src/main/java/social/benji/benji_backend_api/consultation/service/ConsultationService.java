package social.benji.benji_backend_api.consultation.service;

import social.benji.benji_backend_api.consultation.domain.valueobject.ConsultationStatus;
import social.benji.benji_backend_api.consultation.dto.AppendConsultationToPetLifeRecordRequest;
import social.benji.benji_backend_api.consultation.dto.ConsultationDto;
import social.benji.benji_backend_api.pet.controller.dto.PetLifeRecordDtos.EntryResponse;

import java.util.List;

public interface ConsultationService {

    ConsultationDto create(ConsultationDto consultationDto);

    ConsultationDto findById(String id);

    List<ConsultationDto> findAll();

    List<ConsultationDto> findMyOwnerConsultations();

    List<ConsultationDto> findMyAssignedExpertConsultations();

    List<ConsultationDto> findByStatus(ConsultationStatus status);

    ConsultationDto update(ConsultationDto consultationDto);

    EntryResponse appendToPetLifeRecord(
            String consultationPublicId,
            AppendConsultationToPetLifeRecordRequest request,
            String callerId);

    void deleteById(String id);
}
