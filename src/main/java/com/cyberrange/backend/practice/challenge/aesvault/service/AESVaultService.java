package com.cyberrange.backend.practice.challenge.aesvault.service;

import com.cyberrange.backend.common.exception.BusinessException;
import com.cyberrange.backend.common.exception.ResourceNotFoundException;

import com.cyberrange.backend.practice.challenge.aesvault.data.AESVaultData;
import com.cyberrange.backend.practice.challenge.aesvault.dto.AESVaultRequests.*;
import com.cyberrange.backend.practice.challenge.aesvault.dto.AESVaultResponses.*;
import com.cyberrange.backend.practice.challenge.aesvault.model.AESVaultSession;

import com.cyberrange.backend.practice.entity.PracticeLab;
import com.cyberrange.backend.practice.entity.PracticeLabAttempt;
import com.cyberrange.backend.practice.entity.PracticeLabProgress;

import com.cyberrange.backend.practice.repository.PracticeLabRepository;
import com.cyberrange.backend.practice.repository.PracticeLabAttemptRepository;
import com.cyberrange.backend.practice.repository.PracticeLabProgressRepository;

import com.cyberrange.backend.user.entity.User;
import com.cyberrange.backend.user.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@Transactional
public class AESVaultService {

    private static final String CHALLENGE_DATA_KEY =
            "challengeData";

    private static final String FLAG_DIGEST_KEY =
            "flagDigest";

    private final PracticeLabRepository labRepository;
    private final PracticeLabAttemptRepository attemptRepository;
    private final PracticeLabProgressRepository progressRepository;
    private final UserRepository userRepository;

    private final AESVaultSessionCodec codec;
    private final AESVaultCryptoService cryptoService;
    private final AESVaultFlagService flagService;

    public AESVaultService(
            PracticeLabRepository labRepository,
            PracticeLabAttemptRepository attemptRepository,
            PracticeLabProgressRepository progressRepository,
            UserRepository userRepository,
            AESVaultSessionCodec codec,
            AESVaultCryptoService cryptoService,
            AESVaultFlagService flagService
    ) {

        this.labRepository = labRepository;
        this.attemptRepository = attemptRepository;
        this.progressRepository = progressRepository;
        this.userRepository = userRepository;

        this.codec = codec;
        this.cryptoService = cryptoService;
        this.flagService = flagService;
    }

    // ==================================================
    // WORKSPACE
    // ==================================================

    @Transactional(readOnly = true)
    public WorkspaceResponse getWorkspace(Long userId) {

        requireUser(userId, false);

        PracticeLab lab = requireLab();

        return new WorkspaceResponse(
                AESVaultData.LAB_SLUG,
                AESVaultData.WORKSPACE_TYPE,
                AESVaultData.WORKSPACE_VERSION,
                AESVaultData.CHALLENGE_NAME,
                AESVaultData.BRIEFING,
                lab.getEstimatedMinutes(),
                lab.getMaxScore(),
                AESVaultData.OBJECTIVES,
                new CryptoInfo(
                        AESVaultData.ALGORITHM,
                        AESVaultData.MODE,
                        AESVaultData.PADDING,
                        AESVaultData.ENCODING,
                        "UTF-8",
                        "HEX",
                        AESVaultData.KEY_LENGTH_BYTES,
                        AESVaultData.IV_LENGTH_BYTES
                ),
                AESVaultData.MAX_HINTS,
                true
        );
    }

    // ==================================================
    // SESSION
    // ==================================================

    @Transactional(readOnly = true)
    public SessionResponse getSession(Long userId) {

        requireUser(userId, false);

        PracticeLab lab = requireLab();

        return attemptRepository
                .findFirstByUser_IdAndLab_IdOrderByStartedAtDescIdDesc(
                        userId,
                        lab.getId()
                )
                .map(attempt ->
                        toResponse(
                                attempt,
                                decodeSession(attempt)
                        )
                )
                .orElseGet(() ->
                        toResponse(
                                null,
                                AESVaultSession.initial()
                        )
                );
    }

    // ==================================================
    // START
    // ==================================================

    public SessionResponse start(Long userId) {

        User user = requireUser(userId, true);

        PracticeLab lab = requireLab();

        var latest = attemptRepository
                .findFirstByUser_IdAndLab_IdOrderByStartedAtDescIdDesc(
                        userId,
                        lab.getId()
                );

        if (latest.isPresent()) {

            PracticeLabAttempt attempt = latest.get();

            return toResponse(
                    attempt,
                    decodeSession(attempt)
            );
        }

        return createAttempt(user, lab);
    }

    // ==================================================
    // RESET
    // ==================================================

