package com.resume.builder;

import com.resume.builder.exceptions.InvalidInputException;
import java.util.Arrays;

public class ModernTemplate extends Template {

    public ModernTemplate() {
        super("modern", "Modern Template", "Modern layout", Arrays.asList(
                "name", "age", "profession", "educationLevel", "phone"
        ));
    }

    @Override
    public String render(ResumeData data) throws InvalidInputException {
        validateRequiredFields(data);
        StringBuilder sb = new StringBuilder();
        sb.append("=== Modern Resume ===\n");
        sb.append("\n=== Personal Information ===\n");
        sb.append("Name: ").append(data.getData("name")).append("\n");
        sb.append("Age: ").append(data.getData("age")).append("\n");
        sb.append("Profession: ").append(data.getData("profession")).append("\n");
        sb.append("Education Level: ").append(data.getData("educationLevel")).append("\n");
        sb.append("City: ").append(data.getData("city")).append("\n");
        sb.append("Phone: ").append(data.getData("phone")).append("\n");
        sb.append("Email: ").append(data.getData("email")).append("\n");
        sb.append("Website: ").append(data.getData("website")).append("\n");
        sb.append("LinkedIn: ").append(data.getData("linkedin")).append("\n\n");

        sb.append("Education:\n");
        for (ResumeData.EducationBullet b : data.getEducationList()) {
            sb.append(" - ").append(b.toString()).append("\n");
        }

        if (!data.getAdditionalCourses().isEmpty()) {
            sb.append("\nAdditional Courses:\n");
            for (String c : data.getAdditionalCourses()) {
                sb.append(" - ").append(c).append("\n");
            }
        }

        if (!data.getSkills().isEmpty()) {
            sb.append("\nSkills: ").append(String.join(", ", data.getSkills())).append("\n");
        }

        if (data.getExperienceSummary() != null && !data.getExperienceSummary().isBlank()) {
            sb.append("\nExperience Summary:\n").append(data.getExperienceSummary()).append("\n");
        }

        if (!data.getCustomFields().isEmpty()) {
            sb.append("\nCustom Fields:\n");
            data.getCustomFields().forEach((k,v) -> sb.append(k).append(": ").append(v).append("\n"));
        }

        return sb.toString();
    }
}