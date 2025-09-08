package dev.rama.compresss.controller;

import net.coobird.thumbnailator.Thumbnails;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.Files;

@RestController
@RequestMapping("/api/images")
public class ImageCompressionController {

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<byte[]> uploadAndCompressImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam(name = "quality", required = false, defaultValue = "0.6") float quality,
            @RequestParam(name = "format", required = false) String format) {

        try {
            File tempInputFile = File.createTempFile("upload-", file.getOriginalFilename());
            file.transferTo(tempInputFile);
            String outputFormat = (format != null && !format.isEmpty()) ? format : getExtension(file.getOriginalFilename());

            File tempOutputFile = File.createTempFile("compressed-", "." + outputFormat);

            Thumbnails.of(tempInputFile)
                    .scale(1)
                    .outputQuality(quality)
                    .outputFormat(outputFormat)  // Set output format here
                    .toFile(tempOutputFile);

            byte[] compressedBytes = Files.readAllBytes(tempOutputFile.toPath());

            tempInputFile.delete();
            tempOutputFile.delete();

            MediaType mediaType = outputFormat.equalsIgnoreCase("png") ? MediaType.IMAGE_PNG : MediaType.IMAGE_JPEG;

            return ResponseEntity.ok()
                    .contentType(mediaType)
                    .body(compressedBytes);

        } catch (IOException e) {
            return ResponseEntity.status(500).body(null);
        }
    }

    private String getExtension(String filename) {
        int dotIndex = filename.lastIndexOf(".");
        if (dotIndex == -1) return "jpg";
        return filename.substring(dotIndex + 1).toLowerCase();
    }

}
