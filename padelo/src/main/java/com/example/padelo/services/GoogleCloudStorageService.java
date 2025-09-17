package com.example.padelo.services;

import com.google.cloud.storage.BlobId;
import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.StorageOptions;
import com.google.protobuf.ByteString;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Random;

@Service
public class GoogleCloudStorageService {

  private final Storage storage = StorageOptions.getDefaultInstance().getService();
  private final String bucketName = "padelo-avatar";

  public String uploadFile(MultipartFile file) throws IOException {
    String blobName = file.getOriginalFilename();
    // Determine content type based on file extension
    String contentType = getImageContentType(blobName);

    BlobInfo blobInfo = BlobInfo.newBuilder(bucketName, blobName)
        .setContentType(contentType)
        .build();
    storage.create(blobInfo, file.getBytes());

    return String.format("https://storage.googleapis.com/%s/%s", bucketName, blobName);
  }

  public String uploadFileAndGetPublicURL(ByteString inputStream, String fileExtension) throws IOException {
    String fileName = getRandomName(fileExtension);
    String contentType = getImageContentType(fileName);

    BlobInfo blobInfo = BlobInfo.newBuilder(bucketName, fileName)
        .setContentType(contentType)
        .build();

    // Upload the file
    storage.create(blobInfo, inputStream.toByteArray());
    return String.format("https://storage.googleapis.com/%s/%s", bucketName, fileName);
  }

  private String getImageContentType(String fileName) {
    String extension = fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
    switch (extension) {
      case "png":
        return "image/png";
      case "jpg":
      case "jpeg":
        return "image/jpeg";
      case "gif":
        return "image/gif";
      case "bmp":
        return "image/bmp";
      default:
        return "image/*";
    }
  }

  public static String generateRandomDigits(int length) {
    Random random = new Random();
    StringBuilder sb = new StringBuilder(length);

    for (int i = 0; i < length; i++) {
      int digit = random.nextInt(10);
      sb.append(digit);
    }

    return sb.toString();
  }

  public static String getRandomName(String fileExtension) {
    return generateRandomDigits(10) + "." + fileExtension.toLowerCase();
  }

  public String uploadFileWithCustomName(MultipartFile file, String customFileName) throws IOException {
    // Your existing upload logic but use customFileName instead of original
    // filename
    BlobId blobId = BlobId.of(bucketName, customFileName);
    BlobInfo blobInfo = BlobInfo.newBuilder(blobId)
        .setContentType(file.getContentType())
        .build();

    storage.create(blobInfo, file.getBytes());

    return String.format("https://storage.googleapis.com/%s/%s", bucketName, customFileName);
  }
}