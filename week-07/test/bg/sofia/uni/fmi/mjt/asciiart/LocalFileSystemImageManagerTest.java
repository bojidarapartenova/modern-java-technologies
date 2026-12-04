package bg.sofia.uni.fmi.mjt.asciiart;

import bg.sofia.uni.fmi.mjt.asciiart.filesystem.LocalFileSystemImageManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class LocalFileSystemImageManagerTest {
    private final LocalFileSystemImageManager manager = new LocalFileSystemImageManager();

    @TempDir
    Path tempDir;

    @Test
    void testLoadImageWithNullImageFileThrowsException() {
        assertThrows(IllegalArgumentException.class, ()->manager.loadImage(null));
    }

    @Test
    void testLoadImageWithValidImageFileLoadsImage() throws IOException {
        File imageFile = createImageFile("image.png");

        BufferedImage image = manager.loadImage(imageFile);

        assertNotNull(image);
        assertEquals(10, image.getWidth());
        assertEquals(10, image.getHeight());
    }

    @Test
    void testLoadWithNonExistingFileImageThrowsException() {
        File imageFile = tempDir.resolve("missing.png").toFile();

        assertThrows(IOException.class, ()->manager.loadImage(imageFile));
    }

    @Test
    void testLoadImageWithNullDirectoryThrowsException() {
        assertThrows(IllegalArgumentException.class,
            () -> manager.loadImagesFromDirectory(null));
    }

    @Test
    void testLoadImagesFromDirectoryLoadsAllImages() throws IOException {
        Path directory = Files.createDirectory(tempDir.resolve("images"));

        createImageFile(directory, "first.png");
        createImageFile(directory, "second.png");

        List<BufferedImage> images = manager.loadImagesFromDirectory(directory.toFile());

        assertEquals(2, images.size());
    }

    @Test
    void testLoadImagesFromDirectoryReturnsEmptyListForEmptyDirectory() throws IOException {
        Path directory = Files.createDirectory(tempDir.resolve("empty"));

        List<BufferedImage> images = manager.loadImagesFromDirectory(directory.toFile());

        assertTrue(images.isEmpty());
    }

    @Test
    void testLoadImagesFromDirectoryThrowsExceptionWhenDirectoryDoesNotExist() {
        File directory = tempDir.resolve("missing").toFile();

        assertThrows(IOException.class, () -> manager.loadImagesFromDirectory(directory));
    }

    @Test
    void testLoadImagesFromDirectoryThrowsExceptionWhenPathIsNotDirectory()
        throws IOException {
        File file = tempDir.resolve("file.txt").toFile();
        Files.writeString(file.toPath(), "content");

        assertThrows(IOException.class, () -> manager.loadImagesFromDirectory(file));
    }

    @Test
    void testAsciiArtWithNullAsciiArtThrowsException() {
        File file = tempDir.resolve("output.txt").toFile();

        assertThrows(IllegalArgumentException.class, ()->manager.saveAsciiArt(null, file));
    }

    @Test
    void testAsciiArtWithNullTextFileThrowsException() {
        assertThrows(IllegalArgumentException.class, ()->manager.saveAsciiArt("Ascii Art", null));
    }

    @Test
    void testSaveAsciiArtSavesContentToFile() throws IOException {
        File file = tempDir.resolve("output.txt").toFile();
        String asciiArt = "  @@@\n ###";

        manager.saveAsciiArt(asciiArt, file);

        assertEquals(asciiArt, Files.readString(file.toPath()));
    }

    @Test
    void testSaveAsciiArtUsesUtf8Encoding() throws IOException {
        File file = tempDir.resolve("unicode.txt").toFile();
        String asciiArt = "Текст";

        manager.saveAsciiArt(asciiArt, file);

        assertArrayEquals(
            asciiArt.getBytes(java.nio.charset.StandardCharsets.UTF_8),
            Files.readAllBytes(file.toPath())
        );
    }

    @Test
    void testSaveAsciiArtThrowsExceptionWhenFileAlreadyExists() throws IOException {
        File file = tempDir.resolve("existing.txt").toFile();
        Files.writeString(file.toPath(), "Existing content");

        assertThrows(FileAlreadyExistsException.class, () -> manager.saveAsciiArt("New content", file));
    }

    @Test
    void testSaveAsciiArtThrowsExceptionWhenParentDirectoryDoesNotExist() {
        File file = tempDir.resolve("missing/output.txt").toFile();

        assertThrows(IOException.class, () -> manager.saveAsciiArt("ASCII ART", file));
    }

    private File createImageFile(String fileName) throws IOException {
        return createImageFile(tempDir, fileName);
    }

    private File createImageFile(Path directory, String fileName)
        throws IOException {
        BufferedImage image = new BufferedImage(
            10, 10, BufferedImage.TYPE_INT_RGB);

        File imageFile = directory.resolve(fileName).toFile();
        ImageIO.write(image, "png", imageFile);

        return imageFile;
    }
}
