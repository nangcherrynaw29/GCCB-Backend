package be.kdg.gc2bbackend.shared.application;

import java.io.InputStream;

public interface StorageService {
    String upload(String blobName, InputStream data, long size, String contentType);
}
