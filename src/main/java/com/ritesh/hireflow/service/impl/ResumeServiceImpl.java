package com.ritesh.hireflow.service.impl;

import com.ritesh.hireflow.service.ResumeService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class ResumeServiceImpl implements ResumeService {
    private final String uploadDir="uploads/resumes";
    @Override
    public String uploadResume(MultipartFile file){
        try {

            String fileName =
                    UUID.randomUUID() + "_" + file.getOriginalFilename();

            Path path = Paths.get(uploadDir);

            if (!Files.exists(path)) {
                Files.createDirectories(path);
            }

            Files.copy(
                    file.getInputStream(),
                    path.resolve(fileName),
                    StandardCopyOption.REPLACE_EXISTING
            );

            return Paths.get(uploadDir, fileName).toString();

        } catch (IOException e) {
            throw new RuntimeException("Resume upload failed.");
        }
    }
}
