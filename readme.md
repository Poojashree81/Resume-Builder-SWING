# ResumeBuilder
A modern Java resume builder application. Easily input your details, select from customizable templates, preview, and export to PDF or DOCX. Features a Swing GUI for visual editing and a console backend for quick CLI use.

# Features
- **User-Friendly GUI**: Swing-based interface with sections for personal info, education, skills, experience, and custom fields.
- **Template System**: 4 professional templates (Modern, Classic, Professional, Simple) with polymorphic rendering.
- **Export Options**: Generate PDF (via iText) or DOCX (via Apache POI) resumes.
- **Validation & OOP**: Encapsulation, inheritance, polymorphism, generics, and custom exceptions for robust data handling.
- **Console Mode**: Interactive CLI flow for non-GUI users.
- **Maven Integration**: Easy build, test, and package with dependencies managed automatically.


# Prerequisites
- **Java 11+** (or 13 as in original POM).
- **Maven 3.9+** for building dependencies.
- No additional setup—iText and POI are handled via Maven.

# Installation & Setup
1. **Clone the Repo**:
<p>git clone https://github.com/yourusername/ResumeBuilder.git</p>
<p>cd ResumeBuilder</p>

2. **Build the Project**:
<p>mvn clean compile</p>

3. **Run the Console App** (Backend):
mvn exec:java -Dexec.mainClass="com.resume.builder.ResumeMakerApp"

4. **Run the GUI App** (Frontend):
mvn exec:java -Dexec.mainClass="com.resume.builder.ResumeBuilderUI"

5. **Build Executable JAR** (Fat JAR with all deps):
mvn clean package
java -jar target/resumebuilder-1.0-SNAPSHOT.jar

# Usage
<h3>Console Mode</h3>
- Enter role and experience years.
- Select a template (suggestions based on role).
- Input details (name, age, education bullets, skills, etc.).
- Preview and edit loop.
- Export to PDF/DOCX.

<h3>GUI Mode</h3>
- Fill sections: Personal Info, Education (add/remove bullets), Skills/Courses, Experience Summary, Custom Fields.
- Select template from dropdown.
- Click **Preview** to see formatted output.
- Click **Export** → Choose file/format (PDF/DOCX) → Save.