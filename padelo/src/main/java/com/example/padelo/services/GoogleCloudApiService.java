package com.example.padelo.services;

import com.example.padelo.dtos.AllBehaviourResponse;
import com.example.padelo.dtos.GenerateAvatarRequest;
import com.example.padelo.entities.Image;
import com.example.padelo.enums.ImageTypeEnum;
import com.example.padelo.repositories.BackgroundRepository;
import com.example.padelo.repositories.ClothingRepository;
import com.example.padelo.repositories.EyeColorRepository;
import com.example.padelo.repositories.HairColorRepository;
import com.example.padelo.repositories.HairStyleRepository;
import com.example.padelo.repositories.ImageRepository;
import com.example.padelo.repositories.RaceRepository;
import com.example.padelo.repositories.SkinColorRepository;
import com.example.padelo.repositories.StyleRepository;
import com.example.padelo.repositories.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.api.client.http.ByteArrayContent;
import com.google.api.client.http.GenericUrl;
import com.google.api.client.http.HttpRequest;
import com.google.api.client.http.HttpRequestInitializer;
import com.google.api.client.http.HttpResponse;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.protobuf.ByteString;

import com.google.auth.oauth2.AccessToken;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class GoogleCloudApiService {

  @Autowired
  GoogleCloudStorageService storageService;

  @Autowired
  EyeColorRepository eyeColorRepository;

  @Autowired
  SkinColorRepository skinColorRepository;

  @Autowired
  ClothingRepository clothingRepository;

  @Autowired
  HairStyleRepository hairStyleRepository;

  @Autowired
  StyleRepository styleRepository;

  @Autowired
  BackgroundRepository backgroundRepository;

  @Autowired
  HairColorRepository hairColorRepository;

  @Autowired
  RaceRepository raceRepository;

  @Autowired
  ImageRepository imageRepository;

  @Autowired
  UserRepository userRepository;

  private static final String CREDENTIALS_PATH = "E:\\Capston\\Google_Key\\padelo-464010-9e218fe048b0.json";
  private static final String API_ENDPOINT = "https://us-central1-aiplatform.googleapis.com/v1/projects/padelo-464010/locations/us-central1/publishers/google/models/imagen-4.0-fast-generate-preview-06-06:predict";
  private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

  // Request body structure
  public static class VertexAIRequest {
    private List<Map<String, String>> instances;
    private Map<String, Integer> parameters;

    public VertexAIRequest(String prompt, int sampleCount) {
      Map<String, String> instance = new HashMap<>();
      instance.put("prompt", prompt);
      this.instances = Collections.singletonList(instance);
      this.parameters = new HashMap<>();
      this.parameters.put("sampleCount", sampleCount);
    }

    public List<Map<String, String>> getInstances() {
      return instances;
    }

    public void setInstances(List<Map<String, String>> instances) {
      this.instances = instances;
    }

    public Map<String, Integer> getParameters() {
      return parameters;
    }

    public void setParameters(Map<String, Integer> parameters) {
      this.parameters = parameters;
    }
  }

  // Response structure
  public static class VertexAIResponse {
    private List<Prediction> predictions;

    public List<Prediction> getPredictions() {
      return predictions;
    }

    public void setPredictions(List<Prediction> predictions) {
      this.predictions = predictions;
    }
  }

  public static class Prediction {
    private String prompt;
    private String mimeType;
    private String bytesBase64Encoded;

    public String getMimeType() {
      return mimeType;
    }

    public void setMimeType(String mimeType) {
      this.mimeType = mimeType;
    }

    public String getBytesBase64Encoded() {
      return bytesBase64Encoded;
    }

    public void setPrompt(String prompt) {
      this.prompt = prompt;
    }

    public String getPrompt() {
      return prompt;
    }

    public void setBytesBase64Encoded(String bytesBase64Encoded) {
      this.bytesBase64Encoded = bytesBase64Encoded;
    }
  }

  public String getAccessToken() throws IOException {
    GoogleCredentials credentials = GoogleCredentials
        .fromStream(new FileInputStream(CREDENTIALS_PATH))
        .createScoped("https://www.googleapis.com/auth/cloud-platform");
    credentials.refreshIfExpired();
    AccessToken accessToken = credentials.getAccessToken();
    return accessToken.getTokenValue();
  }

  public String callVertexAIAndUploadToGCS(String prompt) throws IOException {
    var sampleCount = 1; // Default sample count

    // Get access token
    String accessToken = getAccessToken();

    // Create the request body
    VertexAIRequest requestBody = new VertexAIRequest(prompt, sampleCount);
    String jsonBody = OBJECT_MAPPER.writeValueAsString(requestBody);

    // Initialize HTTP transport
    NetHttpTransport transport = new NetHttpTransport();
    HttpRequestInitializer requestInitializer = request -> request.getHeaders()
        .setAuthorization("Bearer " + accessToken);

    // Build the POST request
    HttpRequest request = transport.createRequestFactory(requestInitializer)
        .buildPostRequest(
            new GenericUrl(API_ENDPOINT),
            ByteArrayContent.fromString("application/json", jsonBody));
    request.getHeaders().setContentType("application/json");

    // Execute the request
    HttpResponse response = request.execute();
    String responseBody = response.parseAsString();

    // Parse the response
    VertexAIResponse vertexResponse = OBJECT_MAPPER.readValue(responseBody, VertexAIResponse.class);

    // Process the Base64 image and upload to GCS
    if (vertexResponse.getPredictions() != null && !vertexResponse.getPredictions().isEmpty()) {
      Prediction prediction = vertexResponse.getPredictions().get(0);
      if ("image/png".equals(prediction.getMimeType())) {
        String base64String = prediction.getBytesBase64Encoded();
        if (base64String != null && !base64String.isEmpty()) {
          // Decode Base64 to bytes
          byte[] imageBytes = Base64.getDecoder().decode(base64String);

          // Convert to ByteString for GoogleCloudStorageService
          ByteString byteString = ByteString.copyFrom(imageBytes);

          // Upload to GCS and get public URL
          String publicUrl = storageService.uploadFileAndGetPublicURL(byteString, "png");
          return publicUrl;
        } else {
          throw new IOException("Error: bytesBase64Encoded is empty or null");
        }
      } else {
        throw new IOException("Error: Expected mimeType image/png, got " + prediction.getMimeType());
      }
    } else {
      throw new IOException("Error: No predictions found in response");
    }
  }

  public String makeAvatar(GenerateAvatarRequest request) throws IOException {
    String prompt = "Create an image with " + request.getImageStyle() + " style of " +
        (request.getRace().toLowerCase().startsWith("a") ? "an " : "a ") + request.getRace() + " " +
        request.getAge() + " years old with gender is" + request.getGender() +
        " with " + request.getSkinColor() + " skin tone, " + request.getEyeColor() +
        " eyes, and " + request.getHairStyle() + " hair style with " + request.getHairColor() +
        " hair color, wearing " + request.getClothingType() +
        ". The avatar should be styled with " + request.getBackground() +
        " background in " + request.getImageStyle() +
        " style. Make image in square format with a resolution of 1024x1024 pixels.";

    String data = callVertexAIAndUploadToGCS(prompt);

    var context = SecurityContextHolder.getContext();
    var userMail = context.getAuthentication().getName();
    var user = userRepository.findByEmail(userMail);

    var images = imageRepository.findByFieldAndUserId(ImageTypeEnum.SECRET_BIO.toString(), user.getId());

    if (images.isPresent()) {
      var urlList = images.get().getUrlList();
      if (urlList.size() >= 5) {
        urlList.remove(0);
      }
      urlList.add(data);
      images.get().setUrlList(urlList);
      imageRepository.save(images.get());
    } else {
      Image image = new Image();
      image.setField(ImageTypeEnum.SECRET_BIO.toString());
      image.setUrlList(List.of(data));
      image.setUserId(user.getId());
      imageRepository.save(image);
    }

    return data;
  }

  public AllBehaviourResponse getAllBehaviours() {
    var races = raceRepository.findAll();
    var skinColors = skinColorRepository.findAll();
    var eyeColors = eyeColorRepository.findAll();
    var hairColor = hairColorRepository.findAll();
    var hairStyle = hairStyleRepository.findAll();
    var backgrounds = backgroundRepository.findAll();
    var styles = styleRepository.findAll();
    var clothings = clothingRepository.findAll();

    AllBehaviourResponse data = new AllBehaviourResponse(skinColors, eyeColors, hairStyle, hairColor, clothings,
        backgrounds, styles, races);

    return data;
  }

}