package com.airesumeanalyzer.service;

import com.airesumeanalyzer.dto.ResumeDto;
import com.airesumeanalyzer.entity.Resume;
import com.airesumeanalyzer.entity.User;
import com.airesumeanalyzer.exception.ApiException;
import com.airesumeanalyzer.repository.ResumeRepository;
import com.airesumeanalyzer.util.UserPrincipalUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
public class ResumeService {

    private static final long MAX_FILE_SIZE = 10L * 1024L * 1024L;
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("pdf", "docx", "png", "jpg", "jpeg", "webp");

    private final ResumeRepository resumeRepository;
    private final TextExtractionService textExtractionService;
    private final UserPrincipalUtil userPrincipalUtil;
    private final Path uploadRoot;

    public ResumeService(ResumeRepository resumeRepository,
                         TextExtractionService textExtractionService,
                         UserPrincipalUtil userPrincipalUtil,
                         @Value("${app.upload.dir:./uploads}") String uploadDir) {
        this.resumeRepository = resumeRepository;
        this.textExtractionService = textExtractionService;
        this.userPrincipalUtil = userPrincipalUtil;
        this.uploadRoot = Paths.get(uploadDir).toAbsolutePath().normalize();
    }

    @Transactional
    public ResumeDto uploadResume(MultipartFile file, Long existingResumeId) {
        User user = userPrincipalUtil.getCurrentUser();
        if (file == null || file.isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Please select a PDF, DOCX, or image resume file");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new ApiException(HttpStatus.PAYLOAD_TOO_LARGE, "File size must not exceed 10 MB");
        }

        String originalName = file.getOriginalFilename() != null ? Paths.get(file.getOriginalFilename()).getFileName().toString() : "resume.pdf";
        String ext = getExtension(originalName);
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Supported formats: PDF, DOCX, PNG, JPG, JPEG, WEBP");
        }

        byte[] bytes;
        try {
            bytes = file.getBytes();
        } catch (IOException e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to read uploaded file");
        }

        String fileType = ext.toUpperCase();
        String extractedText = textExtractionService.extractText(bytes, fileType);
        if (extractedText.length() < 30) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Very little text could be extracted. Please upload a clearer image or a text-based PDF/DOCX resume.");
        }

        String storedName = UUID.randomUUID() + "." + ext;
        Path userDir = uploadRoot.resolve("user_" + user.getId());
        try {
            Files.createDirectories(userDir);
            Path targetPath = userDir.resolve(storedName);
            Files.write(targetPath, bytes);

            Resume resume;
            if (existingResumeId != null) {
                resume = resumeRepository.findByIdAndUserId(existingResumeId, user.getId())
                        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Resume not found for version update"));
                deletePhysicalFile(resume.getFilePath());
                resume.setVersionNumber(resume.getVersionNumber() + 1);
            } else {
                resume = new Resume();
                resume.setUser(user);
                resume.setVersionNumber(1);
            }

            resume.setFileName(originalName);
            resume.setStoredFileName(storedName);
            resume.setFilePath(targetPath.toString());
            resume.setFileType(fileType);
            resume.setFileSizeBytes(file.getSize());
            resume.setExtractedText(extractedText);
            resume.setIsActive(true);

            resume = resumeRepository.save(resume);
            return toDto(resume);
        } catch (IOException e) {
            throw new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to store resume file");
        }
    }

    public List<ResumeDto> listUserResumes() {
        User user = userPrincipalUtil.getCurrentUser();
        return resumeRepository.findByUserIdOrderByUploadedAtDesc(user.getId())
                .stream()
                .map(this::toDto)
                .toList();
    }

    public ResumeDto getResume(Long id) {
        User user = userPrincipalUtil.getCurrentUser();
        Resume resume = resumeRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Resume not found"));
        return toDto(resume);
    }

    @Transactional
    public void deleteResume(Long id) {
        User user = userPrincipalUtil.getCurrentUser();
        Resume resume = resumeRepository.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Resume not found"));
        deletePhysicalFile(resume.getFilePath());
        resumeRepository.delete(resume);
    }

    private void deletePhysicalFile(String pathStr) {
        if (pathStr == null || pathStr.isBlank()) return;
        try {
            Files.deleteIfExists(Paths.get(pathStr));
        } catch (IOException ignored) {
        }
    }

    private String getExtension(String filename) {
        int idx = filename.lastIndexOf('.');
        if (idx < 0 || idx == filename.length() - 1) return "";
        return filename.substring(idx + 1).toLowerCase();
    }

    public ResumeDto toDto(Resume r) {
        ResumeDto dto = new ResumeDto();
        dto.setId(r.getId());
        dto.setFileName(r.getFileName());
        dto.setFileType(r.getFileType());
        dto.setFileSizeBytes(r.getFileSizeBytes());
        dto.setVersionNumber(r.getVersionNumber());
        dto.setExtractedText(r.getExtractedText());
        dto.setIsActive(r.getIsActive());
        dto.setUploadedAt(r.getUploadedAt());
        dto.setUpdatedAt(r.getUpdatedAt());
        return dto;
    }
}
