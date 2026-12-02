package social.benji.benji_backend_api.consultation.service;

import social.benji.benji_backend_api.consultation.dto.ConsultationAttachmentDto;
import social.benji.benji_backend_api.consultation.dto.ConsultationAttachmentDownloadDto;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface ConsultationAttachmentService {

    ConsultationAttachmentDto upload(String consultationId, MultipartFile file, String callerId);

    ConsultationAttachmentDto findById(String id);

    ConsultationAttachmentDownloadDto download(String id);

    List<ConsultationAttachmentDto> findAll();

    List<ConsultationAttachmentDto> findByConsultationId(String consultationId);

    List<ConsultationAttachmentDto> findMyUploads();

    ConsultationAttachmentDto update(ConsultationAttachmentDto attachmentDto);

    void deleteById(String id);
}
