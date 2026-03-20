package be.kdg.programming5.project5.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.web.multipart.MultipartFile;

public class ImageValidator implements ConstraintValidator<ValidImage, MultipartFile> {

    private boolean optional;

    @Override
    public void initialize(ValidImage annotation) {
        this.optional = annotation.optional();
    }

    @Override
    public boolean isValid(MultipartFile file, ConstraintValidatorContext context) {
        if (file == null || file.isEmpty()) {
            return optional;
        }
        String contentType = file.getContentType();
        if (contentType == null) return false;
        return contentType.startsWith("image/");
    }
}
