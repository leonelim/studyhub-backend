package ru.sdevo09.studyhub_backend.controller.doc;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import ru.sdevo09.studyhub_backend.dto.CreateScheduleEntryDto;
import ru.sdevo09.studyhub_backend.dto.CreateUserDto;

@Tag(name = "Admin")
public interface AdminDoc {
    @Operation(summary = "Create a user",
            description = "Requires ADMIN. Provide birthDate for every user and groupId for STUDENT or STUDENT_LEADER. The enrollment year is stored on the group.")
    @ApiResponse(responseCode = "201", description = "Returns the created user ID")
    @ApiResponse(responseCode = "403", description = "Administrator role required", content = @Content)
    @ApiResponse(responseCode = "409", description = "Email already exists or a database constraint was violated", content = @Content)
    int createUser(@RequestBody(required = true, content = @Content(mediaType = "application/json",
            schema = @Schema(implementation = CreateUserDto.class), examples = {
            @ExampleObject(name = "Student leader", value = """
                    {"email":"leader@example.com","password":"example-password","name":"Ivan",
                     "surname":"Petrov","role":"STUDENT_LEADER","groupId":1,"birthDate":"2007-04-12"}
                    """),
            @ExampleObject(name = "Teacher", value = """
                    {"email":"teacher@example.com","password":"example-password","name":"Anna",
                     "surname":"Smirnova","role":"TEACHER","faculty":"IT","birthDate":"1985-06-15"}
                    """)
    })) CreateUserDto user);

    @Operation(summary = "Create a schedule entry",
            description = "Requires ADMIN. Use teachers.teacher_id for teacherId. The end time must be after the start time.")
    @ApiResponse(responseCode = "201", description = "Returns the created schedule entry ID")
    @ApiResponse(responseCode = "400", description = "Invalid schedule entry", content = @Content)
    @ApiResponse(responseCode = "403", description = "Administrator role required", content = @Content)
    int createScheduleEntry(@RequestBody(required = true, content = @Content(mediaType = "application/json",
            schema = @Schema(implementation = CreateScheduleEntryDto.class),
            examples = @ExampleObject(name = "Practice", value = """
                    {"groupId":1,"subjectId":3,"teacherId":1,"start":"10:20","end":"12:05",
                     "lessonType":"PRACTICE","room":"1-488","subgroup":1,"date":"2026-12-15"}
                    """))) CreateScheduleEntryDto entry);
}
