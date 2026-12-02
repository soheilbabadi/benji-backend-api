package social.benji.benji_backend_api.consultation.story;

import org.junit.jupiter.api.Test;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import social.benji.benji_backend_api.consultation.controller.ConsultationAnswerController;
import social.benji.benji_backend_api.consultation.controller.ConsultationAttachmentController;
import social.benji.benji_backend_api.consultation.controller.ConsultationController;
import social.benji.benji_backend_api.consultation.controller.ConsultationMessageController;
import social.benji.benji_backend_api.consultation.controller.ExpertProfileController;
import social.benji.benji_backend_api.consultation.dto.ExpertProfileDto;

import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Story3IdentityCleanupContractTest {

    @Test
    void consultationEndpointsExposeMeRoutesWithoutIdentityPathVariables() {
        assertHasGetMapping(ConsultationController.class, "findMyOwnerConsultations", "/owner/me");
        assertHasGetMapping(ConsultationController.class, "findMyAssignedExpertConsultations", "/expert/me");
        assertHasGetMapping(ConsultationAnswerController.class, "findMine", "/me");
        assertHasGetMapping(ConsultationAttachmentController.class, "findMyUploads", "/me");
        assertHasGetMapping(ConsultationMessageController.class, "findMyMessagesByConsultationId", "/consultation/{consultationId}/me");
        assertHasGetMapping(ExpertProfileController.class, "findMine", "/me");

        assertNoIdentityPathVariableParams(ConsultationController.class);
        assertNoIdentityPathVariableParams(ConsultationAnswerController.class);
        assertNoIdentityPathVariableParams(ConsultationAttachmentController.class);
        assertNoIdentityPathVariableParams(ConsultationMessageController.class);
        assertNoIdentityPathVariableParams(ExpertProfileController.class);
    }

    @Test
    void expertProfileAdminEndpointsAreRestrictedToAdmin() throws Exception {
        Method adminUpdate = ExpertProfileController.class.getMethod(
                "updateAdminFields", String.class,
                social.benji.benji_backend_api.consultation.domain.valueobject.ExpertVerificationStatus.class,
                Boolean.class);
        Method adminDelete = ExpertProfileController.class.getMethod("deleteById", String.class);

        PreAuthorize updateAuth = adminUpdate.getAnnotation(PreAuthorize.class);
        PreAuthorize deleteAuth = adminDelete.getAnnotation(PreAuthorize.class);
        assertNotNull(updateAuth);
        assertNotNull(deleteAuth);
        assertTrue(updateAuth.value().contains("hasRole('ADMIN')"));
        assertTrue(deleteAuth.value().contains("hasRole('ADMIN')"));
    }

    @Test
    void ownerUpdateEndpointTakesDtoBodyWithoutAdminFieldInputs() throws Exception {
        Method ownerUpdate = ExpertProfileController.class.getMethod(
                "update", String.class, ExpertProfileDto.class);
        Parameter[] params = ownerUpdate.getParameters();
        assertTrue(Arrays.stream(params).anyMatch(p -> p.getType().equals(ExpertProfileDto.class)));
        assertFalse(Arrays.stream(params).anyMatch(p -> p.getName().equalsIgnoreCase("verificationStatus")));
        assertFalse(Arrays.stream(params).anyMatch(p -> p.getName().equalsIgnoreCase("active")));
    }

    private void assertHasGetMapping(Class<?> type, String methodName, String expectedPathSuffix) {
        Method method = Arrays.stream(type.getDeclaredMethods())
                .filter(m -> m.getName().equals(methodName))
                .findFirst()
                .orElseThrow();
        GetMapping mapping = method.getAnnotation(GetMapping.class);
        assertNotNull(mapping);
        List<String> paths = Arrays.asList(mapping.value());
        assertTrue(paths.stream().anyMatch(expectedPathSuffix::equals));
    }

    private void assertNoIdentityPathVariableParams(Class<?> type) {
        for (Method method : type.getDeclaredMethods()) {
            for (Parameter parameter : method.getParameters()) {
                String name = parameter.getName().toLowerCase();
                assertFalse(name.contains("userid"));
                assertFalse(name.contains("ownerid"));
                assertFalse(name.contains("expertid"));
            }
        }
    }
}
