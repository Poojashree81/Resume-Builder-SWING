package com.resume.builder;

import com.resume.builder.exceptions.TemplateNotFoundException;
import java.util.*;
import java.util.function.Predicate;

/**
 * Manages all resume templates and provides suggestions based on role & experience.
 */
public class TemplateManager {
    private final DataStore<Template> templates = new DataStore<>();

    public TemplateManager() {
        // Add all 4 concrete template instances
        templates.add(new ModernTemplate());
        templates.add(new ClassicTemplate());
        templates.add(new ProfessionalTemplate());
        templates.add(new SimpleTemplate());
    }

    /**
     * Suggest templates based on role and experience.
     * Dynamically suggests based on experience years.
     */
    public List<Template> suggestTemplates(String role, int yearsExp) {
        if (yearsExp > 5) {
            Predicate<Template> professionalOrModern = t -> 
                t.getTemplateName().equalsIgnoreCase("Professional Template") || 
                t.getTemplateName().equalsIgnoreCase("Modern Template");
            return templates.findAll(professionalOrModern);
        } else {
            Predicate<Template> simpleOrClassic = t -> 
                t.getTemplateName().equalsIgnoreCase("Simple Template") || 
                t.getTemplateName().equalsIgnoreCase("Classic Template");
            return templates.findAll(simpleOrClassic);
        }
    }

    /** Return all templates */
    public List<Template> getAllTemplates() {
        return templates.getAll();
    }

    /**
     * Suggest skills based on role.
     */
    public List<String> suggestSkillsForRole(String role) {
        Map<String, List<String>> roleSkills = new HashMap<>();
        roleSkills.put("Student", Arrays.asList("Communication", "Teamwork"));
        roleSkills.put("Software Engineer", Arrays.asList("Java", "Spring", "SQL"));
        roleSkills.put("Designer", Arrays.asList("Photoshop", "Illustrator", "Figma"));
        roleSkills.put("Data Scientist", Arrays.asList("Python", "Machine Learning", "Statistics"));
        return roleSkills.getOrDefault(role, new ArrayList<>());
    }

    /** Default required fields for input */
    public List<String> getDefaultRequiredFields() {
        return Arrays.asList("name", "age", "profession", "educationLevel", "phone", "email");
    }

    /**
     * Get template by name
     */
    public Template getTemplateByName(String name) throws TemplateNotFoundException {
        Optional<Template> found = templates.find(t -> t.getTemplateName().equalsIgnoreCase(name));
        if (found.isPresent()) {
            return found.get();
        }
        throw new TemplateNotFoundException("Template not found: " + name);
    }
}