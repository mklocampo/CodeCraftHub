package com.example.CodeCraftHub.service;

import com.example.CodeCraftHub.model.Course;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.core.JacksonException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.io.File;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class CourseService {

    private final ObjectMapper objectMapper;
    private final File storageFile = new File("courses.json");

    // Spring Boot automatically injects a configured ObjectMapper (with JavaTimeModule enabled)
    public CourseService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
        initializeStorageFile();
    }

    // Creates courses.json with an empty array [] if it does not exist yet
    private void initializeStorageFile() {
        try {
            if (!storageFile.exists()) {
                objectMapper.writerWithDefaultPrettyPrinter().writeValue(storageFile, new ArrayList<Course>());
            }
        } catch (JacksonException e) {
            throw new ResponseStatusException(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Failed to initialize courses.json file: " + e.getMessage()
            );
        }
    }

    // Helper method to read all courses from courses.json
    private List<Course> readCoursesFromFile() {
        try {
            if (!storageFile.exists() || storageFile.length() == 0) {
                return new ArrayList<>();
            }
            return objectMapper.readValue(storageFile, new TypeReference<List<Course>>() {});
        } catch (JacksonException e) {
            throw new ResponseStatusException(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Error reading data from courses.json: " + e.getMessage()
            );
        }
    }

    // Helper method to write the full list of courses back to courses.json
    private void writeCoursesToFile(List<Course> courses) {
        try {
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(storageFile, courses);
        } catch (JacksonException e) {
            throw new ResponseStatusException(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Error saving data to courses.json: " + e.getMessage()
            );
        }
    }

    // GET all courses
    public synchronized List<Course> getAllCourses() {
        return readCoursesFromFile();
    }

    // GET a single course by ID
    public synchronized Course getCourseById(Long id) {
        return readCoursesFromFile().stream()
                .filter(course -> course.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Course not found with ID: " + id
                ));
    }

    // POST (Create) a new course
    public synchronized Course createCourse(Course newCourse) {
        List<Course> courses = readCoursesFromFile();

        // Auto-generate ID starting from 1 (finds highest existing ID and adds 1)
       long nextId = courses.stream()
            .filter(c -> c.getId() != null)
            .mapToLong(Course::getId)
            .max()
            .orElse(0L) + 1;

        newCourse.setId(nextId);
        newCourse.setCreatedAt(LocalDateTime.now());

        courses.add(newCourse);
        writeCoursesToFile(courses);

        return newCourse;
    }

    // PUT (Update) an existing course
    public synchronized Course updateCourse(Long id, Course updatedDetails) {
        List<Course> courses = readCoursesFromFile();

        for (Course existingCourse : courses) {
            if (existingCourse.getId().equals(id)) {
                existingCourse.setName(updatedDetails.getName());
                existingCourse.setDescription(updatedDetails.getDescription());
                existingCourse.setTargetDate(updatedDetails.getTargetDate());
                existingCourse.setStatus(updatedDetails.getStatus());
                // Note: id and createdAt remain unchanged

                writeCoursesToFile(courses);
                return existingCourse;
            }
        }

        throw new ResponseStatusException(
            HttpStatus.NOT_FOUND,
            "Cannot update. Course not found with ID: " + id
        );
    }

    // DELETE a course by ID
    public synchronized void deleteCourse(Long id) {
        List<Course> courses = readCoursesFromFile();

        boolean removed = courses.removeIf(course -> course.getId().equals(id));

        if (!removed) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Cannot delete. Course not found with ID: " + id
            );
        }

        writeCoursesToFile(courses);
    }
}
