package com.bookstore.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class JSONHelperClass {

  private static final ObjectMapper mapper =
      new ObjectMapper().registerModule(new JavaTimeModule());

  public static String toJson(Object object) {

    try {
      return mapper.writeValueAsString(object);
    } catch (JsonProcessingException exception) {
      throw new RuntimeException(exception);
    }
  }

  public static Object getJSONObject(String jsonString, Class<?> objectType) {
    try {
      return mapper.readValue(jsonString, objectType);
    } catch (JsonProcessingException e) {
      throw new RuntimeException(e);
    }
  }
}
