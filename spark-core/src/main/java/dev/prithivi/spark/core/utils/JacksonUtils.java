package dev.prithivi.spark.core.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.util.Set;

public class JacksonUtils {
  private static final ObjectMapper objectMapper = new ObjectMapper();

  private static final Validator validator =
      Validation.buildDefaultValidatorFactory().getValidator();

  public static <T> T deserialize(String json, Class<T> clazz)
      throws JsonMappingException, JsonProcessingException {
    T obj = objectMapper.readValue(json, clazz);
    validate(obj);
    return obj;
  }

  public static <T> String serialize(T obj) throws JsonProcessingException {
    validate(obj);
    return objectMapper.writeValueAsString(obj);
  }

  private static <T> void validate(T obj) {
    Set<ConstraintViolation<T>> violations = validator.validate(obj);
    if (!violations.isEmpty()) {
      throw new ConstraintViolationException(violations);
    }
  }
}
