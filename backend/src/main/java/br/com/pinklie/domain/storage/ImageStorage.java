package br.com.pinklie.domain.storage;

public interface ImageStorage {

    String store(String originalFilename, String contentType, byte[] content);
}
