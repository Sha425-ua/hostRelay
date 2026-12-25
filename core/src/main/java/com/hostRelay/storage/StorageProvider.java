package com.hostRelay.storage;

import java.nio.file.Path;
import java.util.List;

public interface StorageProvider {

    /**
     * Uploads a file to the storage provider.
     * @param key Identifier for the file in the storage provider.
     * @param source Path to the file to be uploaded.
     */
    void uploadFile(String key, Path source);


    /**
     * Downloads a file from the storage provider.
     * @param key Identifier for the file in the storage provider.
     * @param target Path to the file to be downloaded.
     */
    void downloadFile(String key, Path target);

    /**
     * Checks if a file exists in the storage provider.
     * @param key Identifier for the file in the storage provider.
     * @return True if the file exists, false otherwise.
     */
    boolean exists(String key);

    /**
     * Deletes a file from the storage provider.
     * @param key Identifier for the file in the storage provider.
     * @return True if the file was deleted, false otherwise.
     */
    boolean delete(String key);

    /**
     * Writes bytes to a file in the storage provider.
     * @param key Identifier for the file in the storage provider.
     * @param bytes Bytes to be written to the file.
     */
    void writeBytes(String key, byte[] bytes);

    /**
     * Reads bytes from a file in the storage provider.
     * @param key Identifier for the file in the storage provider.
     * @return Bytes read from the file.
     */
    byte[] readBytes(String key);

    /**
     * Lists files in the storage provider with a given prefix.
     * @param prefix Prefix to filter files by.
     * @return List of file keys that match the prefix.
     */
    List<String> list(String prefix);
}
