package com.orinan.api.domain.threads.controller;

import com.orinan.api.domain.threads.business.ThreadsPrivacyBusiness;
import com.orinan.api.domain.threads.controller.model.ThreadsModels;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/oauth/threads")
public class ThreadsCallbackController {

    private final ThreadsPrivacyBusiness privacy;
    private final String frontendBaseUrl;

    public ThreadsCallbackController(ThreadsPrivacyBusiness privacy, @Value("${frontend.base-url}") String frontendBaseUrl) {
        this.privacy = privacy;
        this.frontendBaseUrl = frontendBaseUrl;
    }

    @GetMapping("/callback")
    public ResponseEntity<Void> callback(@RequestParam(required = false) String state,
                                         @RequestParam(required = false) String code,
                                         @RequestParam(required = false) String error) {
        var validState = state != null && state.matches(ThreadsModels.STATE_PATTERN) ? state : "";
        var accepted = !validState.isEmpty() && error == null && code != null && !code.isBlank() && code.length() <= 4096;
        var fragment = "state=" + validState
                + (accepted ? "&code=" + URLEncoder.encode(code, StandardCharsets.UTF_8) : "&error=denied");
        var location = UriComponentsBuilder.fromUriString(frontendBaseUrl).pathSegment("threads", "oauth", "callback")
                .fragment(fragment).build(true).toUri();
        return ResponseEntity.status(HttpStatus.SEE_OTHER).location(location)
                .header("Referrer-Policy", "no-referrer").cacheControl(CacheControl.noStore()).build();
    }

    @PostMapping(path = "/deauthorize", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public ResponseEntity<Void> deauthorize(@RequestParam("signed_request") @NotBlank @Size(max = 8192) String signedRequest) {
        privacy.revoke(signedRequest);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(path = "/data-deletion", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public ThreadsModels.DeletionReceipt delete(@RequestParam("signed_request") @NotBlank @Size(max = 8192) String signedRequest) {
        var receipt = privacy.delete(signedRequest);
        var url = UriComponentsBuilder.fromUriString(frontendBaseUrl).path("/api/oauth/threads/deletion-status")
                .queryParam("code", receipt).build().toUriString();
        return new ThreadsModels.DeletionReceipt(url, receipt);
    }

    @GetMapping(value = "/deletion-status", produces = "text/plain;charset=UTF-8")
    public ResponseEntity<String> status(@RequestParam(required = false) String code) {
        boolean valid = privacy.validReceipt(code);
        return ResponseEntity.status(valid ? HttpStatus.OK : HttpStatus.NOT_FOUND).cacheControl(CacheControl.noStore())
                .body(valid ? "Threads 연결 정보 삭제가 완료되었습니다." : "Threads 데이터 삭제 확인 코드를 찾을 수 없습니다.");
    }
}
