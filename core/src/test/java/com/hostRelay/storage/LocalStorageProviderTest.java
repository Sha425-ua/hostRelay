package com.hostRelay.storage;

import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.assertj.core.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class LocalStorageProviderTest {

    @TempDir
    Path tempDir;

    private LocalStorageProvider storageProvider;

    @BeforeEach
    void setUp() {
        this.storageProvider = new LocalStorageProvider(tempDir.resolve("storage"));
    }

    @Test
    void constructor_WhenRootIsRegularFile_ShouldThrowStorageException() throws IOException {
        Path path = Files.createFile(Path.of(tempDir.toString(), "test.txt"));

        assertThatThrownBy(() -> new LocalStorageProvider(path))
                .isInstanceOf(StorageException.class)
                .hasCauseInstanceOf(IOException.class);
    }

    @Nested
    class resolveKey {

        @ParameterizedTest(name = "{1}")
        @NullAndEmptySource
        @ValueSource(strings = {"  ", "\t"})
        @DisplayName("should throw IllegalArgumentException when key is null or blank")
        void allMethods_WhenKeyIsNullOrBlank_ShouldThrowIllegalArgumentException(String key) throws IOException {
            allMethodsShouldThrowIllegalArgumentsException(key);
        }

        @ParameterizedTest(name = "{1}")
        @ValueSource(strings = {"../secret", "world/../../secret", "/etc/passwd"})
        @DisplayName("should throw IllegalArgumentException when key outside storage")
        void allMethods_WhenKeyOutsideStorage_ShouldThrowException(String key) throws IOException {
            allMethodsShouldThrowIllegalArgumentsException(key);
        }

        @Test
        @DisplayName("should throw IllegalArgumentException when key equals root dir")
        void allMethods_WhenKeyEqualsRootDir_ShouldThrowException() throws IOException {
            Path path = Path.of(tempDir.toString(), "storage");
            allMethodsShouldThrowIllegalArgumentsException(path.toString());
        }

        private void allMethodsShouldThrowIllegalArgumentsException(String key) throws IOException {
            Path path = Files.createFile(tempDir.resolve("test.txt"));

            SoftAssertions.assertSoftly(softly -> {
                softly.assertThatThrownBy(() -> storageProvider.downloadFile(key, path))
                        .isInstanceOf(IllegalArgumentException.class);
                softly.assertThatThrownBy(() -> storageProvider.uploadFile(key, path))
                        .isInstanceOf(IllegalArgumentException.class);
                softly.assertThatThrownBy(() -> storageProvider.exists(key))
                        .isInstanceOf(IllegalArgumentException.class);
                softly.assertThatThrownBy(() -> storageProvider.delete(key))
                        .isInstanceOf(IllegalArgumentException.class);
                softly.assertThatThrownBy(() -> storageProvider.writeBytes(key, new byte[]{1, 2, 3}))
                        .isInstanceOf(IllegalArgumentException.class);
                softly.assertThatThrownBy(() -> storageProvider.readBytes(key))
                        .isInstanceOf(IllegalArgumentException.class);
            });
        }
    }

    @Nested
    @DisplayName("uploadFile")
    class uploadFile {

        @Test
        @DisplayName("should throw IllegalArgumentException when source file is null")
        void whenSourceFileIsNull_ShouldThrowStorageException() {
            assertThatThrownBy(() -> storageProvider.uploadFile("key", null))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        @DisplayName("should throw IllegalArgumentException when source is not regular file")
        void whenSourceIsNotRegularFile_ShouldThrowIllegalArgumentException() {
            Path path = Path.of("dir");

            assertThatThrownBy(() -> storageProvider.uploadFile("key", path))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        @DisplayName("should replace file when it exists")
        void whenFileExistsAndUpload_ShouldReplace() throws IOException {
            Path firstFile = Files.writeString(Paths.get(tempDir.toString(), "firstFile.txt"), "old");
            Path secondFile = Files.writeString(Paths.get(tempDir.toString(), "secondFile.txt"), "new");

            storageProvider.uploadFile("file.txt", firstFile);
            storageProvider.uploadFile("file.txt", secondFile);

            assertThat(Files.readString(tempDir.resolve("storage/file.txt")))
                    .isEqualTo("new");
        }

        @Test
        @DisplayName("should upload file to storage")
        void whenUploadFileToStorage_ShouldUpload() throws IOException {
            Path firstFile = Files.writeString(Paths.get(tempDir.toString(), "firstFile.txt"), "new");

            storageProvider.uploadFile("file.txt", firstFile);

            assertThat(Files.readString(tempDir.resolve("storage/file.txt")))
                    .isEqualTo("new");
        }

        @Test
        @DisplayName("should throw StorageException when regular file with same name exists")
        void creatingDirectoryWhenRegularFileWithSameNameExists_ShouldThrowStorageException() throws IOException {
            Path source = Files.createFile(tempDir.resolve("example.txt"));

            storageProvider.uploadFile("world", source);

            assertThatThrownBy(() -> storageProvider.uploadFile("world/level.dat", source))
                    .isInstanceOf(StorageException.class)
                    .hasCauseInstanceOf(IOException.class);
        }
    }

    @Nested
    class downloadFile {

        @Test
        @DisplayName("should throw IllegalArgumentException when target path is null")
        void whenTargetPathIsNull_ShouldThrowIllegalArgumentException() {
            assertThatThrownBy(() -> storageProvider.downloadFile("world", null))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        void whenSourceFileIsNotRegular_ShouldThrowStorageException() throws IOException {
            Path uploadFile = Files.createFile(tempDir.resolve("example.txt"));
            Path target = Path.of(tempDir.resolve("target.txt").toUri());

            storageProvider.uploadFile("world/underworld", uploadFile);

            assertThatThrownBy(() -> storageProvider.downloadFile("world", target))
                    .isInstanceOf(StorageException.class);
        }

        @Test
        @DisplayName("should download file when it exists in storage")
        void whenFileExistsInStorage_ShouldDownloadContent() throws IOException {
            Path source = Files.writeString(tempDir.resolve("target.txt"), "example");
            Path downloaded = tempDir.resolve("downloaded");

            storageProvider.uploadFile("storage", source);

            storageProvider.downloadFile("storage", downloaded);

            assertThat(Files.readString(downloaded)).isEqualTo("example");
        }

        @Test
        @DisplayName("should replace file when it exists")
        void whenFileAlreadyExistsAndDownload_ShouldReplaceExisting() throws IOException {
            Path source = Files.writeString(tempDir.resolve("target.txt"), "example");
            Path downloaded = Files.writeString(tempDir.resolve("downloaded.txt"), "old");

            storageProvider.uploadFile("storage", source);

            storageProvider.downloadFile("storage", downloaded);

            assertThat(Files.readString(downloaded)).isEqualTo("example");
        }

        @Test
        @DisplayName("should throw StorageException when regular file with same name exists")
        void creatingDirectoryWhenRegularFileWithSameNameExists_ShouldThrowStorageException() throws IOException {
            Path source = Files.createFile(tempDir.resolve("example.txt"));

            storageProvider.uploadFile("storage", source);

            assertThatThrownBy(() -> storageProvider.downloadFile("storage", tempDir.resolve("example.txt/out.txt")))
                    .isInstanceOf(StorageException.class)
                    .hasCauseInstanceOf(IOException.class);
        }

        @Test
        @DisplayName("should skip createDirectories when target parent is null")
        void whenTargetParentIsNull_ShouldSkipCreateDirs() throws IOException {
            Path source = Files.writeString(tempDir.resolve("example.txt"), "exampleText");
            Path target = Path.of(tempDir.toString(), "downloaded.txt");

            storageProvider.uploadFile("storage", source);

            assertThatCode(() -> storageProvider.downloadFile("storage", target))
                    .doesNotThrowAnyException();
            assertThat(Files.readString(target))
                    .isEqualTo("exampleText");
        }
    }

    @Nested
    @DisplayName("exists")
    class exists {

        @Test
        void whenExists_ShouldReturnTrue() throws IOException {
            Path source = Files.createFile(tempDir.resolve("example.txt"));

            storageProvider.uploadFile("storage", source);

            assertThat(storageProvider.exists("storage"))
                    .isTrue();
        }

        @Test
        void whenNotExists_ShouldReturnFalse() {
            assertThat(storageProvider.exists("storage"))
                    .isFalse();
        }
    }

    @Nested
    @DisplayName("delete")
    class delete {

        @Test
        @DisplayName("should delete when file in storage exists")
        void whenFileInStorageExists_ShouldDeleteAndReturnTrue() throws IOException {
            Path source = Files.createFile(tempDir.resolve("example.txt"));

            storageProvider.uploadFile("storage", source);

            SoftAssertions.assertSoftly(softly -> {
                softly.assertThat(storageProvider.exists("storage"))
                        .isTrue();
                softly.assertThat(storageProvider.delete("storage"))
                        .isTrue();
                softly.assertThat(storageProvider.exists("storage"))
                        .isFalse();
            });
        }

        @Test
        @DisplayName("should not delete when file in storage not exists")
        void whenFileIsNotExists_ShouldNotThrowExceptionAndReturnFalse() {
            assertThat(storageProvider.delete("file"))
                    .isFalse();
        }

        @Test
        @DisplayName("should throw StorageException when delete not empty dir")
        void whenDeleteNotEmptyDir_ShouldThrowStorageException() throws IOException {
            Path file = tempDir.resolve("storage/dir/file.txt");
            Files.createDirectories(file.getParent());
            Files.createFile(file);

            assertThatThrownBy(() -> storageProvider.delete("dir"))
                    .isInstanceOf(StorageException.class);
        }

    }

    @Nested
    @DisplayName("writeBytes")
    class writeBytes {

        @Test
        @DisplayName("should throw IllegalArgumentException when data is null")
        void whenDataIsNull_ShouldThrowIllegalArgumentException() {
            assertThatThrownBy(() -> storageProvider.writeBytes("file", null))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        @DisplayName("should write bytes when data is not null and key resolved")
        void whenDataIsNotNullAndKeyResolved_ShouldWriteBytes() throws IOException {
            byte[] data = "exampleText".getBytes();

            storageProvider.writeBytes("file", data);

            assertThat(Files.readAllBytes(tempDir.resolve("storage/file")))
                    .isEqualTo(data);
        }

        @Test
        @DisplayName("should create dirs when key contains dirs")
        void whenKeyContainsDirs_ShouldCreateDirs() throws IOException {
            byte[] data = "exampleText".getBytes();

            storageProvider.writeBytes("firstDir/secondDir/file.txt", data);

            assertThat(Files.readAllBytes(tempDir.resolve("storage/firstDir/secondDir/file.txt")))
                    .isEqualTo(data);
        }

        @Test
        @DisplayName("should throw StorageException when key is a dir")
        void whenKeyIsADir_ShouldThrowStorageException() {
            byte[] data = "exampleText".getBytes();

            storageProvider.writeBytes("dir/file.txt", data);

            assertThatThrownBy(() -> storageProvider.writeBytes("dir", data))
                    .isInstanceOf(StorageException.class)
                    .hasCauseInstanceOf(IOException.class);
        }
    }

    @Nested
    @DisplayName("readBytes")
    class readBytes {

        private final byte[] data = "exampleText".getBytes();

        @Test
        @DisplayName("should throw StorageException when key is a dir")
        void whenTargetIsADir_ShouldThrowStorageException() {
            storageProvider.writeBytes("dir/file.txt", data);

            assertThatThrownBy(() -> storageProvider.readBytes("dir"))
                    .isInstanceOf(StorageException.class);
        }

        @Test
        void whenKeyExistsAndNotEmpty_ShouldReturnBytes() {
            storageProvider.writeBytes("file", data);

            assertThat(storageProvider.readBytes("file"))
                    .isEqualTo(data);
        }
    }

    @Nested
    class list {

        @Test
        @DisplayName("should throw IllegalArgumentException when prefix is null")
        void whenPrefixIsNull_ShouldThrowIllegalArgumentException() {
            assertThatThrownBy(() -> storageProvider.list(null))
                    .isInstanceOf(IllegalArgumentException.class);
        }

        @Test
        @DisplayName("should return empty list when prefix is empty")
        void whenPrefixIsEmpty_ShouldReturnEmptyList() {
            assertThat(storageProvider.list(""))
                    .isEmpty();
        }

        @ParameterizedTest
        @CsvSource(textBlock = """
                '', dir/dir/file3;dir/file2;file1
                dir/, dir/dir/file3;dir/file2
                dir/dir, dir/dir/file3
                """)
        void whenStorageIsNotEmpty_ShouldReturnSortedListOfRegularFiles(String prefix, String expected) throws IOException {
            Path path = Files.createFile(tempDir.resolve("exampleFile"));
            Files.createDirectory(tempDir.resolve("storage/directory"));

            storageProvider.uploadFile("file1", path);
            storageProvider.uploadFile("dir/file2", path);
            storageProvider.uploadFile("dir/dir/file3", path);

            assertThat(storageProvider.list(prefix))
                    .containsExactly(expected.split(";"));
        }

        @Test
        @DisplayName("should throw StorageException when prefix is set on directory")
        void whenPrefixSetOnDirectory_ShouldReturnEmptyList() throws IOException {
            Files.delete(tempDir.resolve("storage"));

            assertThatThrownBy(() -> storageProvider.list("directory"))
                    .isInstanceOf(StorageException.class);
        }
    }
}