    public SessionResponse reset(
            Long userId,
            AttemptRequest request
    ) {

        User user = requireUser(userId, true);

        PracticeLab lab = requireLab();

        PracticeLabAttempt attempt = requireAttempt(
                userId,
                lab.getId(),
                request.attemptId(),
                request.revision(),
                false
        );

        if (attempt.isActive()) {

            attempt.abandon();

            attemptRepository.saveAndFlush(attempt);
        }

        return createAttempt(user, lab);
    }

    // ==================================================
    // RESOURCES
    // ==================================================

    @Transactional(readOnly = true)
    public List<ResourceResponse> getResources(
            Long userId
    ) {

        return getSession(userId).resources();
    }

    @Transactional(readOnly = true)
    public ResourceResponse getResource(
            Long userId,
            String resourceId
    ) {

        return getResources(userId)
                .stream()
                .filter(resource ->
                        resource.id().equals(resourceId)
                )
                .findFirst()
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "AESVault resource not found."
                        )
                );
    }

    // ==================================================
    // DECRYPTION
    // ==================================================

    public DecryptResponse decrypt(
            Long userId,
            DecryptRequest request
    ) {

        PracticeLabAttempt attempt =
                requireActiveAttempt(
                        userId,
                        request.attemptId(),
                        request.revision()
                );

        AESVaultSession session =
                decodeSession(attempt);

        AESVaultCryptoService.ChallengeData challenge =
                readChallenge(attempt);

        AESVaultCryptoService.DecryptionResult result =
                cryptoService.decrypt(
                        challenge,
                        request.ciphertext(),
                        request.key(),
                        request.iv()
                );

        boolean successful = false;

        String plaintext = null;

        if (result.successful()) {

            String recoveredFlag =
                    extractFlag(result.plaintext());

            successful = flagService.verify(
                    userId,
                    attempt.getId(),
                    recoveredFlag,
                    readFlagDigest(attempt)
            );

            if (successful) {
                plaintext = result.plaintext();
            }
        }

        AESVaultSession updated =
                session.recordDecryption(successful);

        persistSession(attempt, updated);

        String message = successful
                ? "Message recovered successfully."
                : result.successful()
                ? "Unable to verify recovered message."
                : result.message();

        return new DecryptResponse(
                successful,
                message,
                plaintext,
                toResponse(attempt, updated)
        );
    }

    // ==================================================
    // HINT
    // ==================================================

    public SessionResponse revealHint(
            Long userId,
            AttemptRequest request
    ) {

        PracticeLabAttempt attempt =
                requireActiveAttempt(
                        userId,
                        request.attemptId(),
                        request.revision()
                );

        AESVaultSession session =
                decodeSession(attempt);

        AESVaultSession updated =
                session.revealHint();

        if (!updated.equals(session)) {

            persistSession(attempt, updated);
        }

        return toResponse(attempt, updated);
    }

    // ==================================================
    // FLAG SUBMISSION
    // ==================================================

    public SubmissionResponse submitFlag(
            Long userId,
            FlagRequest request
    ) {

        PracticeLabAttempt attempt =
                requireActiveAttempt(
                        userId,
                        request.attemptId(),
                        request.revision()
                );

        AESVaultSession session =
                decodeSession(attempt);

        boolean correct = flagService.verify(
                userId,
                attempt.getId(),
                request.flag(),
                readFlagDigest(attempt)
        );

        AESVaultSession updated =
                session.recordFlagSubmission();

        if (!correct) {

            persistSession(attempt, updated);

            return new SubmissionResponse(
                    false,
                    "Incorrect or expired flag.",
                    toResponse(attempt, updated)
            );
        }

        Map<String, Object> finalData =
                buildResultData(
                        updated,
                        readChallenge(attempt),
                        null
                );

        attempt.complete(
                AESVaultData.MAX_SCORE,
                finalData
        );

        attemptRepository.saveAndFlush(attempt);

        PracticeLabProgress progress =
                progressRepository.findProgressForUpdate(
                                userId,
                                attempt.getLab().getId()
                        )
                        .orElseThrow(() ->
                                new IllegalStateException(
                                        "Practice progress is missing."
                                )
                        );

        progress.registerCompletion(
                attempt.getScore(),
                attempt.getCompletedAt()
        );

        progressRepository.save(progress);

        return new SubmissionResponse(
                true,
                "Challenge completed successfully.",
                toResponse(attempt, updated)
        );
    }

    // ==================================================
    // CREATE ATTEMPT
    // ==================================================

    private SessionResponse createAttempt(
            User user,
            PracticeLab lab
    ) {

        AESVaultSession session =
                AESVaultSession.initial();

        String flag = flagService.generateFlag();

        AESVaultCryptoService.ChallengeData challenge =
                cryptoService.generateChallenge(flag);

        PracticeLabAttempt attempt =
                new PracticeLabAttempt(
                        lab,
                        user,
                        lab.getMaxScore(),
                        buildResultData(
                                session,
                                challenge,
                                null
                        )
                );

        attempt = attemptRepository.saveAndFlush(
                attempt
        );

        String flagDigest = flagService.digest(
                user.getId(),
                attempt.getId(),
                flag
        );

        attempt.updateResultData(
                buildResultData(
                        session,
                        challenge,
                        flagDigest
                )
        );

        attemptRepository.saveAndFlush(attempt);

        PracticeLabProgress progress =
                progressRepository.findProgressForUpdate(
                                user.getId(),
                                lab.getId()
                        )
                        .orElseGet(() ->
                                new PracticeLabProgress(lab, user)
                        );

        progress.registerAttempt(
                attempt.getStartedAt()
        );

        progressRepository.save(progress);

        return toResponse(attempt, session);
    }

    // ==================================================
    // SESSION PERSISTENCE
    // ==================================================

    private AESVaultSession decodeSession(
            PracticeLabAttempt attempt
    ) {

        return codec.decode(
                attempt.getResultData()
        );
    }

    private void persistSession(
            PracticeLabAttempt attempt,
            AESVaultSession session
    ) {

        attempt.updateResultData(
                buildResultData(
                        session,
                        readChallenge(attempt),
                        readFlagDigest(attempt)
                )
        );

        attemptRepository.saveAndFlush(attempt);
    }

    private Map<String, Object> buildResultData(
            AESVaultSession session,
            AESVaultCryptoService.ChallengeData challenge,
            String flagDigest
    ) {

        Map<String, Object> data =
                new LinkedHashMap<>(
                        codec.encode(session)
                );

        Map<String, Object> challengeData =
                new LinkedHashMap<>();

        challengeData.put(
                "ciphertext",
                challenge.ciphertext()
        );

        challengeData.put(
                "iv",
                challenge.iv()
        );

        challengeData.put(
                "clue",
                challenge.clue()
        );

        data.put(
                CHALLENGE_DATA_KEY,
                challengeData
        );

        if (flagDigest != null) {

            data.put(
                    FLAG_DIGEST_KEY,
                    flagDigest
            );
        }

        return data;
    }

    private AESVaultCryptoService.ChallengeData readChallenge(
            PracticeLabAttempt attempt
    ) {

        Object value = attempt.getResultData()
                .get(CHALLENGE_DATA_KEY);

        if (!(value instanceof Map<?, ?> data)) {

            throw new IllegalStateException(
                    "AESVault challenge data is missing."
            );
        }

        return new AESVaultCryptoService.ChallengeData(
                requireString(data, "ciphertext"),
                requireString(data, "iv"),
                requireString(data, "clue")
        );
    }

    private String requireString(
            Map<?, ?> data,
            String key
    ) {

        Object value = data.get(key);

        if (!(value instanceof String text)
                || text.isBlank()) {

            throw new IllegalStateException(
                    "Invalid AESVault challenge data."
            );
        }

        return text;
    }

    private String readFlagDigest(
            PracticeLabAttempt attempt
    ) {

        Object value = attempt.getResultData()
                .get(FLAG_DIGEST_KEY);

        return value instanceof String digest
                ? digest
                : null;
    }

    private String extractFlag(String plaintext) {

        if (plaintext == null) {
            return null;
        }

        int start = plaintext.indexOf("FLAG{");

        if (start < 0) {
            return null;
        }

        int end = plaintext.indexOf('}', start);

        if (end < 0) {
            return null;
        }

        return plaintext.substring(start, end + 1);
    }

    // ==================================================
    // RESOURCE MAPPING
    // ==================================================

    private List<ResourceResponse> buildResources(
            AESVaultCryptoService.ChallengeData challenge
    ) {

        String configuration = """
                {
                  "algorithm": "AES-128",
                  "mode": "CBC",
                  "padding": "PKCS#7",
                  "encoding": "Base64",
                  "keyEncoding": "UTF-8",
                  "ivEncoding": "HEX",
                  "keyLengthBytes": 16,
                  "ivLengthBytes": 16,
                  "iv": "%s"
                }
                """.formatted(challenge.iv());

        return List.of(

                new ResourceResponse(
                        "encrypted-message",
                        AESVaultData.ENCRYPTED_RESOURCE,
                        "Encrypted archive message.",
                        "text/plain",
                        challenge.ciphertext()
                ),

                new ResourceResponse(
                        "crypto-config",
                        AESVaultData.CONFIG_RESOURCE,
                        "Cryptographic configuration.",
                        "application/json",
                        configuration
                ),

                new ResourceResponse(
                        "clue",
                        AESVaultData.CLUE_RESOURCE,
                        "Archive recovery note.",
                        "text/plain",
                        challenge.clue()
                )
        );
    }

    // ==================================================
    // RESPONSE MAPPING
    // ==================================================

    private SessionResponse toResponse(
            PracticeLabAttempt attempt,
            AESVaultSession session
    ) {

        HintResponse hint = new HintResponse(
                session.hintRevealed(),
                session.hintRevealed()
                        ? AESVaultData.HINT
                        : null
        );

        if (attempt == null) {

            return new SessionResponse(
                    null,
                    session.revision(),
                    "NOT_STARTED",
                    BigDecimal.ZERO.setScale(2),
                    AESVaultData.MAX_SCORE,
                    false,
                    false,
                    0,
                    0,
                    null,
                    null,
                    hint,
                    List.of()
            );
        }

        return new SessionResponse(
                attempt.getId(),
                session.revision(),
                attempt.getStatus(),
                attempt.getScore() == null
                        ? BigDecimal.ZERO.setScale(2)
                        : attempt.getScore(),
                attempt.getMaxScore(),
                session.hintRevealed(),
                session.messageRecovered(),
                session.decryptionAttempts(),
                session.flagAttempts(),
                attempt.getStartedAt(),
                attempt.getCompletedAt(),
                hint,
                buildResources(
                        readChallenge(attempt)
                )
        );
    }

    // ==================================================
    // USER VALIDATION
    // ==================================================

    private User requireUser(
            Long userId,
            boolean lock
    ) {

        User user = (
                lock
                        ? userRepository.findByIdForUpdate(userId)
                        : userRepository.findById(userId)
        ).orElseThrow(() ->
                new ResourceNotFoundException(
                        "User not found."
                )
        );

        if (!"ACTIVE".equals(user.getStatus())
                || user.getRole() == null
                || !"STUDENT".equals(
                user.getRole().getName()
        )) {

            throw new BusinessException(
                    "An active student account is required."
            );
        }

        return user;
    }

    // ==================================================
    // LAB VALIDATION
    // ==================================================

    private PracticeLab requireLab() {

        PracticeLab lab = labRepository
                .findBySlugAndStatusAndCategory_Status(
                        AESVaultData.LAB_SLUG,
                        "PUBLISHED",
                        "ACTIVE"
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "AESVault lab is unavailable."
                        )
                );

        Map<String, Object> configuration =
                lab.getConfiguration();

        if (configuration == null
                || !AESVaultData.WORKSPACE_TYPE.equals(
                configuration.get("workspaceType")
        )) {

            throw new BusinessException(
                    "Invalid AESVault workspace configuration."
            );
        }

        Object version = configuration.get("version");

        if (!(version instanceof Number number)
                || number.doubleValue()
                != AESVaultData.WORKSPACE_VERSION) {

            throw new BusinessException(
                    "Unsupported AESVault workspace version."
            );
        }

        if (!"SIMULATION".equals(lab.getLabType())
                || lab.getMaxScore() == null
                || lab.getMaxScore().compareTo(
                AESVaultData.MAX_SCORE
        ) != 0) {

            throw new BusinessException(
                    "Invalid AESVault lab settings."
            );
        }

        return lab;
    }

    // ==================================================
    // ATTEMPT VALIDATION
    // ==================================================

    private PracticeLabAttempt requireActiveAttempt(
            Long userId,
            Long attemptId,
            Long revision
    ) {

        requireUser(userId, true);

        PracticeLab lab = requireLab();

        return requireAttempt(
                userId,
                lab.getId(),
                attemptId,
                revision,
                true
        );
    }

    private PracticeLabAttempt requireAttempt(
            Long userId,
            Long labId,
            Long attemptId,
            Long revision,
            boolean activeRequired
    ) {

        PracticeLabAttempt latest = attemptRepository
                .findFirstByUser_IdAndLab_IdOrderByStartedAtDescIdDesc(
                        userId,
                        labId
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "AESVault attempt not found."
                        )
                );

        if (!Objects.equals(
                latest.getId(),
                attemptId
        )) {

            throw new BusinessException(
                    "The requested attempt is no longer current."
            );
        }

        PracticeLabAttempt attempt =
                attemptRepository.findOwnedAttemptForUpdate(
                                attemptId,
                                userId,
                                labId
                        )
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "AESVault attempt not found."
                                )
                        );

        if (activeRequired && !attempt.isActive()) {

            throw new BusinessException(
                    "The attempt is not active."
            );
        }

        AESVaultSession session =
                decodeSession(attempt);

        if (revision == null
                || session.revision()
                != revision.longValue()) {

            throw new BusinessException(
                    "Session revision is outdated. Refresh the session."
            );
        }

        return attempt;
    }
}