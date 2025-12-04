package com.resume.builder;

import com.resume.builder.exceptions.InvalidInputException;
import java.util.List;

/**
 * A simple, clean template for resume rendering.
 */
public class SimpleTemplate extends Template {

    public SimpleTemplate() {
        super("simple", "Simple Template", "Simple layout template", List.of(
                "name", "age", "profession", "educationLevel", "phone", "email"
        ));
    }

    @Override
    public String render(ResumeData data) throws InvalidInputException {
        validateRequiredFields(data);
        StringBuilder sb = new StringBuilder();
        sb.append("=== ").append(getTemplateName()).append(" ===\n\n");
        sb.append("Name: ").append(data.getData("name")).append("\n");
        sb.append("Age: ").append(data.getData("age")).append("\n");
        sb.append("Profession: ").append(data.getData("profession")).append("\n");
        sb.append("Education Level: ").append(data.getData("educationLevel")).append("\n");
        sb.append("City: ").append(data.getData("city")).append("\n");
        sb.append("Phone: ").append(data.getData("phone")).append("\n");
        sb.append("Email: ").append(data.getData("email")).append("\n");
        sb.append("Website: ").append(data.getData("website")).append("\n");
        sb.append("LinkedIn: ").append(data.getData("linkedin")).append("\n\n");

        // Education
        sb.append("Education:\n");
        List<ResumeData.EducationBullet> eduList = data.getEducationList();
        if (eduList.isEmpty()) sb.append(" N/A\n");
        else {
            for (ResumeData.EducationBullet b : eduList) {
                sb.append(" - ").append(b.getSchoolName()).append(" | ")
                        .append(b.getDegree()).append(" | ")
                        .append(b.getFieldOfStudy()).append(" | ")
                        .append(b.getGraduationDate()).append("\n");
            }
        }

        // Additional courses
        List<String> courses = data.getAdditionalCourses();
        if (!courses.isEmpty()) {
            sb.append("\nAdditional Courses: ").append(String.join(", ", data.getAdditionalCourses())).append("\n");
        }

        // Skills
        List<String> skills = data.getSkills();
        if (!skills.isEmpty()) {
            sb.append("\nKey Skills: \n");
            for (String c : data.getSkills()) {
                sb.append(" - ").append(c).append("\n");
            }
        }

        // Experience Summary
        if (data.getExperienceSummary() != null && !data.getExperienceSummary().isBlank()) {
            sb.append("\nExperience Summary:\n").append(data.getExperienceSummary()).append("\n");
        }

        // Custom fields
        if (!data.getCustomFields().isEmpty()) {
            sb.append("\nCustom Fields:\n");
            data.getCustomFields().forEach((k, v) -> sb.append(" ").append(k).append(": ").append(v).append("\n"));
        }

        sb.append("\n=== End of Resume ===");
        return sb.toString();
    }
}