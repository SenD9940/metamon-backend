package com.orinan.api.common.security.writer;

import com.orinan.api.common.api.Api;
import com.orinan.api.common.code.CodeIfs;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Component
public class SecurityResponseWriter {

    private final JsonMapper objectMapper;

    public SecurityResponseWriter(JsonMapper jsonMapper) {
        this.objectMapper = jsonMapper.rebuild()
                .propertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE)
                .build();
    }

    public <T> void writeSuccess(
            HttpServletResponse response,
            T body
    ) throws IOException {

        write(
                response,
                HttpServletResponse.SC_OK,
                Api.OK(body)
        );
    }

    public void writeError(
            HttpServletResponse response,
            int httpStatus,
            CodeIfs code,
            String description
    ) throws IOException {

        write(
                response,
                httpStatus,
                Api.ERROR(code, description)
        );
    }

    private void write(
            HttpServletResponse response,
            int httpStatus,
            Api<?> body
    ) throws IOException {

        String json = objectMapper.writeValueAsString(body);

        response.setStatus(httpStatus);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(json);
    }
}