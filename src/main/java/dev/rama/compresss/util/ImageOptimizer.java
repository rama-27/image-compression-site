package dev.rama.compresss.util;

import net.coobird.thumbnailator.Thumbnails;

import java.io.File;
import java.io.IOException;

public class ImageOptimizer {
    public static void optimizeImage(File input, File output, double quality) throws IOException {

        Thumbnails.of(input)
                .scale(1.0)
                .outputQuality(quality)
                .outputFormat(getFormat(output.getName()))
                .toFile(output);
        
    }

    private static String getFormat(String fileName){
        String ext= fileName.substring(fileName.lastIndexOf('.')+1);
        return ext.toLowerCase();
    }

}
