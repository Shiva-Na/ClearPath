package com.clearpath.dto.response;

import com.clearpath.entity.PassProbabilityLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PassProbabilityResponse {

    private Double probability;

    private PassProbabilityLevel probabilityLevel;

    private String reason;
}
