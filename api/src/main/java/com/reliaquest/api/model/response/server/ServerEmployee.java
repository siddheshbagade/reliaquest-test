package com.reliaquest.api.model.response.server;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ServerEmployee {
    @NotNull private UUID id;

    @NotBlank
    @JsonProperty("employee_name")
    private String employeeName;

    @NotNull @JsonProperty("employee_salary")
    private Integer employeeSalary;

    @NotNull @JsonProperty("employee_age")
    private Integer employeeAge;

    @NotBlank
    @JsonProperty("employee_title")
    private String employeeTitle;

    @NotBlank
    @JsonProperty("employee_email")
    private String employeeEmail;
}
