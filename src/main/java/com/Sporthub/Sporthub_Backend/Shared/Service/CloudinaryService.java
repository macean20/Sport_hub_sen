package com.Sporthub.Sporthub_Backend.Shared.Service;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Service
public class CloudinaryService {

    private final Cloudinary cloudinary;

    public CloudinaryService() {
        // reads configuration from env: CLOUDINARY_CLOUD_NAME, CLOUDINARY_API_KEY, CLOUDINARY_API_SECRET
        this.cloudinary = new Cloudinary(ObjectUtils.asMap(
                "cloud_name", System.getenv("CLOUDINARY_CLOUD_NAME"),
                "api_key", System.getenv("CLOUDINARY_API_KEY"),
                "api_secret", System.getenv("CLOUDINARY_API_SECRET")
        ));
    }

    public Map upload(MultipartFile file, Map options) throws IOException {
        return cloudinary.uploader().upload(file.getBytes(), options == null ? ObjectUtils.emptyMap() : options);
    }

    public Map destroy(String publicId, Map options) throws IOException {
        return cloudinary.uploader().destroy(publicId, options == null ? ObjectUtils.emptyMap() : options);
    }
}
