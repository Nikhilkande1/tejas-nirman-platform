package com.tejasnirman.document;

import com.tejasnirman.authorization.AuthenticatedUser;
import com.tejasnirman.shared.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/documents")
public class DocumentController {
    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<DocumentDto>> uploadDocument(
            @AuthenticationPrincipal AuthenticatedUser user,
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "organizationId", required = false) UUID organizationId,
            @RequestParam(value = "visibility", required = false) String visibility,
            HttpServletRequest httpReq
    ) {
        UUID resolvedOrg = organizationId != null ? organizationId : user.activeOrganizationId();
        DocumentDto saved = documentService.upload(
                user.userId(),
                user.email(),
                resolvedOrg,
                visibility,
                file,
                httpReq.getRemoteAddr()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(saved));
    }

    @GetMapping("/{fileId}/download")
    public ResponseEntity<Resource> downloadDocument(
            @AuthenticationPrincipal AuthenticatedUser user,
            @PathVariable UUID fileId,
            HttpServletRequest httpReq
    ) {
        DocumentService.LoadedDocument loaded = documentService.loadForDownload(
                fileId,
                user.userId(),
                user.email(),
                httpReq.getRemoteAddr()
        );
        String disposition = ContentDisposition.attachment()
                .filename(loaded.metadata().getOriginalFilename(), StandardCharsets.UTF_8)
                .build()
                .toString();
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(loaded.metadata().getContentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition)
                .body(loaded.resource());
    }
}
