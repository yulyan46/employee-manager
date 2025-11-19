package com.company.employeeprofile.mapper;

import com.company.employeeprofile.dto.request.FeedbackCreateRequest;
import com.company.employeeprofile.dto.response.FeedbackResponse;
import com.company.employeeprofile.entity.Employee;
import com.company.employeeprofile.entity.Feedback;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.flyway.FlywayAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@EnableAutoConfiguration(exclude = FlywayAutoConfiguration.class)
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb",
    "spring.datasource.driver-class-name=org.h2.Driver"
})
class FeedbackMapperTest {

    @Autowired
    private FeedbackMapper feedbackMapper;

    private Employee fromEmployee;
    private Employee toEmployee;
    private Feedback feedback;

    @BeforeEach
    void setUp() {
        fromEmployee = Employee.builder()
                .id(1L)
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .build();

        toEmployee = Employee.builder()
                .id(2L)
                .firstName("Jane")
                .lastName("Smith")
                .email("jane.smith@example.com")
                .build();

        feedback = Feedback.builder()
                .id(1L)
                .fromEmployee(fromEmployee)
                .toEmployee(toEmployee)
                .message("Great work on the project!")
                .build();
    }

    @Test
    void toResponse_ShouldMapFeedbackToFeedbackResponse() {
        FeedbackResponse response = feedbackMapper.toResponse(feedback);

        assertThat(response).isNotNull();
        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getFromEmployeeId()).isEqualTo(1L);
        assertThat(response.getFromEmployeeName()).isEqualTo("John Doe");
        assertThat(response.getToEmployeeId()).isEqualTo(2L);
        assertThat(response.getToEmployeeName()).isEqualTo("Jane Smith");
        assertThat(response.getMessage()).isEqualTo("Great work on the project!");
    }

    @Test
    void toResponse_ShouldHandleNullFromEmployee() {
        feedback.setFromEmployee(null);

        FeedbackResponse response = feedbackMapper.toResponse(feedback);

        assertThat(response).isNotNull();
        assertThat(response.getFromEmployeeId()).isNull();
        assertThat(response.getFromEmployeeName()).isNull();
        assertThat(response.getToEmployeeId()).isEqualTo(2L);
        assertThat(response.getToEmployeeName()).isEqualTo("Jane Smith");
    }

    @Test
    void toResponse_ShouldHandleNullToEmployee() {
        feedback.setToEmployee(null);

        FeedbackResponse response = feedbackMapper.toResponse(feedback);

        assertThat(response).isNotNull();
        assertThat(response.getToEmployeeId()).isNull();
        assertThat(response.getToEmployeeName()).isNull();
    }

    @Test
    void toEntity_ShouldMapFeedbackCreateRequestToFeedback() {
        FeedbackCreateRequest request = FeedbackCreateRequest.builder()
                .toEmployeeId(2L)
                .message("Excellent collaboration skills")
                .build();

        Feedback entity = feedbackMapper.toEntity(request);

        assertThat(entity).isNotNull();
        assertThat(entity.getMessage()).isEqualTo("Excellent collaboration skills");
        assertThat(entity.getId()).isNull();
        assertThat(entity.getFromEmployee()).isNull();
        assertThat(entity.getToEmployee()).isNull();
    }
}
