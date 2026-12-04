package ca.jackielhx.model;

import ca.jackielhx.model.JobApplication.ApplicationStatus;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class ApplicationStatusConverter implements AttributeConverter<ApplicationStatus, String> {

    @Override
    public String convertToDatabaseColumn(ApplicationStatus status) {
        return status == null ? null : status.name().toLowerCase();
    }

    @Override
    public ApplicationStatus convertToEntityAttribute(String value) {
        return value == null ? null : ApplicationStatus.valueOf(value.toUpperCase());
    }
}
