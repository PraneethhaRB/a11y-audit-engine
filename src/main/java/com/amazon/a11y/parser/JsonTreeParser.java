package com.amazon.a11y.parser;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import com.amazon.a11y.Model.AccessibilityNode;
import com.amazon.a11y.exception.TreeParseException;
import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;



public class JsonTreeParser {
    private final ObjectMapper objectMapper;
   public JsonTreeParser()
   {
    this.objectMapper= new ObjectMapper().configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
   }
   public AccessibilityNode parse(String json)
   {
    if(json==null || json.isBlank())
    {
        throw new TreeParseException("Input JSON string is null or empty");
    }
    try
    {
       return objectMapper.readValue(json, AccessibilityNode.class);
    }
    catch(JsonProcessingException | IllegalArgumentException e)
    {
    throw new TreeParseException("Failed to parse AccessibilityNode tree from JSON: " + e.getMessage(), e);
    }
   }
   public AccessibilityNode parseFile(Path file)
   {
    if(file==null)
    {
        throw new TreeParseException("File path cannot be null");
    }
    try
    {
        String content = Files.readString(file); //stores whole file in one string
        return parse(content);
    }
    catch(IOException e)
    {
        throw new TreeParseException("Failed to read file: " + file, e); //ioexception is occurred when something fails while reading or writing to soemthing
    }
   }
}
