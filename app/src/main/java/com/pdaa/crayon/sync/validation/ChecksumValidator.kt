package com.pdaa.crayon.sync.validation

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.security.MessageDigest

/**
 * Validates file integrity using MD5 checksums.
 * Used to verify that downloaded files match the expected content from the manifest.
 */
class ChecksumValidator {

    /**
     * Result of a checksum validation.
     */
    sealed class ValidationResult {
        data object Valid : ValidationResult()
        data class Invalid(val expected: String, val actual: String) : ValidationResult()
        data class Error(val message: String, val exception: Exception? = null) : ValidationResult()
    }

    /**
     * Validates a file's MD5 checksum against the expected value.
     *
     * @param file File to validate
     * @param expectedChecksum Expected MD5 checksum from the manifest
     * @return ValidationResult indicating whether the file is valid
     */
    suspend fun validateFile(file: File, expectedChecksum: String): ValidationResult {
        return withContext(Dispatchers.IO) {
            try {
                if (!file.exists()) {
                    return@withContext ValidationResult.Error("File does not exist: ${file.path}")
                }

                if (file.length() == 0L) {
                    return@withContext ValidationResult.Error("File is empty: ${file.path}")
                }

                val actualChecksum = calculateMD5(file)

                if (actualChecksum.equals(expectedChecksum, ignoreCase = true)) {
                    ValidationResult.Valid
                } else {
                    ValidationResult.Invalid(
                        expected = expectedChecksum,
                        actual = actualChecksum
                    )
                }
            } catch (e: Exception) {
                ValidationResult.Error(
                    message = "Failed to validate checksum for ${file.path}: ${e.message}",
                    exception = e
                )
            }
        }
    }

    /**
     * Calculates the MD5 checksum of a file.
     * Uses buffered reading to handle large files efficiently.
     *
     * @param file File to calculate checksum for
     * @return MD5 checksum as a lowercase hexadecimal string
     * @throws Exception if reading the file fails
     */
    private fun calculateMD5(file: File): String {
        val digest = MessageDigest.getInstance("MD5")
        val buffer = ByteArray(8192) // 8KB buffer

        FileInputStream(file).use { inputStream ->
            var bytesRead: Int
            while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                digest.update(buffer, 0, bytesRead)
            }
        }

        // Convert bytes to hexadecimal string
        return digest.digest().joinToString("") { byte ->
            "%02x".format(byte)
        }
    }

    /**
     * Batch validates multiple files against their expected checksums.
     * Useful for verifying all drawings in a sync operation.
     *
     * @param files Map of files to their expected checksums
     * @return Map of file paths to their validation results
     */
    suspend fun validateFiles(files: Map<File, String>): Map<String, ValidationResult> {
        return withContext(Dispatchers.IO) {
            files.map { (file, expectedChecksum) ->
                file.path to validateFile(file, expectedChecksum)
            }.toMap()
        }
    }
}
