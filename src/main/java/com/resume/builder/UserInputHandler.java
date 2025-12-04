package com.resume.builder;

import com.resume.builder.exceptions.*;
import java.util.*;

public class UserInputHandler {
    private final TemplateManager templateManager;
    private final ResumeData resumeData;
    private final ExportService exportService;
    private final Scanner scanner = new Scanner(System.in);

    // Known standard fields for update checking
    private final Set<String> standardFields = Set.of(
        "name", "age", "role", "experience", "skills", "educationlevel", 
        "profession", "city", "phone", "email", "website", "linkedin", "experiencesummary"
    );

    public UserInputHandler(TemplateManager tm, ResumeData rd, ExportService es) {
        this.templateManager = tm;
        this.resumeData = rd;
        this.exportService = es;
    }

    public void runInteractiveFlow() throws TemplateNotFoundException, InvalidInputException, ExportFormatException {
        askRoleAndExperience();
        handleTemplateSelection();
        promptForFieldData();
        requestPreviewAndEditLoop();
        chooseExportFormatAndExport();
    }

    // --- Role & Experience ---
    public void askRoleAndExperience() {
        // Role with validation (now mandatory)
        promptRole();
        
        // Years of experience with validation
        promptYearsOfExperience();
    }
    
    private void promptRole() {
        String role;
        while (true) {
            System.out.print("Enter your role*: ");
            role = scanner.nextLine().trim();
            if (role.isBlank()) {
                System.out.println("Error: Role is required.");
                continue;
            }
            resumeData.setRole(role);
            break;
        }
    }
    
