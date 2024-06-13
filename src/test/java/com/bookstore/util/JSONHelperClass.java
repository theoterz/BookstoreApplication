package com.bookstore.util;

import com.bookstore.exceptions.ErrorMessages;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.test.web.servlet.MvcResult;

import java.io.UnsupportedEncodingException;

public class JSONHelperClass {

    private JSONHelperClass() {
        throw new IllegalStateException(ErrorMessages.UTIL_CLASS);
    }

    public static String toJson(Object object) {

        try {
            return new ObjectMapper().registerModule(new JavaTimeModule()).writeValueAsString(object);
        } catch (JsonProcessingException exception) {
            throw new RuntimeException(exception);
        }
    }

    public static JSONArray getJSONArray(MvcResult result, String arrayName) {

        try {
            String responseContent = result.getResponse().getContentAsString();
            JSONObject jsonObject = new JSONObject(responseContent);
            return jsonObject.getJSONArray(arrayName);
        } catch (JSONException | UnsupportedEncodingException e) {
            throw new RuntimeException(e);
        }
    }
}
