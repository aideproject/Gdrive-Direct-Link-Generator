package com.example;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Utility class for extracting Google Drive file IDs from sharing URLs
 * and formatting direct download links.
 */
public final class DriveLinkConverter {

    private static final String DIRECT_DOWNLOAD_TEMPLATE =
            "https://drive.google.com/uc?id=%s&export=download";

    private static final Pattern FOLDER_PATTERN = Pattern.compile(
            "(?:https?://)?drive\\.google\\.com/(?:drive/(?:u/\\d+/)?)?folders/[a-zA-Z0-9_-]+",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern PATH_ID_PATTERN = Pattern.compile(
            "(?:https?://)?(?:drive|docs)\\.google\\.com/"
                    + "(?:file|document|spreadsheets|presentation|drawings)"
                    + "(?:/u/\\d+)?/d/([a-zA-Z0-9_-]{10,})",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern QUERY_ID_PATTERN = Pattern.compile(
            "(?:https?://)?(?:drive\\.google\\.com|docs\\.google\\.com|drive\\.usercontent\\.google\\.com)/"
                    + "(?:open|uc|download|file)[^\\s]*?[?&]id=([a-zA-Z0-9_-]{10,})",
            Pattern.CASE_INSENSITIVE
    );

    public enum ErrorType {
        NONE,
        EMPTY,
        FOLDER_NOT_SUPPORTED,
        INVALID_LINK
    }

    public static final class Result {
        private final boolean success;
        @Nullable
        private final String fileId;
        @Nullable
        private final String directLink;
        @NonNull
        private final ErrorType errorType;

        private Result(
                boolean success,
                @Nullable String fileId,
                @Nullable String directLink,
                @NonNull ErrorType errorType
        ) {
            this.success = success;
            this.fileId = fileId;
            this.directLink = directLink;
            this.errorType = errorType;
        }

        public static Result ok(@NonNull String fileId, @NonNull String directLink) {
            return new Result(true, fileId, directLink, ErrorType.NONE);
        }

        public static Result error(@NonNull ErrorType errorType) {
            return new Result(false, null, null, errorType);
        }

        public boolean isSuccess() {
            return success;
        }

        @Nullable
        public String getFileId() {
            return fileId;
        }

        @Nullable
        public String getDirectLink() {
            return directLink;
        }

        @NonNull
        public ErrorType getErrorType() {
            return errorType;
        }
    }

    private DriveLinkConverter() {
        // Utility class
    }

    @NonNull
    public static Result convert(@Nullable String rawInput) {
        if (rawInput == null || rawInput.trim().isEmpty()) {
            return Result.error(ErrorType.EMPTY);
        }

        String trimmed = rawInput.trim();
        Result directAttempt = tryConvertCandidate(trimmed);
        if (directAttempt != null) {
            return directAttempt;
        }

        // Handle pasted URLs that were split across multiple lines
        if (trimmed.contains("\n") || trimmed.contains("\r")) {
            String collapsed = trimmed.replaceAll("\\s+", "");
            Result collapsedAttempt = tryConvertCandidate(collapsed);
            if (collapsedAttempt != null) {
                return collapsedAttempt;
            }
        }

        return Result.error(ErrorType.INVALID_LINK);
    }

    @Nullable
    private static Result tryConvertCandidate(@NonNull String candidate) {
        if (FOLDER_PATTERN.matcher(candidate).find()) {
            return Result.error(ErrorType.FOLDER_NOT_SUPPORTED);
        }

        String fileId = extractFileId(candidate);
        if (fileId != null) {
            String directLink = String.format(DIRECT_DOWNLOAD_TEMPLATE, fileId);
            return Result.ok(fileId, directLink);
        }
        return null;
    }

    @Nullable
    private static String extractFileId(@NonNull String input) {
        Matcher pathMatcher = PATH_ID_PATTERN.matcher(input);
        if (pathMatcher.find()) {
            return pathMatcher.group(1);
        }

        Matcher queryMatcher = QUERY_ID_PATTERN.matcher(input);
        if (queryMatcher.find()) {
            return queryMatcher.group(1);
        }

        return null;
    }
}