    private void promptYearsOfExperience() {
        while (true) {
            try {
                System.out.print("Enter years of experience: ");
                String input = scanner.nextLine().trim();
                if (input.isBlank()) {
                    throw new InvalidInputException("Years of experience is required.");
                }
                int years = Integer.parseInt(input);
                if (years < 0) {
                    throw new InvalidInputException("Years of experience cannot be negative.");
                }
                resumeData.setExperience(String.valueOf(years));
                break;
            } catch (NumberFormatException e) {
                System.out.println("Error: Invalid input. Please enter a valid number.");
            } catch (InvalidInputException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    // --- Template selection ---
    public void handleTemplateSelection() throws TemplateNotFoundException {
        int yearsExp = Integer.parseInt(resumeData.getExperience());
        List<Template> suggestions = templateManager.suggestTemplates(resumeData.getRole(), yearsExp);
        boolean chosen = false;
        while (!chosen) {
            System.out.println("\nPlease choose a template from suggestions or view all templates:");
            for (int i = 0; i < suggestions.size(); i++)
                System.out.printf("%d. %s\n", i + 1, suggestions.get(i).getTemplateName());
            System.out.printf("%d. View all templates\n", suggestions.size() + 1);
            int pick = -1;
            try { pick = Integer.parseInt(scanner.nextLine().trim()); } catch (Exception e) {}
            if (pick == suggestions.size() + 1) { // User chose "View all templates"
                List<Template> all = templateManager.getAllTemplates();
                System.out.println("\nAll available templates:");
                for (int i = 0; i < all.size(); i++)
                    System.out.printf("%d. %s\n", i + 1, all.get(i).getTemplateName());
                boolean validPick = false;
                while (!validPick) {
                    System.out.print("\nChoose template number from the list above: ");
                    try {
                        pick = Integer.parseInt(scanner.nextLine().trim());
                        if (pick >= 1 && pick <= all.size()) {
                            resumeData.setSelectedTemplate(all.get(pick - 1));
                            chosen = true;
                            validPick = true;
                        } else {
                            System.out.println("Invalid number, try again.");
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Enter a valid number.");
                    }
                }
            } else if (pick >= 1 && pick <= suggestions.size()) {
                resumeData.setSelectedTemplate(suggestions.get(pick - 1));
                chosen = true;
            } else {
                System.out.println("Invalid selection, try again.");
            }
        }
        System.out.println("Selected template: " + resumeData.getSelectedTemplate().getTemplateName());
    }

    // --- Prompt for fields including education bullets ---
    public void promptForFieldData() {
        System.out.println("\nEnter your details (mandatory fields marked *)");
        resumeData.setName(promptMandatory("Name*"));
        
        // Age with validation
        promptAge();
        
        String prof = promptOptional("Profession");
        resumeData.setProfession(prof.isBlank() ? resumeData.getRole() : prof);
        resumeData.setEducationLevel(promptMandatory("Education Level*"));
        resumeData.setCity(promptOptional("City"));
        resumeData.setPhone(promptPhone());
        resumeData.setEmail(promptMandatory("Email*"));
        resumeData.setWebsite(promptWebsite());
        resumeData.setLinkedin(promptOptional("LinkedIn"));

        // Education
        boolean more = true;
        while (more) {
            System.out.println("\nEnter education bullet:");
            String school = promptMandatory("School name");
            String degree = promptMandatory("Degree");
            String studyField = promptMandatory("Field of study");
            String grad = promptMandatory("Graduation date");
            resumeData.addEducationBullet(new ResumeData.EducationBullet(school, degree, studyField, grad));
            System.out.print("Do you want to add more education? (y/n): ");
            more = scanner.nextLine().trim().equalsIgnoreCase("y");
        }

        // Additional courses
        System.out.print("\nAdditional courses (comma-separated, optional): ");
        resumeData.setAdditionalCoursesFromCommaSeparated(scanner.nextLine().trim());

        // Skills
        List<String> suggestedSkills = templateManager.suggestSkillsForRole(resumeData.getRole());
        System.out.println("\nSuggested skills for " + resumeData.getRole() + ": " + suggestedSkills);
        System.out.print("Enter skills (comma-separated): ");
        resumeData.setSkillsFromCommaSeparated(scanner.nextLine().trim());

        // Separate fields: Experience and Summary (both optional)
        System.out.println("\nTalk about your experience (optional, press Enter to skip):");
        String exp = scanner.nextLine().trim();
        resumeData.setExperienceSummary(exp.isBlank() ? null : exp);
        System.out.println("\nWrite a personal summary (optional, press Enter to skip):");
        String sum = scanner.nextLine().trim();
        resumeData.addCustomField("summary", sum.isBlank() ? null : sum);
    }
    
    private void promptAge() {
        while (true) {
            try {
                System.out.print("Age*: ");
                String input = scanner.nextLine().trim();
                if (input.isBlank()) {
                    throw new InvalidInputException("Age is required.");
                }
                int ageVal = Integer.parseInt(input);
                if (ageVal < 0 || ageVal > 150) {
                    throw new InvalidInputException("Age must be between 0 and 150.");
                }
                resumeData.setAge(ageVal);
                break;
            } catch (NumberFormatException e) {
                System.out.println("Error: Invalid input. Please enter a valid number.");
            } catch (InvalidInputException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
    
    private String promptPhone() {
        while (true) {
            try {
                System.out.print("Phone*: ");
                String phone = scanner.nextLine().trim();
                if (phone.isBlank()) {
                    throw new InvalidInputException("Phone is required.");
                }
                if (!phone.matches("\\d{10}")) {
                    throw new InvalidInputException("Phone must be exactly 10 digits.");
                }
                return phone;
            } catch (InvalidInputException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
    
    private String promptWebsite() {
        while (true) {
            try {
                System.out.print("Website (must end with .com or .in): ");
                String website = scanner.nextLine().trim();
                if (website.isBlank()) {
                    return website;  // Empty is allowed
                }
                if (!website.endsWith(".com") && !website.endsWith(".in")) {
                    throw new InvalidInputException("Website must end with .com or .in.");
                }
                return website;
            } catch (InvalidInputException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private String promptMandatory(String field) {
        String val = "";
        while (val.isBlank()) { 
            System.out.print(field + ": "); 
            val = scanner.nextLine().trim(); 
        }
        return val;
    }

    private String promptOptional(String field) { 
        System.out.print(field + ": "); 
        return scanner.nextLine().trim(); 
    }

    // --- Preview & edit ---
    public void requestPreviewAndEditLoop() throws InvalidInputException, TemplateNotFoundException {
        boolean done = false;
        while (!done) {
            Template template = resumeData.getSelectedTemplate();
            if (template == null) throw new InvalidInputException("No template selected.");
            System.out.println("\n=== Resume Preview ===");
            System.out.println(template.render(resumeData));
            System.out.println("=== End Preview ===\n");
            System.out.print("Do you want to (e)dit fields, (c)hange template, or (p)roceed to export? (e/c/p): ");
            String choice = scanner.nextLine().trim().toLowerCase();
            switch (choice) {
                case "e": processEditing(); break;
                case "c": handleTemplateSelection(); break;
                case "p": done = true; break;
                default: System.out.println("Please choose e, c, or p.");
            }
        }
    }

    public void processEditing() {
        System.out.println("Which field to edit? (name, age, contactinfo, education, skills, experiencesummary, custom)");
        String field = scanner.nextLine().trim().toLowerCase();
        switch (field) {
            case "name":
                resumeData.setName(promptMandatory("New name"));
                break;
            case "age":
                // Age validation loop
                promptAge();  // Reuse the validated prompt
                break;
            case "contactinfo":
                System.out.print("Edit phone (p) or email (e)? ");
                String c = scanner.nextLine().trim().toLowerCase();
                if (c.equals("p")) {
                    resumeData.setPhone(promptPhone());
                } else if (c.equals("e")) {
                    resumeData.setEmail(promptMandatory("New email"));
                } else {
                    System.out.println("Invalid choice.");
                }
                break;
            case "education":
                System.out.println("Current education entries:");
                List<ResumeData.EducationBullet> eduList = resumeData.getEducationList();
                for (int i = 0; i < eduList.size(); i++) {
                    System.out.println((i + 1) + ". " + eduList.get(i).toString());
                }
                System.out.print("Add (a), Remove (r <number>), or Back (b): ");
                String edChoice = scanner.nextLine().trim().toLowerCase();
                if (edChoice.equals("a")) {
                    String school = promptMandatory("School name");
                    String degree = promptMandatory("Degree");
                    String studyField = promptMandatory("Field of study");
                    String grad = promptMandatory("Graduation date");
                    resumeData.addEducationBullet(new ResumeData.EducationBullet(school, degree, studyField, grad));
                } else if (edChoice.startsWith("r ")) {
                    try {
                        int idx = Integer.parseInt(edChoice.substring(2).trim()) - 1;
                        if (idx >= 0 && idx < eduList.size()) {
                            resumeData.removeEducationBullet(idx);
                        } else {
                            System.out.println("Invalid index.");
                        }
                    } catch (Exception e) {
                        System.out.println("Invalid input.");
                    }
                }
                break;
            case "skills":
                System.out.print("Enter comma-separated skills: ");
                resumeData.setSkillsFromCommaSeparated(scanner.nextLine().trim());
                break;
            case "experiencesummary":
                System.out.print("Enter new experience summary: ");
                resumeData.setExperienceSummary(scanner.nextLine().trim());
                break;
            case "custom":
                System.out.println("Current custom fields: " + resumeData.getCustomFields());
                System.out.print("Add or remove? (a/r): ");
                String ar = scanner.nextLine().trim().toLowerCase();
                if (ar.equals("a")) {
                    System.out.print("Field name: "); 
                    String fn = scanner.nextLine().trim().toLowerCase();  // Normalize to lower
                    if (fn.isBlank()) {
                        System.out.println("Field name cannot be blank.");
                        break;
                    }
                    String fv = scanner.nextLine().trim();
                    // Check if it's a standard field
                    if (standardFields.contains(fn)) {
                        System.out.println("Updating standard field '" + fn + "'.");
                        resumeData.updateData(fn, fv);
                    } else {
                        // Check if custom field exists
                        boolean exists = resumeData.getCustomFields().containsKey(fn);
                        if (exists) {
                            System.out.println("Updating existing custom field '" + fn + "'.");
                        } else {
                            System.out.println("Adding new custom field '" + fn + "'.");
                        }
                        resumeData.addCustomField(fn, fv);
                    }
                } else if (ar.equals("r")) {
                    System.out.print("Field name to remove: "); 
                    resumeData.removeCustomField(scanner.nextLine().trim().toLowerCase());
                }
                break;
            default: 
                System.out.println("Unknown field.");
        }
    }

    public void chooseExportFormatAndExport() throws ExportFormatException {
        System.out.print("Choose export format (pdf/docx): "); 
        String format = scanner.nextLine().trim().toLowerCase();
        System.out.print("Enter file name (without extension): "); 
        String fname = scanner.nextLine().trim();
        if (fname.isBlank()) fname = "resume_output";
        exportService.export(resumeData, resumeData.getSelectedTemplate(), format, fname);
    }
}