package utils;
import com.jayway.jsonpath.JsonPath;
import org.json.simple.JSONObject;

import java.io.FileReader;

public class jsonReader {

    private final String jsonFilePath="src/test/java/testdata/";
    String jsonReader;
    String jsonFileName;
    public jsonReader(String jsonFileName) {
        this.jsonFileName = jsonFileName;
        try {
            JSONObject data = (JSONObject) new org.json.simple.parser.JSONParser().parse(new FileReader(jsonFilePath+jsonFileName+".json"));
            jsonReader = data.toJSONString();

        } catch (Exception e) {
            System.out.println("Error reading JSON file: " + e.getMessage());
        }
    }
    public String getJsonReader(String jsonPath) {
        try {
            return JsonPath.read(jsonReader, jsonPath);
        } catch (Exception e) {
            System.out.println("Error getting JSON reader: " + e.getMessage());
            return null;
        }
    }
}
