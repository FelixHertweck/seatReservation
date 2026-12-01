/*
 * #%L
 * seat-reservation
 * %%
 * Copyright (C) 2025 Felix Hertweck
 * %%
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 * #L%
 */
package de.felixhertweck.seatreservation.sanitization;

import java.util.LinkedHashMap;
import java.util.Map;
import jakarta.inject.Inject;

import static org.junit.jupiter.api.Assertions.assertEquals;

import de.felixhertweck.seatreservation.security.dto.LoginRequestDTO;
import de.felixhertweck.seatreservation.security.dto.RegisterRequestDTO;
import de.felixhertweck.seatreservation.usermanagement.dto.AdminUserUpdateDTO;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

/** Verifies that {@link NoHtmlSanitize} fields keep their raw value for every binding style. */
@QuarkusTest
class NoHtmlSanitizeDeserializationTest {

    private static final String RAW = "p<a>ss&\"word'";

    @Inject ObjectMapper objectMapper;

    @Test
    void setterBasedDto_KeepsAnnotatedFieldsRaw() throws Exception {
        LoginRequestDTO dto =
                objectMapper.readValue(
                        json("username", RAW, "password", RAW), LoginRequestDTO.class);

        assertEquals(RAW, dto.getUsername());
        assertEquals(RAW, dto.getPassword());
    }

    @Test
    void inheritedField_KeepsAnnotatedFieldsRaw() throws Exception {
        RegisterRequestDTO dto =
                objectMapper.readValue(
                        json("email", RAW, "password", RAW), RegisterRequestDTO.class);

        assertEquals(RAW, dto.getEmail());
        assertEquals(RAW, dto.getPassword());
    }

    @Test
    void constructorBasedDto_KeepsAnnotatedFieldsRawAndSanitizesOthers() throws Exception {
        AdminUserUpdateDTO dto =
                objectMapper.readValue(
                        json("password", RAW, "firstname", RAW), AdminUserUpdateDTO.class);

        assertEquals(RAW, dto.getPassword());
        assertEquals(HtmlSanitizerUtils.sanitize(RAW), dto.getFirstname());
    }

    private String json(String... keyValues) {
        Map<String, String> map = new LinkedHashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            map.put(keyValues[i], keyValues[i + 1]);
        }
        return objectMapper.writeValueAsString(map);
    }
}
