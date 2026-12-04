package bg.sofia.uni.fmi.mjt.asciiart.filesystem;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.NotDirectoryException;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public class LocalFileSystemImageManager implements FileSystemImageManager {
    public LocalFileSystemImageManager() {

    }

    @Override
    public BufferedImage loadImage(File imageFile) throws IOException {
        if (imageFile == null) {
            throw new IllegalArgumentException("Image file cannot be null");
        }

        try {
            BufferedImage image = ImageIO.read(imageFile);

            if (image == null) {
                throw new IOException("Image cannot be null");
            }

            return image;
        } catch (NoSuchFileException e) {
            throw new NoSuchFileException("File not found" + e.getMessage());
        } catch (NotDirectoryException e) {
            throw new NoSuchFileException("Directory not found" + e.getMessage());
        } catch (IOException e) {
            throw new IOException("Fail");
        }
    }

    @Override
    public List<BufferedImage> loadImagesFromDirectory(File imagesDirectory) throws IOException {
        if (imagesDirectory == null) {
            throw new IllegalArgumentException("Images directory cannot be null");
        }

        try {
            if (!imagesDirectory.exists()) {
                throw new NoSuchFileException("No such file exists");
            }

            if (!imagesDirectory.isDirectory()) {
                throw new NotDirectoryException("This is not a directory");
            }

            File[] files = imagesDirectory.listFiles();

            if (files == null) {
                throw new IOException("Files cannot be null");
            }

            List<BufferedImage> imageFiles = new ArrayList<>();
            for (var file: files) {
                imageFiles.add(loadImage(file));
            }
            return imageFiles;
        } catch (IOException e) {
            throw new IOException(e.getMessage());
        }
    }

    @Override
    public void saveAsciiArt(String asciiArt, File textFile) throws IOException {
        if (asciiArt == null) {
            throw new IllegalArgumentException("Ascii art cannot be null");
        }

        if (textFile == null) {
            throw new IllegalArgumentException("File cannot be null");
        }

        try {
            Files.writeString(
                textFile.toPath(),
                asciiArt,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE_NEW
            );
        } catch (FileAlreadyExistsException e) {
            throw new FileAlreadyExistsException("File Already exists");
        } catch (IOException e) {
            throw new IOException(e.getMessage());
        }
    }
}
