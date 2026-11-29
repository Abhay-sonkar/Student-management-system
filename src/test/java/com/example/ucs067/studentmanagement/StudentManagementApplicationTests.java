package com.example.ucs067.studentmanagement;

import com.example.ucs067.studentmanagement.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class StudentManagementApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StudentRepository studentRepository;

    @BeforeEach
    void cleanDatabase() {
        studentRepository.deleteAll();
    }

    @Test
    void contextLoads() {
    }

    @Test
    void helloEndpointIsPublic() throws Exception {
        mockMvc.perform(get("/hello"))
                .andExpect(status().isOk())
                .andExpect(content().string("Hello, Spring Boot!"));
    }

    @Test
    void studentsRequireAuthentication() throws Exception {
        mockMvc.perform(get("/students"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void wrongPasswordIsRejected() throws Exception {
        mockMvc.perform(get("/students").with(httpBasic("admin", "wrong123")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void invalidStudentDataReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/students")
                        .with(httpBasic("admin", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\",\"email\":\"not-an-email\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.name").value("Student name is required"))
                .andExpect(jsonPath("$.email").value("Please provide a valid email address"));

        assertEquals(0, studentRepository.count());
    }

    @Test
    void createReadUpdateDeleteStudent() throws Exception {
        mockMvc.perform(post("/students")
                        .with(httpBasic("admin", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Karan Verma\",\"email\":\"karan@example.com\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Karan Verma"));

        int id = studentRepository.findByEmail("karan@example.com").get(0).getId();

        mockMvc.perform(put("/students/{id}", id)
                        .with(httpBasic("admin", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Karan Sharma\",\"email\":\"karan.sharma@example.com\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/students/{id}", id).with(httpBasic("admin", "admin123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Karan Sharma"));

        mockMvc.perform(delete("/students/{id}", id).with(httpBasic("admin", "admin123")))
                .andExpect(status().isOk());

        mockMvc.perform(get("/students/{id}", id).with(httpBasic("admin", "admin123")))
                .andExpect(status().isNotFound());
    }

    @Test
    void postIgnoresClientSuppliedId() throws Exception {
        Student existing = studentRepository.save(new Student("Rahul", "rahul@example.com"));

        mockMvc.perform(post("/students")
                        .with(httpBasic("admin", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":" + existing.getId()
                                + ",\"name\":\"Priya\",\"email\":\"priya@example.com\"}"))
                .andExpect(status().isOk());

        assertEquals(2, studentRepository.count());
        assertEquals("Rahul", studentRepository.findById(existing.getId()).orElseThrow().getName());
    }

    @Test
    void courseIsLinkedToStudent() throws Exception {
        Student student = studentRepository.save(new Student("Rahul", "rahul@example.com"));

        mockMvc.perform(post("/students/{id}/courses", student.getId())
                        .with(httpBasic("admin", "admin123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"courseName\":\"Enterprise Java\",\"credits\":4}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/students/{id}", student.getId())
                        .with(httpBasic("admin", "admin123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.courses[0].courseName").value("Enterprise Java"));
    }
}
