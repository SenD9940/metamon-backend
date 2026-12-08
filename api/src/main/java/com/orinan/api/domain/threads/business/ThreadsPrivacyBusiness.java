package com.orinan.api.domain.threads.business;

import com.orinan.api.common.annotation.Business;
import com.orinan.api.external.threads.client.ThreadsSignedRequest;
import com.orinan.db.crypto.SearchHashEncoder;
import lombok.RequiredArgsConstructor;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.UUID;

@Business
@RequiredArgsConstructor
public class ThreadsPrivacyBusiness {

    private final ThreadsSignedRequest signedRequests;
    private final ThreadsConnectionStore store;
    private final SearchHashEncoder hashes;

    public void revoke(String signedRequest) {
        store.revoke(signedRequests.verify(signedRequest));
    }

    public String delete(String signedRequest) {
        revoke(signedRequest);
        var nonce = UUID.randomUUID().toString().replace("-", "");
        return nonce + receiptSignature(nonce);
    }

    public boolean validReceipt(String code) {
        if (code == null || !code.matches("[0-9a-f]{64}")) return false;
        var actual = code.substring(32).getBytes(StandardCharsets.US_ASCII);
        var expected = receiptSignature(code.substring(0, 32)).getBytes(StandardCharsets.US_ASCII);
        return MessageDigest.isEqual(actual, expected);
    }

    private String receiptSignature(String nonce) {
        return hashes.encode("threads-deletion:" + nonce).substring(0, 32);
    }
}
